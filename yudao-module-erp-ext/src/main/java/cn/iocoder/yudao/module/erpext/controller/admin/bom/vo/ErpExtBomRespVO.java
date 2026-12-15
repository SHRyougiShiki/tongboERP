package cn.iocoder.yudao.module.erpext.controller.admin.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - BOM Response VO")
@Data
public class ErpExtBomRespVO {

    @Schema(description = "BOM 编号", example = "1")
    private Long id;

    @Schema(description = "父件产品编号", example = "1001")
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

    @Schema(description = "明细行")
    private List<Line> lines;

    @Data
    public static class Line {

        @Schema(description = "明细行编号", example = "1")
        private Long id;

        @Schema(description = "行号", example = "1")
        private Integer lineNo;

        @Schema(description = "子件产品编号", example = "2001")
        private Long componentProductId;

        @Schema(description = "单位用量", example = "2.0000")
        private BigDecimal quantity;

        @Schema(description = "损耗率（%）", example = "5.0000")
        private BigDecimal lossRate;

        @Schema(description = "供应类型：1 自制、2 采购、3 委外", example = "2")
        private Integer supplyType;

        @Schema(description = "可选工序号", example = "10")
        private Integer processNo;

        @Schema(description = "备注")
        private String remark;

    }

}
