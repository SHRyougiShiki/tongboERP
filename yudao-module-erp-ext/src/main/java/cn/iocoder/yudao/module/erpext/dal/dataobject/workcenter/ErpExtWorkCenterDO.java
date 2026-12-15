package cn.iocoder.yudao.module.erpext.dal.dataobject.workcenter;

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

/**
 * 工作中心 DO（PRD FR-MDM-09）
 */
@TableName("erp_ext_work_center")
@KeySequence("erp_ext_work_center_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtWorkCenterDO extends BaseDO {

    @TableId
    private Long id;

    /** 工作中心编码（未删除记录唯一） */
    private String code;

    /** 工作中心名称 */
    private String name;

    /** 状态：0 启用、1 停用（CommonStatusEnum） */
    private Integer status;

    /** 备注（可空，更新时允许清空） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String remark;

}
