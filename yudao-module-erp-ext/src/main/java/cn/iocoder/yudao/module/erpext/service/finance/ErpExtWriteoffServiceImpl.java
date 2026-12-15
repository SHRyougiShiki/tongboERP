package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinancePaymentDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinancePaymentService;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinanceReceiptService;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtWriteoffApplyReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtWriteoffItemDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtApBillMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtArBillMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtWriteoffItemMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffBillTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffReceiptTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_PARAM_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_BILL_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_BILL_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_BILL_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_OVER_BILL;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_OVER_RECEIPT;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_PARTY_MISMATCH;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_RECEIPT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_RECEIPT_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_RECEIPT_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_SIGN_MISMATCH;

/**
 * 收付款核销 Service 实现类
 */
@Service
@Validated
public class ErpExtWriteoffServiceImpl implements ErpExtWriteoffService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    @Resource
    private ErpExtWriteoffItemMapper writeoffMapper;

    @Resource
    private ErpExtArBillMapper arBillMapper;

    @Resource
    private ErpExtApBillMapper apBillMapper;

    @Resource
    private ErpFinanceReceiptService financeReceiptService;

    @Resource
    private ErpFinancePaymentService financePaymentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyManual(ErpExtWriteoffApplyReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        ErpExtWriteoffReceiptTypeEnum receiptTypeEnum = ErpExtWriteoffReceiptTypeEnum.valueOf(reqVO.getReceiptType());
        if (receiptTypeEnum == null) {
            throw exception(WRITEOFF_RECEIPT_TYPE_INVALID);
        }
        if (reqVO.getReceiptId() == null || reqVO.getBillId() == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        if (reqVO.getAmount() == null || scale2(reqVO.getAmount()).signum() == 0) {
            throw exception(WRITEOFF_AMOUNT_INVALID);
        }
        String remark = normalizeRemark(reqVO.getRemark());
        BigDecimal amount = scale2(reqVO.getAmount());
        Integer receiptType = receiptTypeEnum.getType();
        Integer billType = receiptTypeEnum == ErpExtWriteoffReceiptTypeEnum.RECEIPT
                ? ErpExtWriteoffBillTypeEnum.AR.getType() : ErpExtWriteoffBillTypeEnum.AP.getType();

        // 1. 校验收/付款单：存在、已审核，并取得往来单位、可核销总额与日期
        Long partyId;
        String receiptNo;
        BigDecimal capacity;
        LocalDate writeoffDate;
        if (receiptTypeEnum == ErpExtWriteoffReceiptTypeEnum.RECEIPT) {
            ErpFinanceReceiptDO receipt = financeReceiptService.getFinanceReceipt(reqVO.getReceiptId());
            if (receipt == null) {
                throw exception(WRITEOFF_RECEIPT_NOT_EXISTS);
            }
            if (!ErpAuditStatus.APPROVE.getStatus().equals(receipt.getStatus())) {
                throw exception(WRITEOFF_RECEIPT_STATUS_INVALID);
            }
            partyId = receipt.getCustomerId();
            receiptNo = receipt.getNo();
            capacity = scale2(receipt.getTotalPrice());
            writeoffDate = receipt.getReceiptTime() != null ? receipt.getReceiptTime().toLocalDate() : LocalDate.now();
        } else {
            ErpFinancePaymentDO payment = financePaymentService.getFinancePayment(reqVO.getReceiptId());
            if (payment == null) {
                throw exception(WRITEOFF_RECEIPT_NOT_EXISTS);
            }
            if (!ErpAuditStatus.APPROVE.getStatus().equals(payment.getStatus())) {
                throw exception(WRITEOFF_RECEIPT_STATUS_INVALID);
            }
            partyId = payment.getSupplierId();
            receiptNo = payment.getNo();
            capacity = scale2(payment.getTotalPrice());
            writeoffDate = payment.getPaymentTime() != null ? payment.getPaymentTime().toLocalDate() : LocalDate.now();
        }

        // 2. 校验收/付款单可核销额度：有效核销净额 + 本次核销不得超过单据合计金额（支持负数退款单）
        BigDecimal allocated = sumActiveByReceipt(receiptType, reqVO.getReceiptId());
        BigDecimal newAllocated = allocated.add(amount);
        BigDecimal cap = capacity != null ? capacity : ZERO;
        if (cap.signum() > 0) {
            if (newAllocated.signum() < 0 || newAllocated.compareTo(cap) > 0) {
                throw exception(WRITEOFF_OVER_RECEIPT);
            }
        } else if (cap.signum() < 0) {
            if (newAllocated.signum() > 0 || newAllocated.compareTo(cap) < 0) {
                throw exception(WRITEOFF_OVER_RECEIPT);
            }
        } else if (newAllocated.signum() != 0) {
            throw exception(WRITEOFF_OVER_RECEIPT);
        }

        // 3. 锁定应收/应付单并核销
        return applyInternal(receiptType, reqVO.getReceiptId(), receiptNo, billType, reqVO.getBillId(),
                amount, writeoffDate, remark, partyId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyAuto(Integer receiptType, Long receiptId, String receiptNo, Integer billType, Long billId,
                          BigDecimal amount, LocalDate writeoffDate, String remark) {
        return applyInternal(receiptType, receiptId, receiptNo, billType, billId,
                amount, writeoffDate != null ? writeoffDate : LocalDate.now(), remark, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reverseByReceipt(Integer receiptType, Long receiptId) {
        ErpExtWriteoffReceiptTypeEnum receiptTypeEnum = ErpExtWriteoffReceiptTypeEnum.valueOf(receiptType);
        if (receiptTypeEnum == null) {
            throw exception(WRITEOFF_RECEIPT_TYPE_INVALID);
        }
        if (receiptId == null) {
            return;
        }
        List<ErpExtWriteoffItemDO> actives = writeoffMapper.selectActiveListByReceipt(receiptType, receiptId);
        if (actives == null || actives.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        for (ErpExtWriteoffItemDO writeoff : actives) {
            BigDecimal amount = nvl(writeoff.getAmount());
            if (ErpExtWriteoffBillTypeEnum.AR.getType().equals(writeoff.getBillType())) {
                ErpExtArBillDO bill = arBillMapper.selectByIdForUpdate(writeoff.getBillId());
                if (bill == null) {
                    throw exception(WRITEOFF_BILL_NOT_EXISTS);
                }
                BigDecimal settled = scale2(nvl(bill.getSettledAmount()).subtract(amount));
                bill.setSettledAmount(settled);
                if (!ErpExtBillStatusEnum.VOID.getStatus().equals(bill.getStatus())) {
                    bill.setStatus(calcStatus(nvl(bill.getTotalAmount()), settled));
                }
                arBillMapper.updateById(bill);
            } else if (ErpExtWriteoffBillTypeEnum.AP.getType().equals(writeoff.getBillType())) {
                ErpExtApBillDO bill = apBillMapper.selectByIdForUpdate(writeoff.getBillId());
                if (bill == null) {
                    throw exception(WRITEOFF_BILL_NOT_EXISTS);
                }
                BigDecimal settled = scale2(nvl(bill.getSettledAmount()).subtract(amount));
                bill.setSettledAmount(settled);
                if (!ErpExtBillStatusEnum.VOID.getStatus().equals(bill.getStatus())) {
                    bill.setStatus(calcStatus(nvl(bill.getTotalAmount()), settled));
                }
                apBillMapper.updateById(bill);
            } else {
                throw exception(WRITEOFF_BILL_TYPE_INVALID);
            }
            writeoff.setStatus(ErpExtWriteoffStatusEnum.REVERSED.getStatus());
            writeoff.setReverseTime(now);
            writeoffMapper.updateById(writeoff);
        }
    }

    @Override
    public List<ErpExtWriteoffItemDO> getWriteoffList(Integer receiptType, Long receiptId,
                                                      Integer billType, Long billId) {
        return writeoffMapper.selectList(receiptType, receiptId, billType, billId);
    }

    @Override
    public List<ErpExtWriteoffItemDO> getActiveListByReceipt(Integer receiptType, Long receiptId) {
        if (receiptId == null || ErpExtWriteoffReceiptTypeEnum.valueOf(receiptType) == null) {
            return List.of();
        }
        return writeoffMapper.selectActiveListByReceipt(receiptType, receiptId);
    }

    // ========== 内部方法 ==========

    private Long applyInternal(Integer receiptType, Long receiptId, String receiptNo,
                               Integer billType, Long billId, BigDecimal amount,
                               LocalDate writeoffDate, String remark, Long expectedPartyId) {
        ErpExtWriteoffReceiptTypeEnum receiptTypeEnum = ErpExtWriteoffReceiptTypeEnum.valueOf(receiptType);
        if (receiptTypeEnum == null) {
            throw exception(WRITEOFF_RECEIPT_TYPE_INVALID);
        }
        ErpExtWriteoffBillTypeEnum billTypeEnum = ErpExtWriteoffBillTypeEnum.valueOf(billType);
        if (billTypeEnum == null) {
            throw exception(WRITEOFF_BILL_TYPE_INVALID);
        }
        if ((receiptTypeEnum == ErpExtWriteoffReceiptTypeEnum.RECEIPT
                && billTypeEnum != ErpExtWriteoffBillTypeEnum.AR)
                || (receiptTypeEnum == ErpExtWriteoffReceiptTypeEnum.PAYMENT
                && billTypeEnum != ErpExtWriteoffBillTypeEnum.AP)) {
            throw exception(WRITEOFF_BILL_TYPE_INVALID);
        }
        if (receiptId == null) {
            throw exception(WRITEOFF_RECEIPT_NOT_EXISTS);
        }
        if (billId == null) {
            throw exception(WRITEOFF_BILL_NOT_EXISTS);
        }
        if (amount == null) {
            throw exception(WRITEOFF_AMOUNT_INVALID);
        }
        BigDecimal scaledAmount = scale2(amount);
        if (scaledAmount.signum() == 0) {
            throw exception(WRITEOFF_AMOUNT_INVALID);
        }

        // 1. 锁定应收/应付单并读取当前余额与往来单位
        BigDecimal total;
        BigDecimal settled;
        Long partyId;
        String billNo;
        Integer billStatus;
        if (billTypeEnum == ErpExtWriteoffBillTypeEnum.AR) {
            ErpExtArBillDO bill = arBillMapper.selectByIdForUpdate(billId);
            if (bill == null) {
                throw exception(WRITEOFF_BILL_NOT_EXISTS);
            }
            total = nvl(bill.getTotalAmount());
            settled = nvl(bill.getSettledAmount());
            partyId = bill.getCustomerId();
            billNo = bill.getBillNo();
            billStatus = bill.getStatus();
        } else {
            ErpExtApBillDO bill = apBillMapper.selectByIdForUpdate(billId);
            if (bill == null) {
                throw exception(WRITEOFF_BILL_NOT_EXISTS);
            }
            total = nvl(bill.getTotalAmount());
            settled = nvl(bill.getSettledAmount());
            partyId = bill.getSupplierId();
            billNo = bill.getBillNo();
            billStatus = bill.getStatus();
        }
        if (expectedPartyId != null && !expectedPartyId.equals(partyId)) {
            throw exception(WRITEOFF_PARTY_MISMATCH);
        }
        if (billStatus == null || ErpExtBillStatusEnum.VOID.getStatus().equals(billStatus)
                || ErpExtBillStatusEnum.SETTLED.getStatus().equals(billStatus)) {
            throw exception(WRITEOFF_BILL_STATUS_INVALID);
        }
        BigDecimal remaining = total.subtract(settled);
        if (remaining.signum() == 0) {
            throw exception(WRITEOFF_BILL_STATUS_INVALID);
        }
        // 2. 方向与余额一致，且不得超过未核销余额
        if (remaining.signum() > 0 && scaledAmount.signum() < 0) {
            throw exception(WRITEOFF_SIGN_MISMATCH);
        }
        if (remaining.signum() < 0 && scaledAmount.signum() > 0) {
            throw exception(WRITEOFF_SIGN_MISMATCH);
        }
        if (scaledAmount.abs().compareTo(remaining.abs()) > 0) {
            throw exception(WRITEOFF_OVER_BILL);
        }
        // 3. 更新单据已核销金额与状态
        BigDecimal newSettled = scale2(settled.add(scaledAmount));
        Integer newStatus = calcStatus(total, newSettled);
        if (billTypeEnum == ErpExtWriteoffBillTypeEnum.AR) {
            ErpExtArBillDO bill = new ErpExtArBillDO();
            bill.setId(billId);
            bill.setSettledAmount(newSettled);
            bill.setStatus(newStatus);
            arBillMapper.updateById(bill);
        } else {
            ErpExtApBillDO bill = new ErpExtApBillDO();
            bill.setId(billId);
            bill.setSettledAmount(newSettled);
            bill.setStatus(newStatus);
            apBillMapper.updateById(bill);
        }
        // 4. 写入核销明细
        ErpExtWriteoffItemDO writeoff = ErpExtWriteoffItemDO.builder()
                .receiptType(receiptType)
                .receiptId(receiptId)
                .receiptNo(receiptNo)
                .billType(billType)
                .billId(billId)
                .billNo(billNo)
                .amount(scaledAmount)
                .status(ErpExtWriteoffStatusEnum.ACTIVE.getStatus())
                .writeoffDate(writeoffDate != null ? writeoffDate : LocalDate.now())
                .remark(remark)
                .build();
        writeoffMapper.insert(writeoff);
        return writeoff.getId();
    }

    private BigDecimal sumActiveByReceipt(Integer receiptType, Long receiptId) {
        BigDecimal sum = ZERO;
        List<ErpExtWriteoffItemDO> actives = writeoffMapper.selectActiveListByReceipt(receiptType, receiptId);
        if (actives != null) {
            for (ErpExtWriteoffItemDO item : actives) {
                sum = sum.add(nvl(item.getAmount()));
            }
        }
        return sum;
    }

    private static Integer calcStatus(BigDecimal total, BigDecimal settled) {
        if (settled.compareTo(total) == 0) {
            return ErpExtBillStatusEnum.SETTLED.getStatus();
        }
        if (settled.signum() == 0) {
            return ErpExtBillStatusEnum.OPEN.getStatus();
        }
        return ErpExtBillStatusEnum.PARTIAL.getStatus();
    }

    private static BigDecimal scale2(BigDecimal value) {
        if (value == null) {
            return ZERO;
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
