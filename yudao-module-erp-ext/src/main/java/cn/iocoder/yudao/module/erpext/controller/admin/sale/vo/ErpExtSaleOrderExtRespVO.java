package cn.iocoder.yudao.module.erpext.controller.admin.sale.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "管理后台 - ERP 扩展 - 销售订单扩展 Response VO")
@Data
public class ErpExtSaleOrderExtRespVO {

    @Schema(description = "销售订单编号", example = "100")
    private Long orderId;

    @Schema(description = "订单要求交期", example = "2026-12-31")
    private LocalDate requiredDate;

    @Schema(description = "项目号（ETO）", example = "PRJ-2026-001")
    private String projectNo;

    @Schema(description = "是否 ETO 按订单设计", example = "false")
    private Boolean isEto;

    @Schema(description = "关联 BOM 版本编号", example = "1")
    private Long bomId;

    @Schema(description = "业务状态：0 正常 1 已关闭 2 已取消", example = "0")
    private Integer bizStatus;

    @Schema(description = "关闭/取消时间")
    private LocalDateTime statusChangeTime;

    @Schema(description = "关闭/取消原因")
    private String statusChangeReason;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "订单项扩展列表")
    private List<Item> items = new ArrayList<>();

    @Data
    public static class Item {

        @Schema(description = "销售订单项编号", example = "200")
        private Long orderItemId;

        @Schema(description = "承诺交期", example = "2026-12-20")
        private LocalDate promisedDate;

        @Schema(description = "发货仓库编号", example = "1")
        private Long warehouseId;

        @Schema(description = "是否 ETO 行", example = "false")
        private Boolean isEto;

        @Schema(description = "关联 BOM 版本编号", example = "1")
        private Long bomId;

    }

}
