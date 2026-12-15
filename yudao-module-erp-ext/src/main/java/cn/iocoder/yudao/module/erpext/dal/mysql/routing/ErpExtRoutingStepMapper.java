package cn.iocoder.yudao.module.erpext.dal.mysql.routing;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingStepDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 工艺路线工序行 Mapper
 */
@Mapper
public interface ErpExtRoutingStepMapper extends BaseMapperX<ErpExtRoutingStepDO> {

    default List<ErpExtRoutingStepDO> selectListByRoutingId(Long routingId) {
        return selectList(new LambdaQueryWrapperX<ErpExtRoutingStepDO>()
                .eq(ErpExtRoutingStepDO::getRoutingId, routingId)
                .orderByAsc(ErpExtRoutingStepDO::getStepNo)
                .orderByAsc(ErpExtRoutingStepDO::getId));
    }

    default void deleteByRoutingId(Long routingId) {
        delete(new LambdaQueryWrapperX<ErpExtRoutingStepDO>().eq(ErpExtRoutingStepDO::getRoutingId, routingId));
    }

    default Long selectCountByWorkCenterId(Long workCenterId) {
        return selectCount(ErpExtRoutingStepDO::getWorkCenterId, workCenterId);
    }

}
