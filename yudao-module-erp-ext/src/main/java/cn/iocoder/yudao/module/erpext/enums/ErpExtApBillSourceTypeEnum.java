package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 应付单来源类型（FR-FI-02）
 */
@Getter
@AllArgsConstructor
public enum ErpExtApBillSourceTypeEnum {

    PURCHASE_IN(1, "采购入库"),
    PURCHASE_RETURN(2, "采购退货"),
    MANUAL(3, "手工调整"),
    PURCHASE_INVOICE_ADJ(4, "采购发票差异调整");

    private final Integer type;
    private final String name;

    public static ErpExtApBillSourceTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtApBillSourceTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
