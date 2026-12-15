package cn.iocoder.yudao.module.erpext.service.approval;

import cn.iocoder.yudao.module.erpext.dal.dataobject.approval.ErpExtApprovalDO;

import java.util.List;

/**
 * 单据审批记录 Service（PRD FR-FND-04 / BR-05）
 *
 * <p>负责审批记录的持久化与状态迁移；具体单据的阈值判断、调用上游审核/占用库存等编排逻辑见
 * {@link ErpExtOrderApprovalService}。
 */
public interface ErpExtApprovalService {

    /** 查询单据的全部审批记录（倒序） */
    List<ErpExtApprovalDO> getApprovalList(Integer bizType, Long bizId);

    /**
     * 创建一条「审批中」记录。同一单据已有待审批记录时抛 APPROVAL_PENDING_EXISTS（并发由唯一索引兜底）。
     */
    Long createPending(Integer bizType, Long bizId, String bizNo, Long submitterId);

    /** 阈值内自动通过：审批中 → 已通过（auto_approved=1，无审批人） */
    void markAutoApproved(Long id);

    /** 获取并锁定当前待审批记录（SELECT ... FOR UPDATE），不存在抛 APPROVAL_NOT_PENDING */
    ErpExtApprovalDO getPendingForUpdate(Integer bizType, Long bizId);

    /** 人工审批通过：审批中 → 已通过 */
    void markApproved(Long id, Long approverId);

    /** 驳回：审批中 → 已驳回 */
    void markRejected(Long id, Long approverId, String reason);

    /** 撤回：审批中 → 已撤回 */
    void markWithdrawn(Long id);

}
