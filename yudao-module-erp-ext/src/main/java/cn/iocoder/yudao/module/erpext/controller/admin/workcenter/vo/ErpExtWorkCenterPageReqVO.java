package cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 工作中心分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ErpExtWorkCenterPageReqVO extends PageParam {

    @Schema(description = "工作中心编码（模糊）", example = "WC")
    private String code;

    @Schema(description = "工作中心名称（模糊）", example = "机加工")
    private String name;

    @Schema(description = "状态：0 启用、1 停用", example = "0")
    private Integer status;

}
