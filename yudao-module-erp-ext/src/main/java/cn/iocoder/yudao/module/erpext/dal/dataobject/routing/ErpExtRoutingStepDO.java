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

import java.math.BigDecimal;

/**
 * 工艺路线工序行 DO（PRD FR-MDM-08 / FR-SUB-05）
 *
 * <p>一层工序序列：工序号、名称、工作中心、标准工时、是否委外工序、是否检验点。
 */
@TableName("erp_ext_routing_step")
@KeySequence("erp_ext_routing_step_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtRoutingStepDO extends BaseDO {

    @TableId
    private Long id;

    /** 工艺路线头 id */
    private Long routingId;

    /** 工序号（>0，同一路线内唯一） */
    private Integer stepNo;

    /** 工序名称 */
    private String stepName;

    /** 工作中心，关联 erp_ext_work_center.id */
    private Long workCenterId;

    /** 标准工时（小时，>=0） */
    private BigDecimal standardHours;

    /** 是否委外工序（FR-SUB-05：委外工序不报工，走委外发料/回货） */
    private Boolean subcontractFlag;

    /** 是否检验点 */
    private Boolean inspectionFlag;

    /** 备注（可空） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String remark;

}
