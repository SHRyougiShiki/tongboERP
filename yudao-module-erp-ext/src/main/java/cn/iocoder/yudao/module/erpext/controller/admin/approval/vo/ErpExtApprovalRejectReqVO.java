package cn.iocoder.yudao.module.erpext.controller.admin.approval.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - ERP 扩展 - 审批驳回 Request VO")
@Data
public class ErpExtApprovalRejectReqVO {

    @Schema(description = "业务单据编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "单据编号不能为空")
    private Long id;

    @Schema(description = "驳回原因", example = "价格有误")
    @Size(max = 500, message = "审批意见长度不能超过 500 个字符")
    private String reason;

}
