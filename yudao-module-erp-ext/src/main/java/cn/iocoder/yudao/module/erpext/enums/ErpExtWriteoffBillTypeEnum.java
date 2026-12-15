package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 核销对应的应收/应付单类型
 */
@Getter
@AllArgsConstructor
public enum ErpExtWriteoffBillTypeEnum {

    AR(1, "应收单"),
    AP(2, "应付单");

    private final Integer type;
    private final String name;

    public static ErpExtWriteoffBillTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtWriteoffBillTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
