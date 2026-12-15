package cn.iocoder.yudao.module.erpext.controller.admin.approval.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 扩展 - 单据审批记录 Response VO")
@Data
public class ErpExtApprovalRespVO {

    @Schema(description = "审批记录编号", example = "1")
    private Long id;

    @Schema(description = "业务类型：1 销售订单 2 采购订单", example = "1")
    private Integer bizType;

    @Schema(description = "业务单据编号", example = "100")
    private Long bizId;

    @Schema(description = "业务单号", example = "XSDD20261215000001")
    private String bizNo;

    @Schema(description = "审批状态：10 审批中 20 已通过 30 已驳回 40 已撤回", example = "20")
    private Integer status;

    @Schema(description = "提交人用户编号", example = "1")
    private Long submitterId;

    @Schema(description = "提交时间")
    private LocalDateTime submitTime;

    @Schema(description = "审批人用户编号（自动通过时为空）", example = "2")
    private Long approverId;

    @Schema(description = "审批/驳回/撤回时间")
    private LocalDateTime approveTime;

    @Schema(description = "是否阈值内自动通过", example = "false")
    private Boolean autoApproved;

    @Schema(description = "驳回/撤回原因", example = "价格有误")
    private String rejectReason;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
