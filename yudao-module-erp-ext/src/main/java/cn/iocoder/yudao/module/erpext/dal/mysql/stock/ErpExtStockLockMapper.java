package cn.iocoder.yudao.module.erpext.dal.mysql.stock;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockLockDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存占用锁锚点 Mapper
 */
@Mapper
public interface ErpExtStockLockMapper extends BaseMapperX<ErpExtStockLockDO> {

    default ErpExtStockLockDO selectByProductAndWarehouse(Long productId, Long warehouseId) {
        return selectOne(new LambdaQueryWrapperX<ErpExtStockLockDO>()
                .eq(ErpExtStockLockDO::getProductId, productId)
                .eq(ErpExtStockLockDO::getWarehouseId, warehouseId));
    }

    /** 锁定读：必须在事务内调用（要求锚点行已存在） */
    default ErpExtStockLockDO selectForUpdate(Long productId, Long warehouseId) {
        return selectOneForUpdate(ErpExtStockLockDO::getProductId, productId,
                ErpExtStockLockDO::getWarehouseId, warehouseId);
    }

}
