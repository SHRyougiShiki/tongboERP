package cn.iocoder.yudao.module.erpext.dal.dataobject.stock;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存占用/预留 DO（PRD BR-06 / FR-INV-10）
 *
 * <p>可用量 = erp_stock 现存量 − 有效销售占用 − 有效生产预留。
 * 占用粒度：业务类型 + 单据行 + 仓库；同一粒度只保留一条 ACTIVE 记录。
 */
@TableName("erp_ext_stock_reserve")
@KeySequence("erp_ext_stock_reserve_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtStockReserveDO extends BaseDO {

    @TableId
    private Long id;

    /** 物料，关联 erp_product.id */
    private Long productId;

    /** 仓库，关联 erp_warehouse.id */
    private Long warehouseId;

    /** 业务类型，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum} */
    private Integer bizType;

    /** 来源单据 ID（销售订单 / 生产工单） */
    private Long bizId;

    /** 来源单据行 ID */
    private Long bizItemId;

    /** 来源单号（冗余展示） */
    private String bizNo;

    /** 当前有效占用数量 */
    private BigDecimal count;

    /** 状态，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum} */
    private Integer status;

    /** 释放/核销完成时间 */
    private LocalDateTime releaseTime;

    /** 备注 */
    private String remark;

}
