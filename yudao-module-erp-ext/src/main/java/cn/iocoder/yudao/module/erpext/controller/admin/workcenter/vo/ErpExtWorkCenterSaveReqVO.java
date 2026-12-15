package cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - 工作中心 新增/修改 Request VO")
@Data
public class ErpExtWorkCenterSaveReqVO {

    @Schema(description = "工作中心编号（新增不传，修改必传）", example = "1")
    private Long id;

    @Schema(description = "工作中心编码（未删除记录唯一）", requiredMode = Schema.RequiredMode.REQUIRED, example = "WC01")
    @NotBlank(message = "工作中心编码不能为空")
    @Size(max = 64, message = "工作中心编码长度不能超过 64")
    private String code;

    @Schema(description = "工作中心名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "机加工中心")
    @NotBlank(message = "工作中心名称不能为空")
    @Size(max = 100, message = "工作中心名称长度不能超过 100")
    private String name;

    @Schema(description = "状态：0 启用、1 停用；不传默认 0", example = "0")
    private Integer status;

    @Schema(description = "备注", example = "3 台数控车床")
    @Size(max = 500, message = "备注长度不能超过 500")
    private String remark;

}
