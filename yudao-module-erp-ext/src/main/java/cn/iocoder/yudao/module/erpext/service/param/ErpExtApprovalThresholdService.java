package cn.iocoder.yudao.module.erpext.service.param;

import java.math.BigDecimal;

/**
 * 审批阈值读取服务（PRD FR-FND-08 / BR-05）
 *
 * <p>面向业务单据（销售订单、采购订单、生产超领、盘点盘亏等）提供语义化阈值与开关，
 * 底层统一读取 {@link ErpExtBizParamService}（数据库覆盖值优先，否则注册表默认值）。
 *
 * <p>判定语义：严格大于阈值才需要审批（{@code >}）；等于阈值不需要审批。
 */
public interface ErpExtApprovalThresholdService {

    /** 销售订单金额审批阈值（含税，元） */
    BigDecimal getSaleOrderAmountThreshold();

    /** 销售折扣率审批阈值（整单优惠比例，%） */
    BigDecimal getSaleOrderDiscountThreshold();

    /** 采购订单金额审批阈值（含税，元） */
    BigDecimal getPurchaseOrderAmountThreshold();

    /** 生产超领比例阈值（%） */
    BigDecimal getOverIssueRatioThreshold();

    /** 盘亏金额审批阈值（元） */
    BigDecimal getStockCheckLossAmountThreshold();

    /** 默认税率（%） */
    BigDecimal getDefaultTaxRate();

    /** 客户信用额度是否启用 */
    boolean isCreditLimitEnabled();

    /** 盘点是否盲盘 */
    boolean isStockCheckBlindEnabled();

    /** 工单下达是否按 BOM 预留库存 */
    boolean isWorkOrderReserveEnabled();

    /** BOM 生效是否需审批 */
    boolean isBomApprovalEnabled();

    /** 收入确认时点：OUT=出库确认，INVOICE=开票确认 */
    String getRevenueConfirmTiming();

    /** 销售订单含税总额是否需要审批 */
    boolean isSaleOrderAmountNeedApproval(BigDecimal totalAmount);

    /** 销售整单优惠比例（%）是否需要审批 */
    boolean isSaleDiscountNeedApproval(BigDecimal discountPercent);

    /** 采购订单含税总额是否需要审批 */
    boolean isPurchaseOrderAmountNeedApproval(BigDecimal totalAmount);

    /** 生产超领比例（%）是否需要审批 */
    boolean isOverIssueNeedApproval(BigDecimal overIssueRatioPercent);

    /** 盘亏金额是否需要审批 */
    boolean isStockCheckLossNeedApproval(BigDecimal lossAmount);

}
