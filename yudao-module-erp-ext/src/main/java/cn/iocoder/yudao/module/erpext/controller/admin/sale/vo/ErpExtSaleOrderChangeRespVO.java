package cn.iocoder.yudao.module.erpext.controller.admin.sale.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 扩展 - 销售订单变更记录 Response VO")
@Data
public class ErpExtSaleOrderChangeRespVO {

    @Schema(description = "变更记录编号", example = "1")
    private Long id;

    @Schema(description = "销售订单编号", example = "100")
    private Long orderId;

    @Schema(description = "变更版本号", example = "1")
    private Integer versionNo;

    @Schema(description = "变更原因", example = "客户追加数量")
    private String changeReason;

    @Schema(description = "变更前快照（JSON）")
    private String beforeSnapshot;

    @Schema(description = "变更后快照（JSON）")
    private String afterSnapshot;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "操作人（创建者）")
    private String creator;

}
