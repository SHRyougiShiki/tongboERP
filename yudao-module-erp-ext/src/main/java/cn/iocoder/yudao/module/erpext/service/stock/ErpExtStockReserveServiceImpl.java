package cn.iocoder.yudao.module.erpext.service.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockDO;
import cn.iocoder.yudao.module.erp.service.stock.ErpStockService;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockAvailableRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockReservePageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockLockDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockReserveDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.stock.ErpExtStockLockMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.stock.ErpExtStockReserveMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_BIZ_NO_TOO_LONG;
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
    private ErpExtStockLockMapper stockLockMapper;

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
        if (bizNo != null && bizNo.length() > 64) {
            throw exception(STOCK_RESERVE_BIZ_NO_TOO_LONG);
        }

        // 1. 锁定「物料 + 仓库」锚点行（始终存在的一行），同物料同仓库的并发占用在此串行化；
        //    避免在可能为空的有效占用范围上加间隙锁导致死锁/失效（ADR-01：不锁 erp_stock）
        lockStockAnchor(productId, warehouseId);

        // 2. 当前读：用锁定读到的有效占用行计算可用量与待累加记录，避免 RR 快照读看不到并发事务刚提交的占用
        List<ErpExtStockReserveDO> lockedActives = reserveMapper.selectActiveListByProductForUpdate(productId, warehouseId, null);
        BigDecimal available = getStockCount(productId, warehouseId).subtract(sumCount(lockedActives));
        if (available.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal actual = count.min(available);

        // 3. 同一（业务类型 + 单据行 + 仓库）只保留一条有效记录：存在则累加
        ErpExtStockReserveDO existing = lockedActives.stream()
                .filter(r -> bizType.equals(r.getBizType()) && bizItemId.equals(r.getBizItemId())
                        && warehouseId.equals(r.getWarehouseId()))
                .min(Comparator.comparing(ErpExtStockReserveDO::getId))
                .orElse(null);
        if (existing != null) {
            ErpExtStockReserveDO update = new ErpExtStockReserveDO();
            update.setId(existing.getId());
            update.setCount(existing.getCount().add(actual));
            if (bizNo != null) {
                update.setBizNo(bizNo);
            }
            reserveMapper.updateById(update);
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
        List<ErpExtStockReserveDO> actives = reserveMapper.selectActiveListByBizForUpdate(bizType, bizId);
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

        List<ErpExtStockReserveDO> actives = reserveMapper.selectActiveListForUpdate(bizType, bizItemId, warehouseId);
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
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal consumeUpTo(Integer bizType, Long bizItemId, Long warehouseId, BigDecimal count) {
        validateBizType(bizType);
        if (bizItemId == null || warehouseId == null) {
            throw exception(STOCK_RESERVE_PARAM_REQUIRED);
        }
        validateCount(count);
        List<ErpExtStockReserveDO> actives = reserveMapper.selectActiveListForUpdate(bizType, bizItemId, warehouseId);
        if (actives.isEmpty()) {
            return BigDecimal.ZERO;
        }
        ErpExtStockReserveDO active = actives.get(0);
        BigDecimal actual = active.getCount().min(count);
        if (actual.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal remain = active.getCount().subtract(actual);
        ErpExtStockReserveDO update = new ErpExtStockReserveDO();
        update.setId(active.getId());
        update.setCount(remain);
        if (remain.compareTo(BigDecimal.ZERO) == 0) {
            update.setStatus(ErpExtStockReserveStatusEnum.CONSUMED.getStatus());
            update.setReleaseTime(LocalDateTime.now());
        }
        reserveMapper.updateById(update);
        return actual;
    }

    @Override
    public List<ErpExtStockReserveDO> getActiveReserveList(Integer bizType, Long bizId) {
        validateBizType(bizType);
        if (bizId == null) {
            return List.of();
        }
        return reserveMapper.selectActiveListByBiz(bizType, bizId);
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
        if (productId == null || warehouseId == null) {
            throw exception(STOCK_RESERVE_PARAM_REQUIRED);
        }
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
        // FR-INV-01：可用量不得为负 → 截断为 0，同时用 shortageCount 暴露超占数量
        BigDecimal rawAvailable = stock.subtract(saleOccupied).subtract(prodReserved).subtract(otherReserved);
        resp.setAvailableCount(rawAvailable.max(BigDecimal.ZERO));
        resp.setShortageCount(rawAvailable.compareTo(BigDecimal.ZERO) < 0 ? rawAvailable.negate() : BigDecimal.ZERO);
        return resp;
    }

    /**
     * 确保并锁定「物料 + 仓库」锚点行。
     * 首次占用时先尝试插入锚点行（并发时后到者捕获唯一键冲突，等待先到事务提交后继续），再 SELECT ... FOR UPDATE。
     * 多方并发首次插入时，InnoDB 的重复键 S 锁可能与随后升级的 X 锁形成死锁（死锁牺牲方会被回滚当前语句），
     * 这里对悲观锁失败做有限次重试即可等到锚点行可读。
     */
    private void lockStockAnchor(Long productId, Long warehouseId) {
        for (int attempt = 1; ; attempt++) {
            try {
                doLockStockAnchor(productId, warehouseId);
                return;
            } catch (PessimisticLockingFailureException e) {
                if (attempt >= 3) {
                    throw e;
                }
            }
        }
    }

    private void doLockStockAnchor(Long productId, Long warehouseId) {
        ErpExtStockLockDO lock = stockLockMapper.selectByProductAndWarehouse(productId, warehouseId);
        if (lock == null) {
            try {
                stockLockMapper.insert(ErpExtStockLockDO.builder()
                        .productId(productId)
                        .warehouseId(warehouseId)
                        .build());
            } catch (DuplicateKeyException ignore) {
                // 并发首次占用：另一事务已插入锚点行，继续走下面的锁定读即可
            }
        }
        stockLockMapper.selectForUpdate(productId, warehouseId);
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
