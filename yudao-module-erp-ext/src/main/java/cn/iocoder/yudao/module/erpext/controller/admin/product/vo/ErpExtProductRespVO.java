package cn.iocoder.yudao.module.erpext.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 物料扩展 Response VO")
@Data
public class ErpExtProductRespVO {

    @Schema(description = "扩展记录编号", example = "1")
    private Long id;

    @Schema(description = "物料编号（erp_product.id）", example = "1001")
    private Long productId;

    @Schema(description = "物料属性：1 自制 2 采购 3 委外 4 虚拟件", example = "2")
    private Integer materialType;

    @Schema(description = "默认仓库编号", example = "1")
    private Long defaultWarehouseId;

    @Schema(description = "默认税率（%）", example = "13.00")
    private BigDecimal taxRate;

    @Schema(description = "安全库存下限", example = "10")
    private BigDecimal safetyStock;

    @Schema(description = "库存上限", example = "1000")
    private BigDecimal maxStock;

    @Schema(description = "最低采购量", example = "5")
    private BigDecimal minPurchaseQty;

    @Schema(description = "采购提前期（天）", example = "7")
    private Integer leadTimeDays;

    @Schema(description = "是否启用批次管理", example = "false")
    private Boolean batchFlag;

    @Schema(description = "效期天数", example = "365")
    private Integer shelfLifeDays;

    @Schema(description = "来料是否必检", example = "false")
    private Boolean inspectionRequired;

    @Schema(description = "备注", example = "重点物料")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
