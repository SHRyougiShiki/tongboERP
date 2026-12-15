package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpSupplierDO;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseInService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseReturnService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpSupplierService;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAgingRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillManualReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtApBillMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtApBillSourceTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_BIZ_DATE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_MANUAL_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_SOURCE_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_SOURCE_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_SOURCE_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_SUPPLIER_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_PARAM_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_REMARK_TOO_LONG;

/**
 * 应付单 Service 实现类
 */
@Service
@Validated
public class ErpExtApBillServiceImpl implements ErpExtApBillService {

    public static final String BILL_NO_PREFIX = "AP";

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    @Resource
    private ErpExtApBillMapper billMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private ErpPurchaseInService purchaseInService;

    @Resource
    private ErpPurchaseReturnService purchaseReturnService;

    @Resource
    private ErpSupplierService supplierService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateFromPurchaseIn(Long purchaseInId) {
        return ensureBillForPurchaseIn(purchaseInId).getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateFromPurchaseReturn(Long purchaseReturnId) {
        return ensureBillForPurchaseReturn(purchaseReturnId).getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long manualCreate(ErpExtApBillManualReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        if (reqVO.getSupplierId() == null) {
            throw exception(AP_BILL_SUPPLIER_REQUIRED);
        }
        if (reqVO.getBizDate() == null) {
            throw exception(AP_BILL_BIZ_DATE_REQUIRED);
        }
        if (reqVO.getTotalAmount() == null) {
            throw exception(AP_BILL_MANUAL_AMOUNT_INVALID);
        }
        BigDecimal totalAmount = scale2(reqVO.getTotalAmount());
        if (totalAmount == null || totalAmount.signum() == 0) {
            throw exception(AP_BILL_MANUAL_AMOUNT_INVALID);
        }
        String remark = normalizeRemark(reqVO.getRemark());
        supplierService.validateSupplier(reqVO.getSupplierId());
        ErpExtApBillDO bill = ErpExtApBillDO.builder()
                .billNo(noRedisDAO.generate(BILL_NO_PREFIX))
                .supplierId(reqVO.getSupplierId())
                .sourceType(ErpExtApBillSourceTypeEnum.MANUAL.getType())
                .bizDate(reqVO.getBizDate())
                .totalAmount(totalAmount)
                .settledAmount(ZERO)
                .status(ErpExtBillStatusEnum.OPEN.getStatus())
                .remark(remark)
                .build();
        billMapper.insert(bill);
        return bill.getId();
    }

    @Override
    public ErpExtApBillDO getBill(Long id) {
        ErpExtApBillDO bill = id == null ? null : billMapper.selectById(id);
        if (bill == null) {
            throw exception(AP_BILL_NOT_EXISTS);
        }
        return bill;
    }

    @Override
    public PageResult<ErpExtApBillDO> getBillPage(ErpExtApBillPageReqVO reqVO) {
        return billMapper.selectPage(reqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtApBillDO ensureBillForPurchaseIn(Long purchaseInId) {
        if (purchaseInId == null) {
            throw exception(AP_BILL_SOURCE_NOT_EXISTS);
        }
        ErpPurchaseInDO purchaseIn = purchaseInService.getPurchaseIn(purchaseInId);
        if (purchaseIn == null) {
            throw exception(AP_BILL_SOURCE_NOT_EXISTS);
        }
        if (!ErpAuditStatus.APPROVE.getStatus().equals(purchaseIn.getStatus())) {
            throw exception(AP_BILL_SOURCE_STATUS_INVALID);
        }
        ErpExtApBillDO existing = billMapper.selectBySource(
                ErpExtApBillSourceTypeEnum.PURCHASE_IN.getType(), purchaseInId);
        if (existing != null) {
            return existing;
        }
        BigDecimal total = scale2(purchaseIn.getTotalPrice());
        if (total == null || total.signum() == 0) {
            throw exception(AP_BILL_SOURCE_AMOUNT_INVALID);
        }
        ErpExtApBillDO bill = ErpExtApBillDO.builder()
                .billNo(noRedisDAO.generate(BILL_NO_PREFIX))
                .supplierId(purchaseIn.getSupplierId())
                .sourceType(ErpExtApBillSourceTypeEnum.PURCHASE_IN.getType())
                .sourceId(purchaseInId)
                .sourceNo(purchaseIn.getNo())
                .bizDate(purchaseIn.getInTime() != null ? purchaseIn.getInTime().toLocalDate() : LocalDate.now())
                .totalAmount(total)
                .settledAmount(ZERO)
                .status(ErpExtBillStatusEnum.OPEN.getStatus())
                .build();
        return insertOrReRead(bill, ErpExtApBillSourceTypeEnum.PURCHASE_IN.getType(), purchaseInId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtApBillDO ensureBillForPurchaseReturn(Long purchaseReturnId) {
        if (purchaseReturnId == null) {
            throw exception(AP_BILL_SOURCE_NOT_EXISTS);
        }
        ErpPurchaseReturnDO purchaseReturn = purchaseReturnService.getPurchaseReturn(purchaseReturnId);
        if (purchaseReturn == null) {
            throw exception(AP_BILL_SOURCE_NOT_EXISTS);
        }
        if (!ErpAuditStatus.APPROVE.getStatus().equals(purchaseReturn.getStatus())) {
            throw exception(AP_BILL_SOURCE_STATUS_INVALID);
        }
        ErpExtApBillDO existing = billMapper.selectBySource(
                ErpExtApBillSourceTypeEnum.PURCHASE_RETURN.getType(), purchaseReturnId);
        if (existing != null) {
            return existing;
        }
        BigDecimal total = scale2(purchaseReturn.getTotalPrice());
        if (total == null || total.signum() == 0) {
            throw exception(AP_BILL_SOURCE_AMOUNT_INVALID);
        }
        ErpExtApBillDO bill = ErpExtApBillDO.builder()
                .billNo(noRedisDAO.generate(BILL_NO_PREFIX))
                .supplierId(purchaseReturn.getSupplierId())
                .sourceType(ErpExtApBillSourceTypeEnum.PURCHASE_RETURN.getType())
                .sourceId(purchaseReturnId)
                .sourceNo(purchaseReturn.getNo())
                .bizDate(purchaseReturn.getReturnTime() != null ? purchaseReturn.getReturnTime().toLocalDate() : LocalDate.now())
                .totalAmount(total.negate())
                .settledAmount(ZERO)
                .status(ErpExtBillStatusEnum.OPEN.getStatus())
                .build();
        return insertOrReRead(bill, ErpExtApBillSourceTypeEnum.PURCHASE_RETURN.getType(), purchaseReturnId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtApBillDO createPurchaseInvoiceAdjustmentBill(ErpExtInvoiceDO invoice, BigDecimal purchaseInTotalPrice) {
        if (invoice == null || invoice.getId() == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        ErpExtApBillDO existing = billMapper.selectBySource(
                ErpExtApBillSourceTypeEnum.PURCHASE_INVOICE_ADJ.getType(), invoice.getId());
        if (existing != null) {
            return existing;
        }
        BigDecimal invoiceAmount = scale2(invoice.getAmount());
        BigDecimal baseAmount = scale2(purchaseInTotalPrice);
        if (invoiceAmount == null || baseAmount == null) {
            throw exception(AP_BILL_SOURCE_AMOUNT_INVALID);
        }
        BigDecimal diff = invoiceAmount.subtract(baseAmount).setScale(2, RoundingMode.HALF_UP);
        if (diff.signum() == 0) {
            return null;
        }
        ErpExtApBillDO bill = ErpExtApBillDO.builder()
                .billNo(noRedisDAO.generate(BILL_NO_PREFIX))
                .supplierId(invoice.getPartyId())
                .sourceType(ErpExtApBillSourceTypeEnum.PURCHASE_INVOICE_ADJ.getType())
                .sourceId(invoice.getId())
                .sourceNo(invoice.getInvoiceNo())
                .bizDate(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate() : LocalDate.now())
                .totalAmount(diff)
                .settledAmount(ZERO)
                .status(ErpExtBillStatusEnum.OPEN.getStatus())
                .remark("采购发票[" + invoice.getInvoiceNo() + "]与入库单差异调整")
                .build();
        return insertOrReRead(bill, ErpExtApBillSourceTypeEnum.PURCHASE_INVOICE_ADJ.getType(), invoice.getId());
    }

    @Override
    public ErpExtAgingRespVO getAging(LocalDate asOfDate, Long supplierId) {
        LocalDate asOf = asOfDate != null ? asOfDate : LocalDate.now();
        List<ErpExtApBillDO> bills = billMapper.selectActiveList(supplierId);
        Map<Long, ErpExtAgingRespVO.Row> rowMap = new LinkedHashMap<>();
        if (bills != null) {
            for (ErpExtApBillDO bill : bills) {
                BigDecimal remaining = nvl(bill.getTotalAmount()).subtract(nvl(bill.getSettledAmount()));
                if (remaining.signum() == 0) {
                    continue;
                }
                ErpExtAgingRespVO.Row row = rowMap.computeIfAbsent(bill.getSupplierId(), id -> {
                    ErpExtAgingRespVO.Row r = new ErpExtAgingRespVO.Row();
                    r.setPartyId(id);
                    r.setBillCount(0L);
                    return r;
                });
                row.setBillCount(row.getBillCount() + 1);
                row.setTotalRemaining(row.getTotalRemaining().add(remaining));
                long days = bill.getBizDate() != null ? ChronoUnit.DAYS.between(bill.getBizDate(), asOf) : 0;
                if (days < 0) {
                    days = 0;
                }
                if (days <= 30) {
                    row.setWithin30(row.getWithin30().add(remaining));
                } else if (days <= 60) {
                    row.setDays31To60(row.getDays31To60().add(remaining));
                } else if (days <= 90) {
                    row.setDays61To90(row.getDays61To90().add(remaining));
                } else if (days <= 180) {
                    row.setDays91To180(row.getDays91To180().add(remaining));
                } else {
                    row.setOver180(row.getOver180().add(remaining));
                }
            }
        }
        fillSupplierNames(rowMap);
        ErpExtAgingRespVO resp = new ErpExtAgingRespVO();
        resp.setAsOfDate(asOf);
        resp.setRows(new ArrayList<>(rowMap.values()));
        return resp;
    }

    private void fillSupplierNames(Map<Long, ErpExtAgingRespVO.Row> rowMap) {
        if (rowMap.isEmpty()) {
            return;
        }
        List<ErpSupplierDO> suppliers = supplierService.getSupplierList(new ArrayList<>(rowMap.keySet()));
        if (suppliers == null) {
            return;
        }
        Map<Long, String> nameMap = new HashMap<>();
        for (ErpSupplierDO supplier : suppliers) {
            nameMap.put(supplier.getId(), supplier.getName());
        }
        for (ErpExtAgingRespVO.Row row : rowMap.values()) {
            row.setPartyName(nameMap.get(row.getPartyId()));
        }
    }

    private ErpExtApBillDO insertOrReRead(ErpExtApBillDO bill, Integer sourceType, Long sourceId) {
        try {
            billMapper.insert(bill);
            return bill;
        } catch (DuplicateKeyException e) {
            ErpExtApBillDO concurrent = billMapper.selectBySource(sourceType, sourceId);
            if (concurrent != null) {
                return concurrent;
            }
            throw e;
        }
    }

    private static BigDecimal scale2(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static String normalizeRemark(String remark) {
        if (remark == null) {
            return null;
        }
        String trimmed = remark.trim();
        if (trimmed.length() > 500) {
            throw exception(FINANCE_REMARK_TOO_LONG);
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static BigDecimal nvl(BigDecimal value) {
        return value != null ? value : ZERO;
    }

}
