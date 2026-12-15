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
import java.time.LocalDateTime;

/**
 * 销售订单扩展 DO（FR-SD-01/06/09）
 *
 * <p>不改上游 erp_sale_order 表：要求交期、项目号、ETO、关联 BOM、扩展业务状态（关闭/取消）放本表。
 */
@TableName("erp_ext_sale_order_ext")
@KeySequence("erp_ext_sale_order_ext_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtSaleOrderExtDO extends BaseDO {

    @TableId
    private Long id;

    /** 销售订单编号，关联 erp_sale_order.id */
    private Long orderId;

    /** 订单要求交期（可空，可被行承诺交期细化） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate requiredDate;

    /** 项目号（ETO） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String projectNo;

    /** 是否 ETO 按订单设计 */
    private Boolean isEto;

    /** 关联 BOM 版本编号（erp_ext_bom.id） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long bomId;

    /** 业务状态，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtSaleOrderBizStatusEnum} */
    private Integer bizStatus;

    /** 关闭/取消时间 */
    private LocalDateTime statusChangeTime;

    /** 关闭/取消原因 */
    private String statusChangeReason;

    /** 备注 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String remark;

}
