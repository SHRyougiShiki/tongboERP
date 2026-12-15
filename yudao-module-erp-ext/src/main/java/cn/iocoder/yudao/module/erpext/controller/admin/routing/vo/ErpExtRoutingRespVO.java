package cn.iocoder.yudao.module.erpext.controller.admin.routing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 工艺路线 Response VO")
@Data
public class ErpExtRoutingRespVO {

    @Schema(description = "工艺路线编号", example = "1")
    private Long id;

    @Schema(description = "产品编号（erp_product.id）", example = "1001")
    private Long productId;

    @Schema(description = "版本号", example = "V1.0")
    private String version;

    @Schema(description = "状态：1 草稿、2 已生效、3 已停用", example = "2")
    private Integer status;

    @Schema(description = "是否默认版本", example = "true")
    private Boolean defaultFlag;

    @Schema(description = "生效日期（含当天）")
    private LocalDate effectiveDate;

    @Schema(description = "失效日期（含当天，空=长期有效）")
    private LocalDate expireDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "工序序列")
    private List<Step> steps;

    @Data
    public static class Step {

        @Schema(description = "工序行编号", example = "1")
        private Long id;

        @Schema(description = "工序号", example = "10")
        private Integer stepNo;

        @Schema(description = "工序名称", example = "粗加工")
        private String stepName;

        @Schema(description = "工作中心编号", example = "1")
        private Long workCenterId;

        @Schema(description = "标准工时（小时）", example = "0.5000")
        private BigDecimal standardHours;

        @Schema(description = "是否委外工序", example = "false")
        private Boolean subcontractFlag;

        @Schema(description = "是否检验点", example = "false")
        private Boolean inspectionFlag;

        @Schema(description = "备注")
        private String remark;

    }

}
