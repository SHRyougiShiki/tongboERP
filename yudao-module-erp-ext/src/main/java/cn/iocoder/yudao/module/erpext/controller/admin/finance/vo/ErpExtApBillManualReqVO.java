package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 扩展 - 手工应付单 Request VO")
@Data
public class ErpExtApBillManualReqVO {

    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "供应商编号不能为空")
    private Long supplierId;

    @Schema(description = "业务日期（账龄起算日）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-12-15")
    @NotNull(message = "业务日期不能为空")
    private LocalDate bizDate;

    @Schema(description = "应付金额（正为调增，负为调减）", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00")
    @NotNull(message = "应付金额不能为空")
    private BigDecimal totalAmount;

    @Schema(description = "备注", example = "手工调整")
    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;

}
