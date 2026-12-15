package cn.iocoder.yudao.module.erpext.dal.mysql.sale;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderChangeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 销售订单变更记录 Mapper
 */
@Mapper
public interface ErpExtSaleOrderChangeMapper extends BaseMapperX<ErpExtSaleOrderChangeDO> {

    default List<ErpExtSaleOrderChangeDO> selectListByOrderId(Long orderId) {
        return selectList(new LambdaQueryWrapperX<ErpExtSaleOrderChangeDO>()
                .eq(ErpExtSaleOrderChangeDO::getOrderId, orderId)
                .orderByDesc(ErpExtSaleOrderChangeDO::getVersionNo));
    }

}
