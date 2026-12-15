package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentSaveReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAdvancePaymentSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAdvanceReceiptSaveReqVO;

/**
 * 收付款单包装与审核编排 Service（FR-FI-01/02）
 *
 * <p>复用上游 erp_finance_receipt / erp_finance_payment 单据；ext 负责：
 * ① 创建/修改前修复来源单据可空金额（upstream-patches #4）；
 * ② 预收/预付款单（无来源明细的收付款单）；
 * ③ 审核时按明细自动核销应收/应付单，反审核时冲销核销记录；
 * ④ 禁止审核本人创建的收付款单（BR-05）。
 */
public interface ErpExtFinanceSettlementService {

    /** 创建收款单（先修复来源单据可空金额，再委托上游创建） */
    Long createReceipt(ErpFinanceReceiptSaveReqVO reqVO);

    /** 修改收款单（先修复来源单据可空金额，再委托上游修改） */
    void updateReceipt(ErpFinanceReceiptSaveReqVO reqVO);

    /** 创建预收款单（无来源明细，作为预收款，后续可手工核销） */
    Long createAdvanceReceipt(ErpExtAdvanceReceiptSaveReqVO reqVO);

    /** 审核收款单：校验非创建人 → 按明细自动核销应收单 → 上游状态置为已审核 */
    void approveReceipt(Long receiptId, Long operatorId);

    /** 反审核收款单：冲销核销记录 → 上游状态置为未审核 */
    void unapproveReceipt(Long receiptId, Long operatorId);

    /** 创建付款单（先修复来源单据可空金额，再委托上游创建） */
    Long createPayment(ErpFinancePaymentSaveReqVO reqVO);

    /** 修改付款单（先修复来源单据可空金额，再委托上游修改） */
    void updatePayment(ErpFinancePaymentSaveReqVO reqVO);

    /** 创建预付款单（无来源明细，作为预付款，后续可手工核销） */
    Long createAdvancePayment(ErpExtAdvancePaymentSaveReqVO reqVO);

    /** 审核付款单：校验非创建人 → 按明细自动核销应付单 → 上游状态置为已审核 */
    void approvePayment(Long paymentId, Long operatorId);

    /** 反审核付款单：冲销核销记录 → 上游状态置为未审核 */
    void unapprovePayment(Long paymentId, Long operatorId);

}
