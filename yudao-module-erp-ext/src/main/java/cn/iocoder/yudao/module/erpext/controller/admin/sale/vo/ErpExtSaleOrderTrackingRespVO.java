package cn.iocoder.yudao.module.erpext.controller.admin.sale.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "管理后台 - ERP 扩展 - 销售订单执行跟踪 Response VO")
@Data
public class ErpExtSaleOrderTrackingRespVO {

    @Schema(description = "销售订单编号", example = "100")
    private Long orderId;

    @Schema(description = "销售订单号", example = "XSDD20261215000001")
    private String orderNo;

    @Schema(description = "客户编号", example = "1")
    private Long customerId;

    @Schema(description = "上游审核状态：10 未审核 20 已审核", example = "20")
    private Integer orderStatus;

    @Schema(description = "扩展业务状态：0 正常 1 已关闭 2 已取消", example = "0")
    private Integer bizStatus;

    @Schema(description = "订单要求交期")
    private LocalDate requiredDate;

    @Schema(description = "项目号")
    private String projectNo;

    @Schema(description = "是否 ETO")
    private Boolean isEto;

    @Schema(description = "关联 BOM 版本编号")
    private Long bomId;

    @Schema(description = "关闭/取消时间")
    private LocalDateTime statusChangeTime;

    @Schema(description = "关闭/取消原因")
    private String statusChangeReason;

    @Schema(description = "订单合计数量")
    private java.math.BigDecimal totalCount;

    @Schema(description = "订单合计金额")
    private java.math.BigDecimal totalPrice;

    @Schema(description = "订单累计出库数量")
    private java.math.BigDecimal outCount;

    @Schema(description = "订单累计退货数量")
    private java.math.BigDecimal returnCount;

    @Schema(description = "订单项跟踪列表")
    private List<Item> items = new ArrayList<>();

    @Data
    public static class Item {

        @Schema(description = "销售订单项编号", example = "200")
        private Long orderItemId;

        @Schema(description = "产品编号", example = "1001")
        private Long productId;

        @Schema(description = "订单数量")
        private java.math.BigDecimal count;

        @Schema(description = "累计出库数量")
        private java.math.BigDecimal outCount;

        @Schema(description = "累计退货数量")
        private java.math.BigDecimal returnCount;

        @Schema(description = "未发数量 = 订单数量 − 出库数量 + 退货数量（不小于 0）")
        private java.math.BigDecimal unshippedCount;

        @Schema(description = "当前有效占用数量")
        private java.math.BigDecimal reservedCount;

        @Schema(description = "承诺交期（未设置时为订单要求交期）")
        private LocalDate promisedDate;

        @Schema(description = "发货仓库编号（未设置时为物料默认仓库）")
        private Long warehouseId;

        @Schema(description = "逾期天数（仅正常状态且未发完且交期已过时 > 0）", example = "0")
        private Long overdueDays;

        @Schema(description = "是否 ETO 行")
        private Boolean isEto;

        @Schema(description = "关联 BOM 版本编号")
        private Long bomId;

    }

}
