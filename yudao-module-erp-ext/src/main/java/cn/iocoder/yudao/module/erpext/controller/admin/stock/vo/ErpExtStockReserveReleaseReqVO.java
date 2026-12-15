package cn.iocoder.yudao.module.erpext.controller.admin.stock.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 按单据释放库存占用 Request VO")
@Data
public class ErpExtStockReserveReleaseReqVO {

    @Schema(description = "业务类型：1 销售占用 2 生产预留 3 其他", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    @Schema(description = "来源单据编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "来源单据编号不能为空")
    private Long bizId;

}
