package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 扩展 - 预付款单创建 Request VO（无关联采购入库/退货，作为预付款）")
@Data
public class ErpExtAdvancePaymentSaveReqVO {

    @Schema(description = "付款时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "付款时间不能为空")
    private LocalDateTime paymentTime;

    @Schema(description = "财务人员编号", example = "1")
    private Long financeUserId;

    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "供应商编号不能为空")
    private Long supplierId;

    @Schema(description = "付款账户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "付款账户编号不能为空")
    private Long accountId;

    @Schema(description = "预付金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00")
    @NotNull(message = "预付金额不能为空")
    private BigDecimal amount;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;

}
