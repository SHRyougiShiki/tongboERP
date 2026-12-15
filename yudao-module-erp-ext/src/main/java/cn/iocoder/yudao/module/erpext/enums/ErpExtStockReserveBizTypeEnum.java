package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 库存占用/预留的业务类型（PRD BR-06 / FR-INV-10）
 */
@Getter
@AllArgsConstructor
public enum ErpExtStockReserveBizTypeEnum {

    /** 销售占用：销售订单审核后占用，销售出库过账时核销 */
    SALE_ORDER(1, "销售占用"),
    /** 生产预留：生产工单下达后预留（可配置开关），生产领料过账时核销 */
    PROD_ORDER(2, "生产预留"),
    /** 其他手工占用 */
    OTHER(3, "其他占用");

    private final Integer type;
    private final String name;

    public static ErpExtStockReserveBizTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtStockReserveBizTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
