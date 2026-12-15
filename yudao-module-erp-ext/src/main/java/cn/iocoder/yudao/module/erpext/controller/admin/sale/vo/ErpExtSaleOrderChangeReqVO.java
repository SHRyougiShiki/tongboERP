package cn.iocoder.yudao.module.erpext.controller.admin.sale.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 扩展 - 销售订单变更 Request VO")
@Data
public class ErpExtSaleOrderChangeReqVO {

    @Schema(description = "销售订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "销售订单编号不能为空")
    private Long id;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "客户编号不能为空")
    private Long customerId;

    @Schema(description = "下单时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "下单时间不能为空")
    private LocalDateTime orderTime;

    @Schema(description = "销售员编号", example = "2")
    private Long saleUserId;

    @Schema(description = "结算账户编号", example = "1")
    private Long accountId;

    @Schema(description = "优惠率，百分比", example = "0")
    private BigDecimal discountPercent;

    @Schema(description = "定金金额", example = "0")
    private BigDecimal depositPrice;

    @Schema(description = "附件地址")
    private String fileUrl;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "变更原因", requiredMode = Schema.RequiredMode.REQUIRED, example = "客户追加数量")
    @NotBlank(message = "变更原因不能为空")
    @Size(max = 500, message = "变更原因长度不能超过 500 个字符")
    private String changeReason;

    @Schema(description = "订单清单列表（变更后全量）")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {

        @Schema(description = "订单项编号（已有行必填，新增行不填）", example = "200")
        private Long id;

        @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
        @NotNull(message = "产品编号不能为空")
        private Long productId;

        @Schema(description = "产品单位编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "产品单位编号不能为空")
        private Long productUnitId;

        @Schema(description = "产品单价", example = "10")
        private BigDecimal productPrice;

        @Schema(description = "产品数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "8")
        @NotNull(message = "产品数量不能为空")
        private BigDecimal count;

        @Schema(description = "税率，百分比", example = "13")
        private BigDecimal taxPercent;

        @Schema(description = "备注")
        private String remark;

    }

}
