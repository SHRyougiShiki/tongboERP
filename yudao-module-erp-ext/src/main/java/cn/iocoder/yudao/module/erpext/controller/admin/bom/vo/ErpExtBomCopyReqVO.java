package cn.iocoder.yudao.module.erpext.controller.admin.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "管理后台 - 复制 BOM 为新版本草稿 Request VO")
@Data
public class ErpExtBomCopyReqVO {

    @Schema(description = "源 BOM 编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "源 BOM 编号不能为空")
    private Long sourceId;

    @Schema(description = "新版本号（同一产品内唯一）", requiredMode = Schema.RequiredMode.REQUIRED, example = "V2.0")
    @NotBlank(message = "新版本号不能为空")
    @Size(max = 32, message = "版本号长度不能超过 32")
    private String newVersion;

    @Schema(description = "生效日期（不传沿用源 BOM）", example = "2027-01-01")
    private LocalDate effectiveDate;

    @Schema(description = "失效日期（不传沿用源 BOM）", example = "2027-12-31")
    private LocalDate expireDate;

    @Schema(description = "备注（不传沿用源 BOM）")
    @Size(max = 500, message = "备注长度不能超过 500")
    private String remark;

}
