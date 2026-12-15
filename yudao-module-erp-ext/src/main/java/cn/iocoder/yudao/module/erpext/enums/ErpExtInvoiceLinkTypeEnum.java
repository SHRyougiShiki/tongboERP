package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 发票关联单据类型（FR-FI-03）
 */
@Getter
@AllArgsConstructor
public enum ErpExtInvoiceLinkTypeEnum {

    NONE(0, "无"),
    SALE_ORDER(1, "销售订单"),
    SALE_OUT(2, "销售出库"),
    SALE_RETURN(3, "销售退货"),
    PURCHASE_ORDER(4, "采购订单"),
    PURCHASE_IN(5, "采购入库"),
    PURCHASE_RETURN(6, "采购退货"),
    RECEIPT(7, "收款单"),
    PAYMENT(8, "付款单");

    private final Integer type;
    private final String name;

    public static ErpExtInvoiceLinkTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtInvoiceLinkTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
