package cn.iocoder.yudao.module.erpext.controller.admin.stock.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 创建/累加库存占用 Request VO")
@Data
public class ErpExtStockReserveSaveReqVO {

    @Schema(description = "物料编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    @NotNull(message = "物料编号不能为空")
    private Long productId;

    @Schema(description = "仓库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "仓库编号不能为空")
    private Long warehouseId;

    @Schema(description = "业务类型：1 销售占用 2 生产预留 3 其他", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    @Schema(description = "来源单据编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "来源单据编号不能为空")
    private Long bizId;

    @Schema(description = "来源单据行编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "200")
    @NotNull(message = "来源单据行编号不能为空")
    private Long bizItemId;

    @Schema(description = "来源单号", example = "SO202612150001")
    @Size(max = 64, message = "单据编号长度不能超过 64")
    private String bizNo;

    @Schema(description = "请求占用数量（实际占用不超过当前可用量）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
    @NotNull(message = "占用数量不能为空")
    private BigDecimal count;

}
