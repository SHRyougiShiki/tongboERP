package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * BOM 明细供应类型（PRD FR-MDM-07）
 */
@Getter
@AllArgsConstructor
public enum ErpExtBomSupplyTypeEnum {

    SELF_MAKE(1, "自制"),
    PURCHASE(2, "采购"),
    OUTSOURCE(3, "委外");

    private final Integer type;
    private final String name;

    public static ErpExtBomSupplyTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtBomSupplyTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
