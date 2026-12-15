package cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 工作中心 Response VO")
@Data
public class ErpExtWorkCenterRespVO {

    @Schema(description = "工作中心编号", example = "1")
    private Long id;

    @Schema(description = "工作中心编码", example = "WC01")
    private String code;

    @Schema(description = "工作中心名称", example = "机加工中心")
    private String name;

    @Schema(description = "状态：0 启用、1 停用", example = "0")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
