package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 应收/应付单状态
 */
@Getter
@AllArgsConstructor
public enum ErpExtBillStatusEnum {

    OPEN(1, "未核销"),
    PARTIAL(2, "部分核销"),
    SETTLED(3, "已结清"),
    VOID(4, "已作废");

    private final Integer status;
    private final String name;

    public static ErpExtBillStatusEnum valueOf(Integer status) {
        if (status == null) {
            return null;
        }
        for (ErpExtBillStatusEnum e : values()) {
            if (e.status.equals(status)) {
                return e;
            }
        }
        return null;
    }

}
