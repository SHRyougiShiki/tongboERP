package cn.iocoder.yudao.module.erpext.dal.dataobject.param;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 业务参数 DO（PRD FR-FND-08）
 *
 * <p>表中只保存「覆盖值」：存在记录则覆盖 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum}
 * 中的默认值；删除记录恢复默认。
 *
 * <p>MySQL 表另有生成列 active_param_key（未删除取 param_key，已删除为 NULL）与唯一索引，用于逻辑删除下保证唯一；
 * 该列不映射到 DO，新增记录时不写入。
 */
@TableName("erp_ext_biz_param")
@KeySequence("erp_ext_biz_param_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtBizParamDO extends BaseDO {

    @TableId
    private Long id;

    /** 参数键（对应 ErpExtBizParamEnum.key） */
    private String paramKey;

    /** 参数名称（保存时取注册表快照） */
    private String paramName;

    /** 分组：SD / MM / MFG / INV / FI / MDM */
    private String paramGroup;

    /** 参数值（统一字符串存储，按 valueType 解析） */
    private String paramValue;

    /** 值类型，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamValueTypeEnum} */
    private Integer valueType;

    /** 说明（保存时取注册表快照） */
    private String description;

}
