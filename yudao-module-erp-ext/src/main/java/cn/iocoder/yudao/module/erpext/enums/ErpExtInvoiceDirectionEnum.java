package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 发票方向（FR-FI-03）
 */
@Getter
@AllArgsConstructor
public enum ErpExtInvoiceDirectionEnum {

    SALES(1, "销项"),
    PURCHASE(2, "进项");

    private final Integer type;
    private final String name;

    public static ErpExtInvoiceDirectionEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtInvoiceDirectionEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
