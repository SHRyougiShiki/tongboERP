package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - ERP 扩展 - 手工核销 Request VO")
@Data
public class ErpExtWriteoffApplyReqVO {

    @Schema(description = "收付款单类型：1 收款单 2 付款单", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "收付款单类型不能为空")
    private Integer receiptType;

    @Schema(description = "收付款单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "收付款单编号不能为空")
    private Long receiptId;

    @Schema(description = "应收/应付单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20")
    @NotNull(message = "应收/应付单编号不能为空")
    private Long billId;

    @Schema(description = "核销金额（带符号，需与单据余额同向）", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00")
    @NotNull(message = "核销金额不能为空")
    private BigDecimal amount;

    @Schema(description = "备注", example = "预收款核销")
    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;

}
