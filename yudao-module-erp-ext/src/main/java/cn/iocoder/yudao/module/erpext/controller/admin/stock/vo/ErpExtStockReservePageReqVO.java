package cn.iocoder.yudao.module.erpext.controller.admin.stock.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 库存占用/预留 分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ErpExtStockReservePageReqVO extends PageParam {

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

    @Schema(description = "状态：1 有效 2 已释放 3 已核销", example = "1")
    private Integer status;

    @Schema(description = "来源单号（模糊）", example = "SO20261215")
    private String bizNo;

}
