package cn.iocoder.yudao.module.erpext.dal.dataobject.product;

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
 * 物料/产品扩展 DO（1:1 关联 erp_product.id，PRD FR-MDM-01）
 *
 * <p>不修改上游 erp_product 表（ADR-02）；未建扩展记录的物料按默认值处理。
 */
@TableName("erp_ext_product")
@KeySequence("erp_ext_product_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtProductDO extends BaseDO {

    @TableId
    private Long id;

    /** 关联 erp_product.id */
    private Long productId;

    /** 物料属性，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtMaterialTypeEnum} */
    private Integer materialType;

    /**
     * 默认仓库，关联 erp_warehouse.id
     *
     * <p>以下可空字段统一使用 {@link FieldStrategy#ALWAYS}：save 接口是「整单覆盖」语义，
     * 更新时必须能把未传的字段写回 NULL（MyBatis-Plus 默认忽略 null 字段）。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long defaultWarehouseId;

    /** 默认税率（%），0-100 */
    private BigDecimal taxRate;

    /** 安全库存下限 */
    private BigDecimal safetyStock;

    /** 库存上限（可空） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal maxStock;

    /** 最低采购量（可空） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal minPurchaseQty;

    /** 采购提前期（天，可空） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer leadTimeDays;

    /** 是否启用批次管理（P1 生效） */
    private Boolean batchFlag;

    /** 效期天数（可空） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer shelfLifeDays;

    /** 来料是否必检（IQC） */
    private Boolean inspectionRequired;

    /** 备注 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String remark;

}
