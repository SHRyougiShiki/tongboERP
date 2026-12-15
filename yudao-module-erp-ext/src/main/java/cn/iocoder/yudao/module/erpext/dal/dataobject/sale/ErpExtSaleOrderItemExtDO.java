package cn.iocoder.yudao.module.erpext.dal.dataobject.sale;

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

import java.time.LocalDate;

/**
 * 销售订单项扩展 DO（FR-SD-01/03/09）
 *
 * <p>承诺交期、发货仓库、ETO 标记、关联 BOM 版本；发货仓库优先于物料扩展默认仓库用于库存占用。
 */
@TableName("erp_ext_sale_order_item_ext")
@KeySequence("erp_ext_sale_order_item_ext_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtSaleOrderItemExtDO extends BaseDO {

    @TableId
    private Long id;

    /** 销售订单编号（冗余，便于按单查询） */
    private Long orderId;

    /** 销售订单项编号，关联 erp_sale_order_items.id */
    private Long orderItemId;

    /** 承诺交期 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate promisedDate;

    /** 发货仓库编号（erp_warehouse.id） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long warehouseId;

    /** 是否 ETO 行 */
    private Boolean isEto;

    /** 关联 BOM 版本编号（erp_ext_bom.id） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long bomId;

}
