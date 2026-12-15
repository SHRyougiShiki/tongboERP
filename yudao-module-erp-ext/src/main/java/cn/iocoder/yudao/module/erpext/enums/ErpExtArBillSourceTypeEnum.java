package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 应收单来源类型（FR-FI-01）
 */
@Getter
@AllArgsConstructor
public enum ErpExtArBillSourceTypeEnum {

    SALE_OUT(1, "销售出库"),
    SALE_RETURN(2, "销售退货"),
    MANUAL(3, "手工调整"),
    SALE_INVOICE(4, "销项发票");

    private final Integer type;
    private final String name;

    public static ErpExtArBillSourceTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtArBillSourceTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
