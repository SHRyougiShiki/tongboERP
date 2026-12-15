package cn.iocoder.yudao.module.erpext.controller.admin.approval.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - ERP 扩展 - 订单提交审批 Response VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtApprovalSubmitRespVO {

    @Schema(description = "审批记录编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long approvalId;

    @Schema(description = "审批状态：10 审批中 20 已通过", requiredMode = Schema.RequiredMode.REQUIRED, example = "20")
    private Integer status;

    @Schema(description = "是否需要人工审批（false 表示阈值内已自动通过）", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean needApproval;

}
