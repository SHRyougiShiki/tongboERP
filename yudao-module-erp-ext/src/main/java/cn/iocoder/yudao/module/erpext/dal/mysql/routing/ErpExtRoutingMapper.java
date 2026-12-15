package cn.iocoder.yudao.module.erpext.dal.mysql.routing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.controller.admin.routing.vo.ErpExtRoutingPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingDO;
import cn.iocoder.yudao.module.erpext.enums.ErpExtLifecycleStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 工艺路线头 Mapper
 */
@Mapper
public interface ErpExtRoutingMapper extends BaseMapperX<ErpExtRoutingDO> {

    default ErpExtRoutingDO selectByProductIdAndVersion(Long productId, String version) {
        return selectOne(new LambdaQueryWrapperX<ErpExtRoutingDO>()
                .eq(ErpExtRoutingDO::getProductId, productId)
                .eq(ErpExtRoutingDO::getVersion, version));
    }

    default List<ErpExtRoutingDO> selectActiveListByProductId(Long productId) {
        return selectList(new LambdaQueryWrapperX<ErpExtRoutingDO>()
                .eq(ErpExtRoutingDO::getProductId, productId)
                .eq(ErpExtRoutingDO::getStatus, ErpExtLifecycleStatusEnum.ACTIVE.getStatus())
                .orderByAsc(ErpExtRoutingDO::getId));
    }

    default List<ErpExtRoutingDO> selectListByProductId(Long productId) {
        return selectList(new LambdaQueryWrapperX<ErpExtRoutingDO>()
                .eq(ErpExtRoutingDO::getProductId, productId));
    }

    default PageResult<ErpExtRoutingDO> selectPage(ErpExtRoutingPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpExtRoutingDO>()
                .eqIfPresent(ErpExtRoutingDO::getProductId, reqVO.getProductId())
                .likeIfPresent(ErpExtRoutingDO::getVersion, reqVO.getVersion())
                .eqIfPresent(ErpExtRoutingDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ErpExtRoutingDO::getDefaultFlag, reqVO.getDefaultFlag())
                .orderByDesc(ErpExtRoutingDO::getId));
    }

}
