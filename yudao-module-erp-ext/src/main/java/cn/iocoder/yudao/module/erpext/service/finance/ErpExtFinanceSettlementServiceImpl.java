package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentSaveReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinancePaymentDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinancePaymentItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceReceiptItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFinancePaymentMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFinanceReceiptMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.enums.common.ErpBizTypeEnum;
import cn.iocoder.yudao.module.erp.service.finance.ErpAccountService;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinancePaymentService;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinanceReceiptService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseInService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseReturnService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpSupplierService;
import cn.iocoder.yudao.module.erp.service.sale.ErpCustomerService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOutService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleReturnService;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAdvancePaymentSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAdvanceReceiptSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffBillTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffReceiptTypeEnum;
import cn.iocoder.yudao.module.erpext.service.common.ErpExtFinanceSourceRepairService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ADVANCE_ACCOUNT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ADVANCE_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ADVANCE_PARTY_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ADVANCE_TIME_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_PARAM_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_ITEM_PARTY_MISMATCH;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_ITEM_SOURCE_NOT_APPROVED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_ITEM_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_SELF_APPROVE_FORBIDDEN;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_RECEIPT_NOT_EXISTS;

/**
 * 收付款单包装与审核编排 Service 实现类
 */
@Service
@Validated
public class ErpExtFinanceSettlementServiceImpl implements ErpExtFinanceSettlementService {

    @Resource
    private ErpFinanceReceiptService financeReceiptService;

    @Resource
    private ErpFinancePaymentService financePaymentService;

    @Resource
    private ErpFinanceReceiptMapper financeReceiptMapper;

    @Resource
    private ErpFinancePaymentMapper financePaymentMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private ErpCustomerService customerService;

    @Resource
    private ErpSupplierService supplierService;

    @Resource
    private ErpAccountService accountService;

    @Resource
    private ErpSaleOutService saleOutService;

    @Resource
    private ErpSaleReturnService saleReturnService;

    @Resource
    private ErpPurchaseInService purchaseInService;

    @Resource
    private ErpPurchaseReturnService purchaseReturnService;

    @Resource
    private ErpExtArBillService arBillService;

    @Resource
    private ErpExtApBillService apBillService;

    @Resource
    private ErpExtWriteoffService writeoffService;

    @Resource
    private ErpExtFinanceSourceRepairService sourceRepairService;

    // ========== 收款单 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReceipt(ErpFinanceReceiptSaveReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        if (reqVO.getItems() != null) {
            for (ErpFinanceReceiptSaveReqVO.Item item : reqVO.getItems()) {
                if (item != null) {
                    sourceRepairService.repairReceiptSource(item.getBizType(), item.getBizId());
                }
            }
        }
        return financeReceiptService.createFinanceReceipt(reqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReceipt(ErpFinanceReceiptSaveReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        if (reqVO.getItems() != null) {
            for (ErpFinanceReceiptSaveReqVO.Item item : reqVO.getItems()) {
                if (item != null) {
                    sourceRepairService.repairReceiptSource(item.getBizType(), item.getBizId());
                }
            }
        }
        financeReceiptService.updateFinanceReceipt(reqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAdvanceReceipt(ErpExtAdvanceReceiptSaveReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        if (reqVO.getCustomerId() == null) {
            throw exception(ADVANCE_PARTY_REQUIRED);
        }
        if (reqVO.getAccountId() == null) {
            throw exception(ADVANCE_ACCOUNT_REQUIRED);
        }
        if (reqVO.getReceiptTime() == null) {
            throw exception(ADVANCE_TIME_REQUIRED);
        }
        BigDecimal amount = scale2(reqVO.getAmount());
        if (amount == null || amount.signum() <= 0) {
            throw exception(ADVANCE_AMOUNT_INVALID);
        }
        String remark = normalizeRemark(reqVO.getRemark());
        customerService.validateCustomer(reqVO.getCustomerId());
        accountService.validateAccount(reqVO.getAccountId());
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_RECEIPT_NO_PREFIX);
        ErpFinanceReceiptDO receipt = ErpFinanceReceiptDO.builder()
                .no(no)
                .status(ErpAuditStatus.PROCESS.getStatus())
                .receiptTime(reqVO.getReceiptTime())
                .financeUserId(reqVO.getFinanceUserId())
                .customerId(reqVO.getCustomerId())
                .accountId(reqVO.getAccountId())
                .totalPrice(amount)
                .discountPrice(BigDecimal.ZERO)
                .receiptPrice(amount)
                .remark(remark)
                .build();
        financeReceiptMapper.insert(receipt);
        return receipt.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveReceipt(Long receiptId, Long operatorId) {
        validateOperator(operatorId);
        ErpFinanceReceiptDO receipt = receiptId == null ? null : financeReceiptService.getFinanceReceipt(receiptId);
        if (receipt == null) {
            throw exception(WRITEOFF_RECEIPT_NOT_EXISTS);
        }
        if (!ErpAuditStatus.PROCESS.getStatus().equals(receipt.getStatus())) {
            throw exception(RECEIPT_STATUS_INVALID);
        }
        validateNotCreator(receipt.getCreator(), operatorId);
        List<ErpFinanceReceiptItemDO> items = financeReceiptService.getFinanceReceiptItemListByReceiptId(receiptId);
        LocalDate writeoffDate = receipt.getReceiptTime() != null
                ? receipt.getReceiptTime().toLocalDate() : LocalDate.now();
        if (items != null) {
            for (ErpFinanceReceiptItemDO item : items) {
                processReceiptItem(receipt, item, writeoffDate);
            }
        }
        financeReceiptService.updateFinanceReceiptStatus(receiptId, ErpAuditStatus.APPROVE.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unapproveReceipt(Long receiptId, Long operatorId) {
        validateOperator(operatorId);
        ErpFinanceReceiptDO receipt = receiptId == null ? null : financeReceiptService.getFinanceReceipt(receiptId);
        if (receipt == null) {
            throw exception(WRITEOFF_RECEIPT_NOT_EXISTS);
        }
        if (!ErpAuditStatus.APPROVE.getStatus().equals(receipt.getStatus())) {
            throw exception(RECEIPT_STATUS_INVALID);
        }
        writeoffService.reverseByReceipt(ErpExtWriteoffReceiptTypeEnum.RECEIPT.getType(), receiptId);
        financeReceiptService.updateFinanceReceiptStatus(receiptId, ErpAuditStatus.PROCESS.getStatus());
    }

    // ========== 付款单 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPayment(ErpFinancePaymentSaveReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        if (reqVO.getItems() != null) {
            for (ErpFinancePaymentSaveReqVO.Item item : reqVO.getItems()) {
                if (item != null) {
                    sourceRepairService.repairPaymentSource(item.getBizType(), item.getBizId());
                }
            }
        }
        return financePaymentService.createFinancePayment(reqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePayment(ErpFinancePaymentSaveReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        if (reqVO.getItems() != null) {
            for (ErpFinancePaymentSaveReqVO.Item item : reqVO.getItems()) {
                if (item != null) {
                    sourceRepairService.repairPaymentSource(item.getBizType(), item.getBizId());
                }
            }
        }
        financePaymentService.updateFinancePayment(reqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAdvancePayment(ErpExtAdvancePaymentSaveReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        if (reqVO.getSupplierId() == null) {
            throw exception(ADVANCE_PARTY_REQUIRED);
        }
        if (reqVO.getAccountId() == null) {
            throw exception(ADVANCE_ACCOUNT_REQUIRED);
        }
        if (reqVO.getPaymentTime() == null) {
            throw exception(ADVANCE_TIME_REQUIRED);
        }
        BigDecimal amount = scale2(reqVO.getAmount());
        if (amount == null || amount.signum() <= 0) {
            throw exception(ADVANCE_AMOUNT_INVALID);
        }
        String remark = normalizeRemark(reqVO.getRemark());
        supplierService.validateSupplier(reqVO.getSupplierId());
        accountService.validateAccount(reqVO.getAccountId());
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_PAYMENT_NO_PREFIX);
        ErpFinancePaymentDO payment = ErpFinancePaymentDO.builder()
                .no(no)
                .status(ErpAuditStatus.PROCESS.getStatus())
                .paymentTime(reqVO.getPaymentTime())
                .financeUserId(reqVO.getFinanceUserId())
                .supplierId(reqVO.getSupplierId())
                .accountId(reqVO.getAccountId())
                .totalPrice(amount)
                .discountPrice(BigDecimal.ZERO)
                .paymentPrice(amount)
                .remark(remark)
                .build();
        financePaymentMapper.insert(payment);
        return payment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvePayment(Long paymentId, Long operatorId) {
        validateOperator(operatorId);
        ErpFinancePaymentDO payment = paymentId == null ? null : financePaymentService.getFinancePayment(paymentId);
        if (payment == null) {
            throw exception(WRITEOFF_RECEIPT_NOT_EXISTS);
        }
        if (!ErpAuditStatus.PROCESS.getStatus().equals(payment.getStatus())) {
            throw exception(RECEIPT_STATUS_INVALID);
        }
        validateNotCreator(payment.getCreator(), operatorId);
        List<ErpFinancePaymentItemDO> items = financePaymentService.getFinancePaymentItemListByPaymentId(paymentId);
        LocalDate writeoffDate = payment.getPaymentTime() != null
                ? payment.getPaymentTime().toLocalDate() : LocalDate.now();
        if (items != null) {
            for (ErpFinancePaymentItemDO item : items) {
                processPaymentItem(payment, item, writeoffDate);
            }
        }
        financePaymentService.updateFinancePaymentStatus(paymentId, ErpAuditStatus.APPROVE.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unapprovePayment(Long paymentId, Long operatorId) {
        validateOperator(operatorId);
        ErpFinancePaymentDO payment = paymentId == null ? null : financePaymentService.getFinancePayment(paymentId);
        if (payment == null) {
            throw exception(WRITEOFF_RECEIPT_NOT_EXISTS);
        }
        if (!ErpAuditStatus.APPROVE.getStatus().equals(payment.getStatus())) {
            throw exception(RECEIPT_STATUS_INVALID);
        }
        writeoffService.reverseByReceipt(ErpExtWriteoffReceiptTypeEnum.PAYMENT.getType(), paymentId);
        financePaymentService.updateFinancePaymentStatus(paymentId, ErpAuditStatus.PROCESS.getStatus());
    }

    // ========== 内部方法 ==========

    private void processReceiptItem(ErpFinanceReceiptDO receipt, ErpFinanceReceiptItemDO item, LocalDate writeoffDate) {
        if (item == null) {
            return;
        }
        BigDecimal amount = scale2(item.getReceiptPrice());
        if (item.getReceiptPrice() == null) {
            throw exception(WRITEOFF_AMOUNT_INVALID);
        }
        Long billId;
        if (ErpBizTypeEnum.SALE_OUT.getType().equals(item.getBizType())) {
            ErpSaleOutDO saleOut = item.getBizId() == null ? null : saleOutService.getSaleOut(item.getBizId());
            if (saleOut == null || !ErpAuditStatus.APPROVE.getStatus().equals(saleOut.getStatus())) {
                throw exception(RECEIPT_ITEM_SOURCE_NOT_APPROVED);
            }
            if (!Objects.equals(saleOut.getCustomerId(), receipt.getCustomerId())) {
                throw exception(RECEIPT_ITEM_PARTY_MISMATCH);
            }
            ErpExtArBillDO bill = arBillService.ensureBillForSaleOut(item.getBizId());
            billId = bill.getId();
        } else if (ErpBizTypeEnum.SALE_RETURN.getType().equals(item.getBizType())) {
            ErpSaleReturnDO saleReturn = item.getBizId() == null ? null : saleReturnService.getSaleReturn(item.getBizId());
            if (saleReturn == null || !ErpAuditStatus.APPROVE.getStatus().equals(saleReturn.getStatus())) {
                throw exception(RECEIPT_ITEM_SOURCE_NOT_APPROVED);
            }
            if (!Objects.equals(saleReturn.getCustomerId(), receipt.getCustomerId())) {
                throw exception(RECEIPT_ITEM_PARTY_MISMATCH);
            }
            ErpExtArBillDO bill = arBillService.ensureBillForSaleReturn(item.getBizId());
            billId = bill.getId();
        } else {
            throw exception(RECEIPT_ITEM_TYPE_INVALID);
        }
        if (amount.signum() == 0) {
            return;
        }
        writeoffService.applyAuto(ErpExtWriteoffReceiptTypeEnum.RECEIPT.getType(), receipt.getId(), receipt.getNo(),
                ErpExtWriteoffBillTypeEnum.AR.getType(), billId, amount, writeoffDate,
                "收款单[" + receipt.getNo() + "]审核自动核销");
    }

    private void processPaymentItem(ErpFinancePaymentDO payment, ErpFinancePaymentItemDO item, LocalDate writeoffDate) {
        if (item == null) {
            return;
        }
        if (item.getPaymentPrice() == null) {
            throw exception(WRITEOFF_AMOUNT_INVALID);
        }
        BigDecimal amount = scale2(item.getPaymentPrice());
        Long billId;
        if (ErpBizTypeEnum.PURCHASE_IN.getType().equals(item.getBizType())) {
            ErpPurchaseInDO purchaseIn = item.getBizId() == null ? null : purchaseInService.getPurchaseIn(item.getBizId());
            if (purchaseIn == null || !ErpAuditStatus.APPROVE.getStatus().equals(purchaseIn.getStatus())) {
                throw exception(RECEIPT_ITEM_SOURCE_NOT_APPROVED);
            }
            if (!Objects.equals(purchaseIn.getSupplierId(), payment.getSupplierId())) {
                throw exception(RECEIPT_ITEM_PARTY_MISMATCH);
            }
            ErpExtApBillDO bill = apBillService.ensureBillForPurchaseIn(item.getBizId());
            billId = bill.getId();
        } else if (ErpBizTypeEnum.PURCHASE_RETURN.getType().equals(item.getBizType())) {
            ErpPurchaseReturnDO purchaseReturn = item.getBizId() == null ? null
                    : purchaseReturnService.getPurchaseReturn(item.getBizId());
            if (purchaseReturn == null || !ErpAuditStatus.APPROVE.getStatus().equals(purchaseReturn.getStatus())) {
                throw exception(RECEIPT_ITEM_SOURCE_NOT_APPROVED);
            }
            if (!Objects.equals(purchaseReturn.getSupplierId(), payment.getSupplierId())) {
                throw exception(RECEIPT_ITEM_PARTY_MISMATCH);
            }
            ErpExtApBillDO bill = apBillService.ensureBillForPurchaseReturn(item.getBizId());
            billId = bill.getId();
        } else {
            throw exception(RECEIPT_ITEM_TYPE_INVALID);
        }
        if (amount.signum() == 0) {
            return;
        }
        writeoffService.applyAuto(ErpExtWriteoffReceiptTypeEnum.PAYMENT.getType(), payment.getId(), payment.getNo(),
                ErpExtWriteoffBillTypeEnum.AP.getType(), billId, amount, writeoffDate,
                "付款单[" + payment.getNo() + "]审核自动核销");
    }

    private static void validateOperator(Long operatorId) {
        if (operatorId == null) {
            throw exception(FINANCE_OPERATOR_REQUIRED);
        }
    }

    private static void validateNotCreator(String creator, Long operatorId) {
        if (creator != null && Objects.equals(creator, String.valueOf(operatorId))) {
            throw exception(RECEIPT_SELF_APPROVE_FORBIDDEN);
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

}
