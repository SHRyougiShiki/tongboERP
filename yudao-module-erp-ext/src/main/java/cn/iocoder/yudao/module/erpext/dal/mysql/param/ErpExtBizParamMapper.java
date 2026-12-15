package cn.iocoder.yudao.module.erpext.dal.mysql.param;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.param.ErpExtBizParamDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 业务参数 Mapper
 */
@Mapper
public interface ErpExtBizParamMapper extends BaseMapperX<ErpExtBizParamDO> {

    default ErpExtBizParamDO selectByParamKey(String paramKey) {
        return selectOne(ErpExtBizParamDO::getParamKey, paramKey);
    }

    /** 锁定读（当前读）：用于并发首次插入冲突后的兜底重查 */
    default ErpExtBizParamDO selectByParamKeyForUpdate(String paramKey) {
        return selectOneForUpdate(ErpExtBizParamDO::getParamKey, paramKey);
    }

}
