package cn.iocoder.yudao.module.erpext.controller.admin.bom.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - BOM 分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ErpExtBomPageReqVO extends PageParam {

    @Schema(description = "父件产品编号", example = "1001")
    private Long productId;

    @Schema(description = "版本号（模糊）", example = "V1")
    private String version;

    @Schema(description = "状态：1 草稿、2 已生效、3 已停用", example = "2")
    private Integer status;

    @Schema(description = "是否默认版本", example = "true")
    private Boolean defaultFlag;

}
