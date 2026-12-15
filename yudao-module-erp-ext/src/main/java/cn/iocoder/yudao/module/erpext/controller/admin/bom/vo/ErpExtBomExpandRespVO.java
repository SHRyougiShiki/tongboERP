package cn.iocoder.yudao.module.erpext.controller.admin.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - BOM 多级展开树节点 Response VO")
@Data
public class ErpExtBomExpandRespVO {

    @Schema(description = "产品编号", example = "1001")
    private Long productId;

    @Schema(description = "层级（根节点 0）", example = "0")
    private Integer level;

    @Schema(description = "明细行号（根节点为空）", example = "1")
    private Integer lineNo;

    @Schema(description = "本节点使用的 BOM 编号（叶子节点为空）", example = "1")
    private Long bomId;

    @Schema(description = "本节点使用的 BOM 版本号", example = "V1.0")
    private String bomVersion;

    @Schema(description = "本行单位用量（每 1 父件；根节点为展开数量）", example = "2.0000")
    private BigDecimal quantity;

    @Schema(description = "损耗率（%）", example = "5.0000")
    private BigDecimal lossRate;

    @Schema(description = "供应类型：1 自制、2 采购、3 委外（根节点为空）", example = "2")
    private Integer supplyType;

    @Schema(description = "可选工序号", example = "10")
    private Integer processNo;

    @Schema(description = "净累计用量（不含损耗）= 父净累计 × 单位用量", example = "20.000000")
    private BigDecimal netCumulativeQty;

    @Schema(description = "含损耗累计用量 = 父含损耗累计 × 单位用量 × (1 + 损耗率/100)", example = "21.000000")
    private BigDecimal cumulativeQty;

    @Schema(description = "下级子件节点")
    private List<ErpExtBomExpandRespVO> children;

    @Schema(description = "本节点是否已继续展开（true=children 来自有效 BOM；false=叶子）", example = "true")
    private Boolean expanded;

}
