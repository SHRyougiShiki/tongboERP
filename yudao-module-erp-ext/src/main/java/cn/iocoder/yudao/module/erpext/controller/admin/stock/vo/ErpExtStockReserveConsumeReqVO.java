package cn.iocoder.yudao.module.erpext.controller.admin.stock.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 核销库存占用（出库/领料过账时调用） Request VO")
@Data
public class ErpExtStockReserveConsumeReqVO {

    @Schema(description = "业务类型：1 销售占用 2 生产预留 3 其他", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    @Schema(description = "来源单据行编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "200")
    @NotNull(message = "来源单据行编号不能为空")
    private Long bizItemId;

    @Schema(description = "仓库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "仓库编号不能为空")
    private Long warehouseId;

    @Schema(description = "核销数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
    @NotNull(message = "核销数量不能为空")
    private BigDecimal count;

}
