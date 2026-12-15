package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务参数值类型（erp_ext_biz_param.value_type）
 */
@Getter
@AllArgsConstructor
public enum ErpExtBizParamValueTypeEnum {

    STRING(1, "字符串"),
    INTEGER(2, "整数"),
    DECIMAL(3, "小数"),
    BOOLEAN(4, "布尔");

    private final Integer type;
    private final String name;

    public static ErpExtBizParamValueTypeEnum valueOf(Integer type) {
        if (type == null) {
            return null;
        }
        for (ErpExtBizParamValueTypeEnum e : values()) {
            if (e.type.equals(type)) {
                return e;
            }
        }
        return null;
    }

}
