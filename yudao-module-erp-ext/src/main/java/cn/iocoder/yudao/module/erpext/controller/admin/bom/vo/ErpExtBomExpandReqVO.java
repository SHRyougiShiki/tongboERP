package cn.iocoder.yudao.module.erpext.controller.admin.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - BOM 多级展开 Request VO")
@Data
public class ErpExtBomExpandReqVO {

    @Schema(description = "根产品编号（erp_product.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "指定 BOM 版本编号（可选；不传按生效版本选择：默认优先）", example = "1")
    private Long bomId;

    @Schema(description = "参考日期（yyyy-MM-dd，不传默认今天）", example = "2026-12-15")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "根产品数量（默认 1，必须 > 0）", example = "10")
    private BigDecimal quantity;

}
