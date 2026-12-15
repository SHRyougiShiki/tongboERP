package cn.iocoder.yudao.module.erpext.service.approval;

import cn.iocoder.yudao.module.erpext.controller.admin.approval.vo.ErpExtApprovalSubmitRespVO;

/**
 * 销售/采购订单审批编排 Service（PRD FR-SD-02 / FR-MM-02 / BR-05 / FR-INV-10）
 *
 * <p>流程：校验单据 → 按业务参数阈值判断是否需要人工审批 → 创建审批记录；
 * 阈值内自动通过，超阈值等待人工审批（禁止提交人自批）。
 * 审批通过时在同一事务内调用上游 {@code Erp*OrderService.update*OrderStatus(id, 20)}，
 * 销售订单额外按物料扩展默认仓库占用库存（可用量不足时只占用现有可用量，不阻断审核）。
 */
public interface ErpExtOrderApprovalService {

    /** 提交销售订单审批（阈值内自动通过） */
    ErpExtApprovalSubmitRespVO submitSaleOrder(Long orderId, Long operatorId);

    /** 销售订单人工审批通过（自批禁止） */
    void approveSaleOrder(Long orderId, Long approverId);

    /** 驳回销售订单审批 */
    void rejectSaleOrder(Long orderId, Long approverId, String reason);

    /** 撤回销售订单审批（仅提交人） */
    void withdrawSaleOrder(Long orderId, Long operatorId);

    /** 提交采购订单审批（阈值内自动通过） */
    ErpExtApprovalSubmitRespVO submitPurchaseOrder(Long orderId, Long operatorId);

    /** 采购订单人工审批通过（自批禁止） */
    void approvePurchaseOrder(Long orderId, Long approverId);

    /** 驳回采购订单审批 */
    void rejectPurchaseOrder(Long orderId, Long approverId, String reason);

    /** 撤回采购订单审批（仅提交人） */
    void withdrawPurchaseOrder(Long orderId, Long operatorId);

}
