package cn.iocoder.yudao.module.erpext.dal.mysql.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockReservePageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockReserveDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 库存占用/预留 Mapper
 */
@Mapper
public interface ErpExtStockReserveMapper extends BaseMapperX<ErpExtStockReserveDO> {

    default PageResult<ErpExtStockReserveDO> selectPage(ErpExtStockReservePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpExtStockReserveDO>()
                .eqIfPresent(ErpExtStockReserveDO::getProductId, reqVO.getProductId())
                .eqIfPresent(ErpExtStockReserveDO::getWarehouseId, reqVO.getWarehouseId())
                .eqIfPresent(ErpExtStockReserveDO::getBizType, reqVO.getBizType())
                .eqIfPresent(ErpExtStockReserveDO::getBizId, reqVO.getBizId())
                .eqIfPresent(ErpExtStockReserveDO::getBizItemId, reqVO.getBizItemId())
                .eqIfPresent(ErpExtStockReserveDO::getStatus, reqVO.getStatus())
                .likeIfPresent(ErpExtStockReserveDO::getBizNo, reqVO.getBizNo())
                .orderByDesc(ErpExtStockReserveDO::getId));
    }

    default List<ErpExtStockReserveDO> selectActiveList(Integer bizType, Long bizItemId, Long warehouseId) {
        return selectList(new LambdaQueryWrapperX<ErpExtStockReserveDO>()
                .eq(ErpExtStockReserveDO::getBizType, bizType)
                .eq(ErpExtStockReserveDO::getBizItemId, bizItemId)
                .eq(ErpExtStockReserveDO::getWarehouseId, warehouseId)
                .eq(ErpExtStockReserveDO::getStatus, cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum.ACTIVE.getStatus())
                .orderByAsc(ErpExtStockReserveDO::getId));
    }

    default List<ErpExtStockReserveDO> selectActiveListByProduct(Long productId, Long warehouseId, Integer bizType) {
        return selectList(new LambdaQueryWrapperX<ErpExtStockReserveDO>()
                .eq(ErpExtStockReserveDO::getProductId, productId)
                .eq(ErpExtStockReserveDO::getWarehouseId, warehouseId)
                .eqIfPresent(ErpExtStockReserveDO::getBizType, bizType)
                .eq(ErpExtStockReserveDO::getStatus, cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum.ACTIVE.getStatus()));
    }

    default List<ErpExtStockReserveDO> selectActiveListByBiz(Integer bizType, Long bizId) {
        return selectList(new LambdaQueryWrapperX<ErpExtStockReserveDO>()
                .eq(ErpExtStockReserveDO::getBizType, bizType)
                .eq(ErpExtStockReserveDO::getBizId, bizId)
                .eq(ErpExtStockReserveDO::getStatus, cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum.ACTIVE.getStatus()));
    }

}
