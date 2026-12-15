package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 单据审批业务类型（PRD FR-SD-02 / FR-MM-02 / BR-05）
 */
@Getter
@AllArgsConstructor
public enum ErpExtApprovalBizTypeEnum {

    /** 销售订单：erp_sale_order.id */
    SALE_ORDER(1, "销售订单"),
    /** 采购订单：erp_purchase_order.id */
    PURCHASE_ORDER(2, "采购订单");

    private final Integer type;
    private final String name;

    public static ErpExtApprovalBizTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtApprovalBizTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
