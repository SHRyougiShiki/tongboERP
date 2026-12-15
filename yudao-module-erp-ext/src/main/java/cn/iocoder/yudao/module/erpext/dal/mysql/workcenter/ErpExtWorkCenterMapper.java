package cn.iocoder.yudao.module.erpext.dal.mysql.workcenter;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.workcenter.ErpExtWorkCenterDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工作中心 Mapper
 */
@Mapper
public interface ErpExtWorkCenterMapper extends BaseMapperX<ErpExtWorkCenterDO> {

    default ErpExtWorkCenterDO selectByCode(String code) {
        return selectOne(ErpExtWorkCenterDO::getCode, code);
    }

    default PageResult<ErpExtWorkCenterDO> selectPage(ErpExtWorkCenterPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpExtWorkCenterDO>()
                .likeIfPresent(ErpExtWorkCenterDO::getCode, reqVO.getCode())
                .likeIfPresent(ErpExtWorkCenterDO::getName, reqVO.getName())
                .eqIfPresent(ErpExtWorkCenterDO::getStatus, reqVO.getStatus())
                .orderByAsc(ErpExtWorkCenterDO::getId));
    }

}
