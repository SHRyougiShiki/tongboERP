package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 主数据版本生命周期状态（BOM / 工艺路线共用）
 *
 * <p>草稿可改可删；已生效只读（需建新版本）；已生效可停用。
 */
@Getter
@AllArgsConstructor
public enum ErpExtLifecycleStatusEnum {

    DRAFT(1, "草稿"),
    ACTIVE(2, "已生效"),
    DISABLED(3, "已停用");

    private final Integer status;
    private final String name;

    public static ErpExtLifecycleStatusEnum valueOf(Integer status) {
        if (status == null) {
            return null;
        }
        for (ErpExtLifecycleStatusEnum e : values()) {
            if (e.status.equals(status)) {
                return e;
            }
        }
        return null;
    }

}
