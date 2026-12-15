package cn.iocoder.yudao.module.erpext.controller.admin.sale.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - ERP 扩展 - 销售订单关闭/取消 Request VO")
@Data
public class ErpExtSaleOrderCloseReqVO {

    @Schema(description = "销售订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "销售订单编号不能为空")
    private Long id;

    @Schema(description = "关闭/取消原因", example = "客户取消剩余部分")
    @Size(max = 500, message = "关闭/取消原因长度不能超过 500 个字符")
    private String reason;

}
