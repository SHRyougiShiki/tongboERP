package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 收付款单类型（核销侧）
 */
@Getter
@AllArgsConstructor
public enum ErpExtWriteoffReceiptTypeEnum {

    RECEIPT(1, "收款单"),
    PAYMENT(2, "付款单");

    private final Integer type;
    private final String name;

    public static ErpExtWriteoffReceiptTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtWriteoffReceiptTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
