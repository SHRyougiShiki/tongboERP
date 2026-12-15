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

    // ========== 锁定读（FOR UPDATE）：占用/核销/释放需在事务内调用 ==========

    /**
     * 锁定「物料 + 仓库」下全部有效占用行（可按业务类型过滤）。
     *
     * <p>reserve 在锁定锚点行（erp_ext_stock_lock）后再调用本方做当前读：
     * 拿到同物料同仓库最新已提交的有效占用（避免 RR 快照读看不到并发事务刚提交的占用）。
     * 注意不加 ORDER BY，避免 MySQL 优化器改走主键扫描从而放大锁定范围。
     */
    default List<ErpExtStockReserveDO> selectActiveListByProductForUpdate(Long productId, Long warehouseId, Integer bizType) {
        return selectListForUpdate(new LambdaQueryWrapperX<ErpExtStockReserveDO>()
                .eq(ErpExtStockReserveDO::getProductId, productId)
                .eq(ErpExtStockReserveDO::getWarehouseId, warehouseId)
                .eqIfPresent(ErpExtStockReserveDO::getBizType, bizType)
                .eq(ErpExtStockReserveDO::getStatus, cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum.ACTIVE.getStatus()));
    }

    /**
     * 锁定「业务类型 + 单据行 + 仓库」下的有效占用行（consume 使用）
     */
    default List<ErpExtStockReserveDO> selectActiveListForUpdate(Integer bizType, Long bizItemId, Long warehouseId) {
        return selectListForUpdate(new LambdaQueryWrapperX<ErpExtStockReserveDO>()
                .eq(ErpExtStockReserveDO::getBizType, bizType)
                .eq(ErpExtStockReserveDO::getBizItemId, bizItemId)
                .eq(ErpExtStockReserveDO::getWarehouseId, warehouseId)
                .eq(ErpExtStockReserveDO::getStatus, cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum.ACTIVE.getStatus()));
    }

    /**
     * 锁定「业务类型 + 单据」下的有效占用行（release 使用）
     */
    default List<ErpExtStockReserveDO> selectActiveListByBizForUpdate(Integer bizType, Long bizId) {
        return selectListForUpdate(new LambdaQueryWrapperX<ErpExtStockReserveDO>()
                .eq(ErpExtStockReserveDO::getBizType, bizType)
                .eq(ErpExtStockReserveDO::getBizId, bizId)
                .eq(ErpExtStockReserveDO::getStatus, cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum.ACTIVE.getStatus()));
    }

}
