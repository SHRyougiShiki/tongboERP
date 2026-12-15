package cn.iocoder.yudao.module.erpext.controller.admin.sale.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - ERP 扩展 - 销售订单扩展保存 Request VO（整单覆盖）")
@Data
public class ErpExtSaleOrderExtSaveReqVO {

    @Schema(description = "销售订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "销售订单编号不能为空")
    private Long orderId;

    @Schema(description = "订单要求交期", example = "2026-12-31")
    private LocalDate requiredDate;

    @Schema(description = "项目号（ETO）", example = "PRJ-2026-001")
    @Size(max = 64, message = "项目号长度不能超过 64 个字符")
    private String projectNo;

    @Schema(description = "是否 ETO 按订单设计", example = "false")
    private Boolean isEto;

    @Schema(description = "关联 BOM 版本编号", example = "1")
    private Long bomId;

    @Schema(description = "备注", example = "客户要求分批交货")
    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;

    @Schema(description = "订单项扩展列表（整单覆盖：未传的订单项扩展将被清除）")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {

        @Schema(description = "销售订单项编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "200")
        @NotNull(message = "销售订单项编号不能为空")
        private Long orderItemId;

        @Schema(description = "承诺交期", example = "2026-12-20")
        private LocalDate promisedDate;

        @Schema(description = "发货仓库编号（优先于物料默认仓库）", example = "1")
        private Long warehouseId;

        @Schema(description = "是否 ETO 行", example = "false")
        private Boolean isEto;

        @Schema(description = "关联 BOM 版本编号", example = "1")
        private Long bomId;

    }

}
