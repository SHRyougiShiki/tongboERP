package cn.iocoder.yudao.module.erpext.controller.admin.stock.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 库存占用/预留 Response VO")
@Data
public class ErpExtStockReserveRespVO {

    @Schema(description = "记录编号", example = "1")
    private Long id;

    @Schema(description = "物料编号", example = "1001")
    private Long productId;

    @Schema(description = "仓库编号", example = "1")
    private Long warehouseId;

    @Schema(description = "业务类型：1 销售占用 2 生产预留 3 其他", example = "1")
    private Integer bizType;

    @Schema(description = "来源单据编号", example = "100")
    private Long bizId;

    @Schema(description = "来源单据行编号", example = "200")
    private Long bizItemId;

    @Schema(description = "来源单号", example = "SO202612150001")
    private String bizNo;

    @Schema(description = "当前有效占用数量", example = "5")
    private BigDecimal count;

    @Schema(description = "状态：1 有效 2 已释放 3 已核销", example = "1")
    private Integer status;

    @Schema(description = "释放/核销完成时间")
    private LocalDateTime releaseTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
