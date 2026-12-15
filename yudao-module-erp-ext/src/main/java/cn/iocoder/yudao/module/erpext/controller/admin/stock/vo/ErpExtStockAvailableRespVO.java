package cn.iocoder.yudao.module.erpext.controller.admin.stock.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 库存可用量（PRD FR-INV-01 / BR-06）
 *
 * availableCount = max(0, stockCount - saleOccupiedCount - prodReservedCount - otherReservedCount)
 * shortageCount  = max(0, saleOccupiedCount + prodReservedCount + otherReservedCount - stockCount)
 */
@Schema(description = "管理后台 - 库存可用量 Response VO")
@Data
public class ErpExtStockAvailableRespVO {

    @Schema(description = "物料编号", example = "1001")
    private Long productId;

    @Schema(description = "仓库编号", example = "1")
    private Long warehouseId;

    @Schema(description = "现存量（erp_stock）", example = "100")
    private BigDecimal stockCount;

    @Schema(description = "销售占用（有效）", example = "10")
    private BigDecimal saleOccupiedCount;

    @Schema(description = "生产预留（有效）", example = "5")
    private BigDecimal prodReservedCount;

    @Schema(description = "其他占用（有效）", example = "0")
    private BigDecimal otherReservedCount;

    @Schema(description = "可用量 = max(0, 现存量 - 销售占用 - 生产预留 - 其他占用)，永不为负", example = "85")
    private BigDecimal availableCount;

    @Schema(description = "超占量 = max(0, 有效占用合计 - 现存量)；现存量不足以覆盖已占用时大于 0", example = "0")
    private BigDecimal shortageCount;

}
