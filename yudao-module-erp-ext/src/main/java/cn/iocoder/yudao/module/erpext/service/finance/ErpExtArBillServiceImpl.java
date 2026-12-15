package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpCustomerDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.sale.ErpCustomerService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOutService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleReturnService;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAgingRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillManualReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtArBillMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtInvoiceMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtArBillSourceTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtInvoiceLinkTypeEnum;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtBizParamService;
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
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_BIZ_DATE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_CUSTOMER_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_MANUAL_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_SOURCE_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_SOURCE_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_SOURCE_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BILL_SOURCE_HAS_INVOICE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BILL_SOURCE_HAS_SETTLED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_PARAM_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_REMARK_TOO_LONG;

/**
 * 应收单 Service 实现类
 */
@Service
@Validated
public class ErpExtArBillServiceImpl implements ErpExtArBillService {

    public static final String BILL_NO_PREFIX = "AR";

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Resource
    private ErpExtArBillMapper billMapper;

    @Resource
    private ErpExtInvoiceMapper invoiceMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private ErpSaleOutService saleOutService;

    @Resource
    private ErpSaleReturnService saleReturnService;

    @Resource
    private ErpCustomerService customerService;

    @Resource
    private ErpExtBizParamService bizParamService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateFromSaleOut(Long saleOutId) {
        return ensureBillForSaleOut(saleOutId).getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateFromSaleReturn(Long saleReturnId) {
        return ensureBillForSaleReturn(saleReturnId).getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long manualCreate(ErpExtArBillManualReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        if (reqVO.getCustomerId() == null) {
            throw exception(AR_BILL_CUSTOMER_REQUIRED);
        }
        if (reqVO.getBizDate() == null) {
            throw exception(AR_BILL_BIZ_DATE_REQUIRED);
        }
        if (reqVO.getTotalAmount() == null) {
            throw exception(AR_BILL_MANUAL_AMOUNT_INVALID);
        }
        BigDecimal totalAmount = scale2(reqVO.getTotalAmount());
        if (totalAmount == null || totalAmount.signum() == 0) {
            throw exception(AR_BILL_MANUAL_AMOUNT_INVALID);
        }
        String remark = normalizeRemark(reqVO.getRemark());
        customerService.validateCustomer(reqVO.getCustomerId());
        ErpExtArBillDO bill = ErpExtArBillDO.builder()
                .billNo(noRedisDAO.generate(BILL_NO_PREFIX))
                .customerId(reqVO.getCustomerId())
                .sourceType(ErpExtArBillSourceTypeEnum.MANUAL.getType())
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
    public ErpExtArBillDO getBill(Long id) {
        ErpExtArBillDO bill = id == null ? null : billMapper.selectById(id);
        if (bill == null) {
            throw exception(AR_BILL_NOT_EXISTS);
        }
        return bill;
    }

    @Override
    public PageResult<ErpExtArBillDO> getBillPage(ErpExtArBillPageReqVO reqVO) {
        return billMapper.selectPage(reqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtArBillDO ensureBillForSaleOut(Long saleOutId) {
        if (saleOutId == null) {
            throw exception(AR_BILL_SOURCE_NOT_EXISTS);
        }
        ErpSaleOutDO saleOut = saleOutService.getSaleOut(saleOutId);
        if (saleOut == null) {
            throw exception(AR_BILL_SOURCE_NOT_EXISTS);
        }
        if (!ErpAuditStatus.APPROVE.getStatus().equals(saleOut.getStatus())) {
            throw exception(AR_BILL_SOURCE_STATUS_INVALID);
        }
        ErpExtArBillDO existing = billMapper.selectBySource(
                ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), saleOutId);
        if (existing != null) {
            return existing;
        }
        BigDecimal total = scale2(saleOut.getTotalPrice());
        if (total == null || total.signum() == 0) {
            throw exception(AR_BILL_SOURCE_AMOUNT_INVALID);
        }
        ErpExtArBillDO bill = ErpExtArBillDO.builder()
                .billNo(noRedisDAO.generate(BILL_NO_PREFIX))
                .customerId(saleOut.getCustomerId())
                .sourceType(ErpExtArBillSourceTypeEnum.SALE_OUT.getType())
                .sourceId(saleOutId)
                .sourceNo(saleOut.getNo())
                .bizDate(saleOut.getOutTime() != null ? saleOut.getOutTime().toLocalDate() : LocalDate.now())
                .totalAmount(total)
                .settledAmount(ZERO)
                .status(ErpExtBillStatusEnum.OPEN.getStatus())
                .build();
        return insertOrReRead(bill, ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), saleOutId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtArBillDO ensureBillForSaleReturn(Long saleReturnId) {
        if (saleReturnId == null) {
            throw exception(AR_BILL_SOURCE_NOT_EXISTS);
        }
        ErpSaleReturnDO saleReturn = saleReturnService.getSaleReturn(saleReturnId);
        if (saleReturn == null) {
            throw exception(AR_BILL_SOURCE_NOT_EXISTS);
        }
        if (!ErpAuditStatus.APPROVE.getStatus().equals(saleReturn.getStatus())) {
            throw exception(AR_BILL_SOURCE_STATUS_INVALID);
        }
        ErpExtArBillDO existing = billMapper.selectBySource(
                ErpExtArBillSourceTypeEnum.SALE_RETURN.getType(), saleReturnId);
        if (existing != null) {
            return existing;
        }
        BigDecimal total = scale2(saleReturn.getTotalPrice());
        if (total == null || total.signum() == 0) {
            throw exception(AR_BILL_SOURCE_AMOUNT_INVALID);
        }
        // 销售退货为红字应收：金额取负数
        ErpExtArBillDO bill = ErpExtArBillDO.builder()
                .billNo(noRedisDAO.generate(BILL_NO_PREFIX))
                .customerId(saleReturn.getCustomerId())
                .sourceType(ErpExtArBillSourceTypeEnum.SALE_RETURN.getType())
                .sourceId(saleReturnId)
                .sourceNo(saleReturn.getNo())
                .bizDate(saleReturn.getReturnTime() != null ? saleReturn.getReturnTime().toLocalDate() : LocalDate.now())
                .totalAmount(total.negate())
                .settledAmount(ZERO)
                .status(ErpExtBillStatusEnum.OPEN.getStatus())
                .build();
        return insertOrReRead(bill, ErpExtArBillSourceTypeEnum.SALE_RETURN.getType(), saleReturnId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtArBillDO createBillForInvoice(ErpExtInvoiceDO invoice) {
        if (invoice == null || invoice.getId() == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        ErpExtArBillDO existing = billMapper.selectBySource(
                ErpExtArBillSourceTypeEnum.SALE_INVOICE.getType(), invoice.getId());
        if (existing != null) {
            return existing;
        }
        BigDecimal total = scale2(invoice.getAmount());
        if (total == null || total.signum() == 0) {
            throw exception(AR_BILL_SOURCE_AMOUNT_INVALID);
        }
        ErpExtArBillDO bill = ErpExtArBillDO.builder()
                .billNo(noRedisDAO.generate(BILL_NO_PREFIX))
                .customerId(invoice.getPartyId())
                .sourceType(ErpExtArBillSourceTypeEnum.SALE_INVOICE.getType())
                .sourceId(invoice.getId())
                .sourceNo(invoice.getInvoiceNo())
                .bizDate(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate() : LocalDate.now())
                .totalAmount(total)
                .settledAmount(ZERO)
                .status(ErpExtBillStatusEnum.OPEN.getStatus())
                .remark("销项发票[" + invoice.getInvoiceNo() + "]确认应收")
                .build();
        return insertOrReRead(bill, ErpExtArBillSourceTypeEnum.SALE_INVOICE.getType(), invoice.getId());
    }

    @Override
    public ErpExtArBillDO getActiveBillBySource(Integer sourceType, Long sourceId) {
        if (sourceType == null || sourceId == null) {
            return null;
        }
        return billMapper.selectBySource(sourceType, sourceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createBillOnSaleOutApproved(Long saleOutId) {
        if (saleOutId == null) {
            return;
        }
        String timing = bizParamService.getString(ErpExtBizParamEnum.REVENUE_CONFIRM_TIMING.getKey());
        if ("INVOICE".equalsIgnoreCase(timing)) {
            // 按开票确认收入：出库审核不生成应收，由销项发票登记生成
            return;
        }
        ensureBillForSaleOut(saleOutId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleSaleOutUnapprove(Long saleOutId) {
        if (saleOutId == null) {
            return;
        }
        List<ErpExtInvoiceDO> invoices = invoiceMapper.selectListByLink(
                ErpExtInvoiceLinkTypeEnum.SALE_OUT.getType(), saleOutId);
        if (invoices != null && !invoices.isEmpty()) {
            throw exception(BILL_SOURCE_HAS_INVOICE);
        }
        ErpExtArBillDO bill = billMapper.selectBySource(
                ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), saleOutId);
        if (bill == null) {
            return;
        }
        if (bill.getSettledAmount() != null && bill.getSettledAmount().signum() != 0) {
            throw exception(BILL_SOURCE_HAS_SETTLED);
        }
        bill.setStatus(ErpExtBillStatusEnum.VOID.getStatus());
        billMapper.updateById(bill);
    }

    @Override
    public ErpExtAgingRespVO getAging(LocalDate asOfDate, Long customerId) {
        LocalDate asOf = asOfDate != null ? asOfDate : LocalDate.now();
        List<ErpExtArBillDO> bills = billMapper.selectActiveList(customerId);
        Map<Long, ErpExtAgingRespVO.Row> rowMap = new LinkedHashMap<>();
        if (bills != null) {
            for (ErpExtArBillDO bill : bills) {
                BigDecimal remaining = nvl(bill.getTotalAmount()).subtract(nvl(bill.getSettledAmount()));
                if (remaining.signum() == 0) {
                    continue;
                }
                ErpExtAgingRespVO.Row row = rowMap.computeIfAbsent(bill.getCustomerId(), id -> {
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
        fillCustomerNames(rowMap);
        ErpExtAgingRespVO resp = new ErpExtAgingRespVO();
        resp.setAsOfDate(asOf);
        resp.setRows(new ArrayList<>(rowMap.values()));
        return resp;
    }

    private void fillCustomerNames(Map<Long, ErpExtAgingRespVO.Row> rowMap) {
        if (rowMap.isEmpty()) {
            return;
        }
        List<ErpCustomerDO> customers = customerService.getCustomerList(new ArrayList<>(rowMap.keySet()));
        if (customers == null) {
            return;
        }
        Map<Long, String> nameMap = new HashMap<>();
        for (ErpCustomerDO customer : customers) {
            nameMap.put(customer.getId(), customer.getName());
        }
        for (ErpExtAgingRespVO.Row row : rowMap.values()) {
            row.setPartyName(nameMap.get(row.getPartyId()));
        }
    }

    private ErpExtArBillDO insertOrReRead(ErpExtArBillDO bill, Integer sourceType, Long sourceId) {
        try {
            billMapper.insert(bill);
            return bill;
        } catch (DuplicateKeyException e) {
            // 并发首次生成由唯一索引兜底：回读已提交的有效应收单
            ErpExtArBillDO concurrent = billMapper.selectBySource(sourceType, sourceId);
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
