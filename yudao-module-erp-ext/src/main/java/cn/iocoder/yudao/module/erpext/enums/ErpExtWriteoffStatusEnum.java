package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 核销记录状态
 */
@Getter
@AllArgsConstructor
public enum ErpExtWriteoffStatusEnum {

    ACTIVE(1, "有效"),
    REVERSED(2, "已冲销");

    private final Integer status;
    private final String name;

    public static ErpExtWriteoffStatusEnum valueOf(Integer status) {
        if (status == null) {
            return null;
        }
        for (ErpExtWriteoffStatusEnum e : values()) {
            if (e.status.equals(status)) {
                return e;
            }
        }
        return null;
    }

}
