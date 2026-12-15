package cn.iocoder.yudao.module.erpext.dal.mysql.sale;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderExtDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单扩展 Mapper
 */
@Mapper
public interface ErpExtSaleOrderExtMapper extends BaseMapperX<ErpExtSaleOrderExtDO> {

    default ErpExtSaleOrderExtDO selectByOrderId(Long orderId) {
        return selectOne(new LambdaQueryWrapperX<ErpExtSaleOrderExtDO>()
                .eq(ErpExtSaleOrderExtDO::getOrderId, orderId));
    }

    /** 锁定订单扩展行（仅当扩展记录已存在时有效；不存在返回 null） */
    default ErpExtSaleOrderExtDO selectByOrderIdForUpdate(Long orderId) {
        return selectOneForUpdate(ErpExtSaleOrderExtDO::getOrderId, orderId);
    }

}
