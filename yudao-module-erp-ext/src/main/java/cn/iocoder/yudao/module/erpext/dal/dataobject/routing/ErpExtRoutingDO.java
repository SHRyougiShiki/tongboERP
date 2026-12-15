package cn.iocoder.yudao.module.erpext.dal.dataobject.routing;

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
 * 工艺路线头 DO（PRD FR-MDM-08）
 *
 * <p>同一产品可多版本；同一产品未删除记录内 version 唯一（MySQL 生成列 + 唯一索引保证）。
 */
@TableName("erp_ext_routing")
@KeySequence("erp_ext_routing_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtRoutingDO extends BaseDO {

    @TableId
    private Long id;

    /** 产品，关联 erp_product.id */
    private Long productId;

    /** 版本号 */
    private String version;

    /** 状态，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtLifecycleStatusEnum} */
    private Integer status;

    /** 是否默认版本（列 is_default） */
    @TableField("is_default")
    private Boolean defaultFlag;

    /** 生效日期（含当天） */
    private LocalDate effectiveDate;

    /** 失效日期（含当天，空=长期有效；更新时允许清空） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate expireDate;

    /** 备注（可空，更新时允许清空） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String remark;

}
