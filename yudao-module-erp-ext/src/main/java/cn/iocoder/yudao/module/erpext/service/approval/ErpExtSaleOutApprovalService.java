package cn.iocoder.yudao.module.erpext.service.approval;

/**
 * 销售出库审核编排 Service（PRD FR-SD-04 / FR-INV-10 / BR-05）
 *
 * <p>出库审核 = 核销销售订单占用 + 上游库存过账（扣减现存量、写库存流水），两者在同一事务中完成。
 */
public interface ErpExtSaleOutApprovalService {

    /**
     * 审核销售出库单（未审核 → 已审核）。
     *
     * @param outId      销售出库单编号
     * @param operatorId 当前操作人（不能是该单据的创建人）
     */
    void approveSaleOut(Long outId, Long operatorId);

    /**
     * 反审核销售出库单（已审核 → 未审核）：上游恢复现存量并写反向流水；
     * 若所属销售订单仍为正常状态，把本次出库数量重新占用（E3 出库占用闭环）。
     *
     * @param outId      销售出库单编号
     * @param operatorId 当前操作人
     */
    void unapproveSaleOut(Long outId, Long operatorId);

}
