package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 物料属性枚举（PRD FR-MDM-01）
 */
@Getter
@AllArgsConstructor
public enum ErpExtMaterialTypeEnum {

    SELF_MAKE(1, "自制"),
    PURCHASE(2, "采购"),
    OUTSOURCE(3, "委外"),
    VIRTUAL(4, "虚拟件");

    private final Integer type;
    private final String name;

    public static ErpExtMaterialTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtMaterialTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
