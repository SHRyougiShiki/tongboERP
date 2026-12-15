package cn.iocoder.yudao.module.erpext.dal.dataobject.bom;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * BOM 明细行 DO（PRD FR-MDM-07）
 */
@TableName("erp_ext_bom_line")
@KeySequence("erp_ext_bom_line_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtBomLineDO extends BaseDO {

    @TableId
    private Long id;

    /** BOM 头 id */
    private Long bomId;

    /** 行号（保存时按提交顺序 1..n 重排） */
    private Integer lineNo;

    /** 子件产品，关联 erp_product.id */
    private Long componentProductId;

    /** 单位用量（每 1 父件所需数量，>0） */
    private BigDecimal quantity;

    /** 损耗率（%，0-100） */
    private BigDecimal lossRate;

    /** 供应类型，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtBomSupplyTypeEnum} */
    private Integer supplyType;

    /** 可选工序号（对应工艺路线 step_no） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer processNo;

    /** 备注（可空） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String remark;

}
