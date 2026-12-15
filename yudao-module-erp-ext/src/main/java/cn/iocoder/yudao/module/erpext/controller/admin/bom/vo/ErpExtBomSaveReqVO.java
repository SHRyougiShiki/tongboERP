package cn.iocoder.yudao.module.erpext.controller.admin.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - BOM 新增/修改草稿 Request VO")
@Data
public class ErpExtBomSaveReqVO {

    @Schema(description = "BOM 编号（新增不传，修改草稿必传）", example = "1")
    private Long id;

    @Schema(description = "父件产品编号（erp_product.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    @NotNull(message = "父件产品不能为空")
    private Long productId;

    @Schema(description = "版本号", requiredMode = Schema.RequiredMode.REQUIRED, example = "V1.0")
    @NotBlank(message = "版本号不能为空")
    @Size(max = 32, message = "版本号长度不能超过 32")
    private String version;

    @Schema(description = "生效日期（含当天）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-12-01")
    @NotNull(message = "生效日期不能为空")
    private LocalDate effectiveDate;

    @Schema(description = "失效日期（含当天，空=长期有效）", example = "2027-12-31")
    private LocalDate expireDate;

    @Schema(description = "是否默认版本（仅已生效版本可设默认，草稿状态忽略）", example = "false")
    private Boolean defaultFlag;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过 500")
    private String remark;

    @Schema(description = "明细行（保存时按提交顺序重排行号 1..n）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "BOM 明细不能为空")
    @Valid
    private List<Line> lines;

    @Data
    public static class Line {

        @Schema(description = "子件产品编号（erp_product.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2001")
        @NotNull(message = "子件物料不能为空")
        private Long componentProductId;

        @Schema(description = "单位用量（每 1 父件所需数量，>0）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2.0000")
        @NotNull(message = "单位用量不能为空")
        @Positive(message = "单位用量必须大于 0")
        private BigDecimal quantity;

        @Schema(description = "损耗率（%，0-100）；不传默认 0", example = "5.0000")
        @DecimalMin(value = "0", message = "损耗率不能为负数")
        private BigDecimal lossRate;

        @Schema(description = "供应类型：1 自制、2 采购、3 委外", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
        @NotNull(message = "供应类型不能为空")
        private Integer supplyType;

        @Schema(description = "可选工序号（对应工艺路线 step_no）", example = "10")
        private Integer processNo;

        @Schema(description = "备注")
        @Size(max = 500, message = "备注长度不能超过 500")
        private String remark;

    }

}
