package cn.iocoder.yudao.module.erpext.controller.admin.param.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 业务参数 Response VO")
@Data
public class ErpExtBizParamRespVO {

    @Schema(description = "覆盖记录编号（仅数据库覆盖时有值）", example = "1")
    private Long id;

    @Schema(description = "参数键", example = "sd.order.amount.threshold")
    private String paramKey;

    @Schema(description = "参数名称", example = "销售订单金额审批阈值")
    private String paramName;

    @Schema(description = "分组：SD / MM / MFG / INV / FI / MDM", example = "SD")
    private String paramGroup;

    @Schema(description = "值类型：1 字符串 2 整数 3 小数 4 布尔", example = "3")
    private Integer valueType;

    @Schema(description = "当前生效值（数据库覆盖值优先，否则注册表默认值）", example = "100000.00")
    private String paramValue;

    @Schema(description = "默认值（注册表）", example = "100000.00")
    private String defaultValue;

    @Schema(description = "是否已被数据库覆盖", example = "false")
    private Boolean overridden;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "覆盖记录创建时间")
    private LocalDateTime createTime;

    @Schema(description = "覆盖记录更新时间")
    private LocalDateTime updateTime;

}
