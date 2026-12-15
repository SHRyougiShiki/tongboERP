package cn.iocoder.yudao.module.erpext.service.param;

import cn.iocoder.yudao.module.erpext.controller.admin.param.vo.ErpExtBizParamRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.param.vo.ErpExtBizParamSaveReqVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 业务参数 Service（PRD FR-FND-08）
 *
 * <p>读取语义：数据库覆盖值优先，否则取 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum} 注册表默认值。
 */
public interface ErpExtBizParamService {

    /**
     * 获得参数生效值（字符串形式）
     *
     * @param paramKey 参数键，必须在注册表中
     */
    String getValue(String paramKey);

    /** 获得字符串类型参数生效值 */
    String getString(String paramKey);

    /** 获得整数类型参数生效值 */
    Integer getInt(String paramKey);

    /** 获得小数类型参数生效值 */
    BigDecimal getDecimal(String paramKey);

    /** 获得布尔类型参数生效值 */
    Boolean getBoolean(String paramKey);

    /**
     * 获得单个参数（注册表定义 + 当前生效值）
     */
    ErpExtBizParamRespVO getParam(String paramKey);

    /**
     * 获得参数列表（注册表定义与数据库覆盖值合并后的生效视图）
     *
     * @param group 分组过滤，可空
     * @param key   参数键模糊过滤，可空
     */
    List<ErpExtBizParamRespVO> getParamList(String group, String key);

    /**
     * 保存参数覆盖值（按 paramKey upsert，保存前按注册表类型校验）
     */
    void saveParamValue(ErpExtBizParamSaveReqVO reqVO);

    /**
     * 删除参数覆盖值（恢复默认值，幂等）
     */
    void deleteParamValue(String paramKey);

}
