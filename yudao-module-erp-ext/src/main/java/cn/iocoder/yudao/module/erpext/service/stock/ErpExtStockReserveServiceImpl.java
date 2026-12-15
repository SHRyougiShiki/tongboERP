package cn.iocoder.yudao.module.erpext.service.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockDO;
import cn.iocoder.yudao.module.erp.service.stock.ErpStockService;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockAvailableRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockReservePageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockReserveDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.stock.ErpExtStockReserveMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_BIZ_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_COUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_NOT_ENOUGH;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_PARAM_REQUIRED;

/**
 * 库存占用/预留 Service 实现类
 */
@Service
@Validated
public class ErpExtStockReserveServiceImpl implements ErpExtStockReserveService {

    @Resource
    private ErpExtStockReserveMapper reserveMapper;

    @Resource
    private ErpStockService erpStockService;

    @Override
    public PageResult<ErpExtStockReserveDO> getReservePage(ErpExtStockReservePageReqVO pageReqVO) {
        return reserveMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal reserve(Long productId, Long warehouseId, Integer bizType, Long bizId, Long bizItemId,
                              String bizNo, BigDecimal count) {
        if (productId == null || warehouseId == null || bizId == null || bizItemId == null) {
            throw exception(STOCK_RESERVE_PARAM_REQUIRED);
        }
        validateBizType(bizType);
        validateCount(count);

        // 1. 当前可用量；没有可用量时不占用（销售订单可照常审核，只是不占用）
        BigDecimal available = computeAvailableCount(productId, warehouseId);
        if (available.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal actual = count.min(available);

        // 2. 同一（业务类型 + 单据行 + 仓库）只保留一条有效记录：存在则累加
        List<ErpExtStockReserveDO> actives = reserveMapper.selectActiveList(bizType, bizItemId, warehouseId);
        if (!actives.isEmpty()) {
            ErpExtStockReserveDO existing = actives.get(0);
            existing.setCount(existing.getCount().add(actual));
            reserveMapper.updateById(existing);
        } else {
            reserveMapper.insert(ErpExtStockReserveDO.builder()
                    .productId(productId)
                    .warehouseId(warehouseId)
                    .bizType(bizType)
                    .bizId(bizId)
                    .bizItemId(bizItemId)
                    .bizNo(bizNo)
                    .count(actual)
                    .status(ErpExtStockReserveStatusEnum.ACTIVE.getStatus())
                    .build());
        }
        return actual;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal release(Integer bizType, Long bizId) {
        validateBizType(bizType);
        if (bizId == null) {
            throw exception(STOCK_RESERVE_PARAM_REQUIRED);
        }
        List<ErpExtStockReserveDO> actives = reserveMapper.selectActiveListByBiz(bizType, bizId);
        BigDecimal total = BigDecimal.ZERO;
        LocalDateTime now = LocalDateTime.now();
        for (ErpExtStockReserveDO active : actives) {
            total = total.add(active.getCount());
            ErpExtStockReserveDO update = new ErpExtStockReserveDO();
            update.setId(active.getId());
            update.setStatus(ErpExtStockReserveStatusEnum.RELEASED.getStatus());
            update.setReleaseTime(now);
            reserveMapper.updateById(update);
        }
        return total;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal consume(Integer bizType, Long bizItemId, Long warehouseId, BigDecimal count) {
        validateBizType(bizType);
        if (bizItemId == null || warehouseId == null) {
            throw exception(STOCK_RESERVE_PARAM_REQUIRED);
        }
        validateCount(count);

        List<ErpExtStockReserveDO> actives = reserveMapper.selectActiveList(bizType, bizItemId, warehouseId);
        if (actives.isEmpty()) {
            throw exception(STOCK_RESERVE_NOT_ENOUGH);
        }
        ErpExtStockReserveDO active = actives.get(0);
        if (active.getCount().compareTo(count) < 0) {
            throw exception(STOCK_RESERVE_NOT_ENOUGH);
        }
        BigDecimal remain = active.getCount().subtract(count);
        ErpExtStockReserveDO update = new ErpExtStockReserveDO();
        update.setId(active.getId());
        update.setCount(remain);
        if (remain.compareTo(BigDecimal.ZERO) == 0) {
            update.setStatus(ErpExtStockReserveStatusEnum.CONSUMED.getStatus());
            update.setReleaseTime(LocalDateTime.now());
        }
        reserveMapper.updateById(update);
        return remain;
    }

    @Override
    public BigDecimal getReservedCount(Long productId, Long warehouseId, Integer bizType) {
        if (productId == null || warehouseId == null) {
            return BigDecimal.ZERO;
        }
        return sumCount(reserveMapper.selectActiveListByProduct(productId, warehouseId, bizType));
    }

    @Override
    public ErpExtStockAvailableRespVO getAvailability(Long productId, Long warehouseId) {
        ErpExtStockAvailableRespVO resp = new ErpExtStockAvailableRespVO();
        resp.setProductId(productId);
        resp.setWarehouseId(warehouseId);
        BigDecimal stock = getStockCount(productId, warehouseId);
        BigDecimal saleOccupied = getReservedCount(productId, warehouseId, ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType());
        BigDecimal prodReserved = getReservedCount(productId, warehouseId, ErpExtStockReserveBizTypeEnum.PROD_ORDER.getType());
        BigDecimal otherReserved = getReservedCount(productId, warehouseId, ErpExtStockReserveBizTypeEnum.OTHER.getType());
        resp.setStockCount(stock);
        resp.setSaleOccupiedCount(saleOccupied);
        resp.setProdReservedCount(prodReserved);
        resp.setOtherReservedCount(otherReserved);
        resp.setAvailableCount(stock.subtract(saleOccupied).subtract(prodReserved).subtract(otherReserved));
        return resp;
    }

    /**
     * 可用量 = 现存量 − 全部有效占用（销售占用 + 生产预留 + 其他占用）
     */
    private BigDecimal computeAvailableCount(Long productId, Long warehouseId) {
        return getAvailability(productId, warehouseId).getAvailableCount();
    }

    private BigDecimal getStockCount(Long productId, Long warehouseId) {
        ErpStockDO stock = erpStockService.getStock(productId, warehouseId);
        if (stock == null || stock.getCount() == null) {
            return BigDecimal.ZERO;
        }
        return stock.getCount();
    }

    private static BigDecimal sumCount(List<ErpExtStockReserveDO> list) {
        return list.stream().map(ErpExtStockReserveDO::getCount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void validateBizType(Integer bizType) {
        if (ErpExtStockReserveBizTypeEnum.valueOf(bizType) == null) {
            throw exception(STOCK_RESERVE_BIZ_TYPE_INVALID);
        }
    }

    private static void validateCount(BigDecimal count) {
        if (count == null || count.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(STOCK_RESERVE_COUNT_INVALID);
        }
    }

}
