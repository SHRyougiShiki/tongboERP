package cn.iocoder.yudao.module.erpext.controller.admin.param.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - 业务参数保存 Request VO")
@Data
public class ErpExtBizParamSaveReqVO {

    @Schema(description = "参数键（必须在参数注册表中）", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "sd.order.amount.threshold")
    @NotBlank(message = "参数键不能为空")
    @Size(max = 100, message = "参数键长度不能超过 100")
    private String paramKey;

    @Schema(description = "参数值（统一字符串，按参数类型解析并校验）", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "100000.00")
    @NotBlank(message = "参数值不能为空")
    @Size(max = 500, message = "参数值长度不能超过 500")
    private String paramValue;

}
