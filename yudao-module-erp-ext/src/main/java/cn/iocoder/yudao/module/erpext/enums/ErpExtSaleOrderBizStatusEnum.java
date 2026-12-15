package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 销售订单扩展业务状态（FR-SD-06：正常 / 已关闭 / 已取消）
 *
 * <p>上游 erp_sale_order.status 只有未审核(10)/已审核(20)，关闭/取消属于执行层面的状态，
 * 记录在 erp_ext_sale_order_ext.biz_status，不改上游状态值。
 */
@Getter
@AllArgsConstructor
public enum ErpExtSaleOrderBizStatusEnum {

    /** 正常：可提交审批、出库、变更 */
    NORMAL(0, "正常"),
    /** 已关闭：未执行部分不再执行，占用已释放，仍可处理退货 */
    CLOSED(1, "已关闭"),
    /** 已取消：未发生出库/退货前作废，占用已释放，不可恢复 */
    CANCELLED(2, "已取消");

    private final Integer status;
    private final String name;

    public static ErpExtSaleOrderBizStatusEnum valueOf(Integer status) {
        if (status == null) {
            return null;
        }
        for (ErpExtSaleOrderBizStatusEnum e : values()) {
            if (e.status.equals(status)) {
                return e;
            }
        }
        return null;
    }

}
