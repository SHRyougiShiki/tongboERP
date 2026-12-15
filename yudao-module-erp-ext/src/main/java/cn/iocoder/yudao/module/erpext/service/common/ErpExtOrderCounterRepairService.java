package cn.iocoder.yudao.module.erpext.service.common;

/**
 * 订单执行数量字段修复 Service（绕上游缺陷，见 docs/upstream-patches.md #1）
 *
 * <p>上游销售订单/采购订单明细与表头的 out_count/in_count/return_count 建表默认为 NULL，
 * 而上游 {@code updateSaleOrderOutCount} / {@code updateSaleOrderReturnCount} /
 * {@code updatePurchaseOrderInCount} 等方法直接对可空字段调用 compareTo 导致 NPE，
 * 使新建订单后的首次出库/入库/退货/反审核失败。
 *
 * <p>绕过方式：不改上游源码，在 ext 审批通过（订单转为已审核）前，把这些字段中为 NULL 的值补成 0。
 * 订单必须经 ext 审批编排审核后，才允许上游创建出库/入库单（上游本身也校验订单已审核）。
 */
public interface ErpExtOrderCounterRepairService {

    /** 把销售订单头/行的 outCount、returnCount 中的 NULL 补为 0 */
    void repairSaleOrderCounters(Long orderId);

    /** 把采购订单头/行的 inCount、returnCount 中的 NULL 补为 0 */
    void repairPurchaseOrderCounters(Long orderId);

}
