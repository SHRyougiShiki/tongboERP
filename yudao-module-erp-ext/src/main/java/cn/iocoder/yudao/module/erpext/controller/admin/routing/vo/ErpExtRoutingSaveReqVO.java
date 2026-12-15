package cn.iocoder.yudao.module.erpext.controller.admin.routing.vo;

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

@Schema(description = "管理后台 - 工艺路线 新增/修改草稿 Request VO")
@Data
public class ErpExtRoutingSaveReqVO {

    @Schema(description = "工艺路线编号（新增不传，修改草稿必传）", example = "1")
    private Long id;

    @Schema(description = "产品编号（erp_product.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    @NotNull(message = "产品编号不能为空")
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

    @Schema(description = "工序序列", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "工艺路线工序不能为空")
    @Valid
    private List<Step> steps;

    @Data
    public static class Step {

        @Schema(description = "工序号（>0，同一路线内唯一）", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
        @NotNull(message = "工序号不能为空")
        @Positive(message = "工序号必须大于 0")
        private Integer stepNo;

        @Schema(description = "工序名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "粗加工")
        @NotBlank(message = "工序名称不能为空")
        @Size(max = 100, message = "工序名称长度不能超过 100")
        private String stepName;

        @Schema(description = "工作中心编号（erp_ext_work_center.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "工作中心不能为空")
        private Long workCenterId;

        @Schema(description = "标准工时（小时，>=0）；不传默认 0", example = "0.5000")
        @DecimalMin(value = "0", message = "标准工时不能为负数")
        private BigDecimal standardHours;

        @Schema(description = "是否委外工序（委外工序不报工，走委外发料/回货）", example = "false")
        private Boolean subcontractFlag;

        @Schema(description = "是否检验点", example = "false")
        private Boolean inspectionFlag;

        @Schema(description = "备注")
        @Size(max = 500, message = "备注长度不能超过 500")
        private String remark;

    }

}
