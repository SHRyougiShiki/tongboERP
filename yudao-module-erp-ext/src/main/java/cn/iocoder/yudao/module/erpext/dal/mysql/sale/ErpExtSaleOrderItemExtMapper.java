package cn.iocoder.yudao.module.erpext.dal.mysql.sale;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderItemExtDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 销售订单项扩展 Mapper
 */
@Mapper
public interface ErpExtSaleOrderItemExtMapper extends BaseMapperX<ErpExtSaleOrderItemExtDO> {

    default List<ErpExtSaleOrderItemExtDO> selectListByOrderId(Long orderId) {
        return selectList(new LambdaQueryWrapperX<ErpExtSaleOrderItemExtDO>()
                .eq(ErpExtSaleOrderItemExtDO::getOrderId, orderId)
                .orderByAsc(ErpExtSaleOrderItemExtDO::getId));
    }

    default ErpExtSaleOrderItemExtDO selectByOrderItemId(Long orderItemId) {
        return selectOne(new LambdaQueryWrapperX<ErpExtSaleOrderItemExtDO>()
                .eq(ErpExtSaleOrderItemExtDO::getOrderItemId, orderItemId));
    }

}
