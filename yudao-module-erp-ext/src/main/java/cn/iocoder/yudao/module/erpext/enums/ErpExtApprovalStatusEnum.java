package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 单据审批记录状态
 */
@Getter
@AllArgsConstructor
public enum ErpExtApprovalStatusEnum {

    /** 审批中（等待人工审批） */
    PENDING(10, "审批中"),
    /** 已通过（人工通过或阈值内自动通过） */
    APPROVED(20, "已通过"),
    /** 已驳回（单据保持未审核，可修改后重提） */
    REJECTED(30, "已驳回"),
    /** 已撤回（提交人撤回，单据保持未审核） */
    WITHDRAWN(40, "已撤回");

    private final Integer status;
    private final String name;

    public static ErpExtApprovalStatusEnum valueOf(Integer status) {
        if (status == null) {
            return null;
        }
        for (ErpExtApprovalStatusEnum e : values()) {
            if (e.status.equals(status)) {
                return e;
            }
        }
        return null;
    }

}
