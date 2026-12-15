package cn.iocoder.yudao.module.erpext.service.sale;

import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderItemDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import cn.iocoder.yudao.module.erp.service.stock.ErpWarehouseService;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderExtRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderExtSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderTrackingRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderExtDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderItemExtDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockReserveDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.sale.ErpExtSaleOrderExtMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.sale.ErpExtSaleOrderItemExtMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtSaleOrderBizStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.service.bom.ErpExtBomService;
import cn.iocoder.yudao.module.erpext.service.product.ErpExtProductService;
import cn.iocoder.yudao.module.erpext.service.stock.ErpExtStockReserveService;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_BOM_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CANCEL_HAS_EXECUTION;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ITEM_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ITEM_NOT_IN_ORDER;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_PROJECT_NO_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_REASON_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_WAREHOUSE_NOT_EXISTS;

/**
 * 销售订单扩展 Service 实现类
 */
@Service
@Validated
public class ErpExtSaleOrderExtServiceImpl implements ErpExtSaleOrderExtService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    @Resource
    private ErpExtSaleOrderExtMapper orderExtMapper;

    @Resource
    private ErpExtSaleOrderItemExtMapper itemExtMapper;

    @Resource
    private ErpSaleOrderService saleOrderService;

    @Resource
    private ErpWarehouseService warehouseService;

    @Resource
    private ErpExtBomService bomService;

    @Resource
    private ErpExtProductService productExtService;

    @Resource
    private ErpExtStockReserveService stockReserveService;

    @Override
    public ErpExtSaleOrderExtDO getOrderExt(Long orderId) {
        if (orderId == null) {
            return null;
        }
        return orderExtMapper.selectByOrderId(orderId);
    }

    @Override
    public List<ErpExtSaleOrderItemExtDO> getItemExtList(Long orderId) {
        if (orderId == null) {
            return List.of();
        }
        return itemExtMapper.selectListByOrderId(orderId);
    }

    @Override
    public Integer getBizStatus(Long orderId) {
        ErpExtSaleOrderExtDO ext = getOrderExt(orderId);
        if (ext == null || ext.getBizStatus() == null) {
            return ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus();
        }
        return ext.getBizStatus();
    }

    @Override
    public ErpExtSaleOrderExtRespVO getSaleOrderExt(Long orderId) {
        ErpSaleOrderDO order = getSaleOrderOrThrow(orderId);
        ErpExtSaleOrderExtDO ext = orderExtMapper.selectByOrderId(orderId);
        ErpExtSaleOrderExtRespVO resp = new ErpExtSaleOrderExtRespVO();
        resp.setOrderId(order.getId());
        resp.setBizStatus(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());
        resp.setIsEto(false);
        if (ext != null) {
            resp.setRequiredDate(ext.getRequiredDate());
            resp.setProjectNo(ext.getProjectNo());
            resp.setIsEto(Boolean.TRUE.equals(ext.getIsEto()));
            resp.setBomId(ext.getBomId());
            resp.setBizStatus(ext.getBizStatus() != null ? ext.getBizStatus()
                    : ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());
            resp.setStatusChangeTime(ext.getStatusChangeTime());
            resp.setStatusChangeReason(ext.getStatusChangeReason());
            resp.setRemark(ext.getRemark());
        }
        List<ErpExtSaleOrderExtRespVO.Item> items = new ArrayList<>();
        for (ErpExtSaleOrderItemExtDO itemExt : itemExtMapper.selectListByOrderId(orderId)) {
            ErpExtSaleOrderExtRespVO.Item item = new ErpExtSaleOrderExtRespVO.Item();
            item.setOrderItemId(itemExt.getOrderItemId());
            item.setPromisedDate(itemExt.getPromisedDate());
            item.setWarehouseId(itemExt.getWarehouseId());
            item.setIsEto(Boolean.TRUE.equals(itemExt.getIsEto()));
            item.setBomId(itemExt.getBomId());
            items.add(item);
        }
        resp.setItems(items);
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSaleOrderExt(ErpExtSaleOrderExtSaveReqVO reqVO) {
        Long orderId = reqVO.getOrderId();
        getSaleOrderOrThrow(orderId);
        // 1. 基础校验
        String projectNo = normalize(reqVO.getProjectNo());
        if (projectNo != null && projectNo.length() > 64) {
            throw exception(SALE_ORDER_EXT_PROJECT_NO_TOO_LONG);
        }
        String remark = normalize(reqVO.getRemark());
        if (remark != null && remark.length() > 500) {
            throw exception(SALE_ORDER_EXT_REMARK_TOO_LONG);
        }
        if (reqVO.getBomId() != null && bomService.getBom(reqVO.getBomId()) == null) {
            throw exception(SALE_ORDER_EXT_BOM_NOT_EXISTS, reqVO.getBomId());
        }
        // 2. 校验订单项归属、重复、仓库与 BOM 引用
        List<ErpSaleOrderItemDO> orderItems = saleOrderService.getSaleOrderItemListByOrderId(orderId);
        Set<Long> orderItemIds = new HashSet<>();
        if (orderItems != null) {
            for (ErpSaleOrderItemDO orderItem : orderItems) {
                orderItemIds.add(orderItem.getId());
            }
        }
        List<ErpExtSaleOrderExtSaveReqVO.Item> reqItems =
                reqVO.getItems() != null ? reqVO.getItems() : List.of();
        Set<Long> seenItemIds = new HashSet<>();
        for (ErpExtSaleOrderExtSaveReqVO.Item item : reqItems) {
            if (item.getOrderItemId() == null || !orderItemIds.contains(item.getOrderItemId())) {
                throw exception(SALE_ORDER_EXT_ITEM_NOT_IN_ORDER, item.getOrderItemId());
            }
            if (!seenItemIds.add(item.getOrderItemId())) {
                throw exception(SALE_ORDER_EXT_ITEM_DUPLICATE, item.getOrderItemId());
            }
            if (item.getWarehouseId() != null && warehouseService.getWarehouse(item.getWarehouseId()) == null) {
                throw exception(SALE_ORDER_EXT_WAREHOUSE_NOT_EXISTS, item.getWarehouseId());
            }
            if (item.getBomId() != null && bomService.getBom(item.getBomId()) == null) {
                throw exception(SALE_ORDER_EXT_BOM_NOT_EXISTS, item.getBomId());
            }
        }
        // 3. 保存订单头扩展（不触碰 bizStatus 等执行状态字段）
        ErpExtSaleOrderExtDO existing = orderExtMapper.selectByOrderId(orderId);
        if (existing == null) {
            orderExtMapper.insert(ErpExtSaleOrderExtDO.builder()
                    .orderId(orderId)
                    .requiredDate(reqVO.getRequiredDate())
                    .projectNo(projectNo)
                    .isEto(Boolean.TRUE.equals(reqVO.getIsEto()))
                    .bomId(reqVO.getBomId())
                    .bizStatus(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus())
                    .remark(remark)
                    .build());
        } else {
            // 整单覆盖：未传的可空字段显式置空（DO 可空字段 updateStrategy=ALWAYS）
            existing.setRequiredDate(reqVO.getRequiredDate());
            existing.setProjectNo(projectNo);
            existing.setIsEto(Boolean.TRUE.equals(reqVO.getIsEto()));
            existing.setBomId(reqVO.getBomId());
            existing.setRemark(remark);
            orderExtMapper.updateById(existing);
        }
        // 4. 保存订单项扩展（整单覆盖：更新/新增传入项，删除未传入的旧扩展）
        Map<Long, ErpExtSaleOrderItemExtDO> existingItemMap = new HashMap<>();
        for (ErpExtSaleOrderItemExtDO itemExt : itemExtMapper.selectListByOrderId(orderId)) {
            existingItemMap.put(itemExt.getOrderItemId(), itemExt);
        }
        for (ErpExtSaleOrderExtSaveReqVO.Item item : reqItems) {
            ErpExtSaleOrderItemExtDO itemExt = existingItemMap.get(item.getOrderItemId());
            if (itemExt == null) {
                itemExtMapper.insert(ErpExtSaleOrderItemExtDO.builder()
                        .orderId(orderId)
                        .orderItemId(item.getOrderItemId())
                        .promisedDate(item.getPromisedDate())
                        .warehouseId(item.getWarehouseId())
                        .isEto(Boolean.TRUE.equals(item.getIsEto()))
                        .bomId(item.getBomId())
                        .build());
            } else {
                existingItemMap.remove(item.getOrderItemId());
                itemExt.setOrderId(orderId);
                itemExt.setPromisedDate(item.getPromisedDate());
                itemExt.setWarehouseId(item.getWarehouseId());
                itemExt.setIsEto(Boolean.TRUE.equals(item.getIsEto()));
                itemExt.setBomId(item.getBomId());
                itemExtMapper.updateById(itemExt);
            }
        }
        for (ErpExtSaleOrderItemExtDO removed : existingItemMap.values()) {
            itemExtMapper.deleteById(removed.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeSaleOrder(Long orderId, Long operatorId, String reason) {
        if (operatorId == null) {
            throw exception(APPROVAL_OPERATOR_REQUIRED);
        }
        ErpSaleOrderDO order = getSaleOrderOrThrow(orderId);
        ErpExtSaleOrderExtDO ext = lockOrCreateOrderExt(orderId);
        if (!ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus().equals(ext.getBizStatus())) {
            throw exception(SALE_ORDER_EXT_STATUS_INVALID);
        }
        if (!ErpAuditStatus.APPROVE.getStatus().equals(order.getStatus())) {
            throw exception(SALE_ORDER_EXT_STATUS_INVALID);
        }
        String normalizedReason = normalizeReason(reason);
        ext.setBizStatus(ErpExtSaleOrderBizStatusEnum.CLOSED.getStatus());
        ext.setStatusChangeTime(LocalDateTime.now());
        ext.setStatusChangeReason(normalizedReason);
        orderExtMapper.updateById(ext);
        // 未执行部分不再执行：释放全部有效占用（幂等）
        stockReserveService.release(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelSaleOrder(Long orderId, Long operatorId, String reason) {
        if (operatorId == null) {
            throw exception(APPROVAL_OPERATOR_REQUIRED);
        }
        ErpSaleOrderDO order = getSaleOrderOrThrow(orderId);
        ErpExtSaleOrderExtDO ext = lockOrCreateOrderExt(orderId);
        if (!ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus().equals(ext.getBizStatus())) {
            throw exception(SALE_ORDER_EXT_STATUS_INVALID);
        }
        // 已有出库或退货记录不能取消（只能关闭未执行部分）
        if (hasExecution(order)) {
            throw exception(SALE_ORDER_EXT_CANCEL_HAS_EXECUTION);
        }
        String normalizedReason = normalizeReason(reason);
        ext.setBizStatus(ErpExtSaleOrderBizStatusEnum.CANCELLED.getStatus());
        ext.setStatusChangeTime(LocalDateTime.now());
        ext.setStatusChangeReason(normalizedReason);
        orderExtMapper.updateById(ext);
        stockReserveService.release(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), orderId);
    }

    @Override
    public ErpExtSaleOrderTrackingRespVO getTracking(Long orderId) {
        ErpSaleOrderDO order = getSaleOrderOrThrow(orderId);
        ErpExtSaleOrderExtDO ext = orderExtMapper.selectByOrderId(orderId);
        int bizStatus = ext != null && ext.getBizStatus() != null
                ? ext.getBizStatus() : ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus();
        Map<Long, ErpExtSaleOrderItemExtDO> itemExtMap = new HashMap<>();
        for (ErpExtSaleOrderItemExtDO itemExt : itemExtMapper.selectListByOrderId(orderId)) {
            itemExtMap.put(itemExt.getOrderItemId(), itemExt);
        }
        Map<Long, BigDecimal> reservedMap = new HashMap<>();
        List<ErpExtStockReserveDO> reserves = stockReserveService.getActiveReserveList(
                ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), orderId);
        if (reserves != null) {
            for (ErpExtStockReserveDO reserve : reserves) {
                reservedMap.merge(reserve.getBizItemId(), nvl(reserve.getCount()), BigDecimal::add);
            }
        }
        ErpExtSaleOrderTrackingRespVO resp = new ErpExtSaleOrderTrackingRespVO();
        resp.setOrderId(order.getId());
        resp.setOrderNo(order.getNo());
        resp.setCustomerId(order.getCustomerId());
        resp.setOrderStatus(order.getStatus());
        resp.setBizStatus(bizStatus);
        resp.setIsEto(ext != null && Boolean.TRUE.equals(ext.getIsEto()));
        resp.setTotalCount(nvl(order.getTotalCount()));
        resp.setTotalPrice(nvl(order.getTotalPrice()));
        resp.setOutCount(nvl(order.getOutCount()));
        resp.setReturnCount(nvl(order.getReturnCount()));
        if (ext != null) {
            resp.setRequiredDate(ext.getRequiredDate());
            resp.setProjectNo(ext.getProjectNo());
            resp.setBomId(ext.getBomId());
            resp.setStatusChangeTime(ext.getStatusChangeTime());
            resp.setStatusChangeReason(ext.getStatusChangeReason());
        }
        List<ErpSaleOrderItemDO> orderItems = saleOrderService.getSaleOrderItemListByOrderId(orderId);
        List<ErpExtSaleOrderTrackingRespVO.Item> items = new ArrayList<>();
        if (orderItems != null) {
            LocalDate today = LocalDate.now();
            for (ErpSaleOrderItemDO orderItem : orderItems) {
                ErpExtSaleOrderItemExtDO itemExt = itemExtMap.get(orderItem.getId());
                ErpExtSaleOrderTrackingRespVO.Item item = new ErpExtSaleOrderTrackingRespVO.Item();
                item.setOrderItemId(orderItem.getId());
                item.setProductId(orderItem.getProductId());
                BigDecimal count = nvl(orderItem.getCount());
                BigDecimal outCount = nvl(orderItem.getOutCount());
                BigDecimal returnCount = nvl(orderItem.getReturnCount());
                BigDecimal unshipped = count.subtract(outCount).add(returnCount).max(ZERO);
                item.setCount(count);
                item.setOutCount(outCount);
                item.setReturnCount(returnCount);
                item.setUnshippedCount(unshipped);
                item.setReservedCount(reservedMap.getOrDefault(orderItem.getId(), ZERO));
                LocalDate promisedDate = itemExt != null ? itemExt.getPromisedDate() : null;
                if (promisedDate == null && ext != null) {
                    promisedDate = ext.getRequiredDate();
                }
                item.setPromisedDate(promisedDate);
                Long warehouseId = itemExt != null ? itemExt.getWarehouseId() : null;
                if (warehouseId == null && orderItem.getProductId() != null) {
                    ErpExtProductDO productExt = productExtService.getProductExt(orderItem.getProductId());
                    warehouseId = productExt != null ? productExt.getDefaultWarehouseId() : null;
                }
                item.setWarehouseId(warehouseId);
                long overdueDays = 0;
                if (bizStatus == ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus()
                        && unshipped.compareTo(ZERO) > 0 && promisedDate != null && today.isAfter(promisedDate)) {
                    overdueDays = ChronoUnit.DAYS.between(promisedDate, today);
                }
                item.setOverdueDays(overdueDays);
                boolean itemEto = itemExt != null && Boolean.TRUE.equals(itemExt.getIsEto());
                item.setIsEto(itemEto || (ext != null && Boolean.TRUE.equals(ext.getIsEto())));
                Long bomId = itemExt != null ? itemExt.getBomId() : null;
                item.setBomId(bomId != null ? bomId : (ext != null ? ext.getBomId() : null));
                items.add(item);
            }
        }
        resp.setItems(items);
        return resp;
    }

    // ========== 内部方法 ==========

    private ErpSaleOrderDO getSaleOrderOrThrow(Long orderId) {
        ErpSaleOrderDO order = orderId == null ? null : saleOrderService.getSaleOrder(orderId);
        if (order == null) {
            throw exception(SALE_ORDER_EXT_ORDER_NOT_EXISTS);
        }
        return order;
    }

    /** 锁定订单扩展行；不存在则创建（并发插入冲突时回读锁定） */
    private ErpExtSaleOrderExtDO lockOrCreateOrderExt(Long orderId) {
        ErpExtSaleOrderExtDO ext = orderExtMapper.selectByOrderIdForUpdate(orderId);
        if (ext != null) {
            return ext;
        }
        ErpExtSaleOrderExtDO created = ErpExtSaleOrderExtDO.builder()
                .orderId(orderId)
                .isEto(false)
                .bizStatus(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus())
                .build();
        try {
            orderExtMapper.insert(created);
            return created;
        } catch (DuplicateKeyException e) {
            ErpExtSaleOrderExtDO locked = orderExtMapper.selectByOrderIdForUpdate(orderId);
            return locked != null ? locked : created;
        }
    }

    private boolean hasExecution(ErpSaleOrderDO order) {
        if (positive(order.getOutCount()) || positive(order.getReturnCount())) {
            return true;
        }
        List<ErpSaleOrderItemDO> items = saleOrderService.getSaleOrderItemListByOrderId(order.getId());
        if (items != null) {
            for (ErpSaleOrderItemDO item : items) {
                if (positive(item.getOutCount()) || positive(item.getReturnCount())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String normalizeReason(String reason) {
        String normalized = normalize(reason);
        if (normalized != null && normalized.length() > 500) {
            throw exception(SALE_ORDER_EXT_REASON_TOO_LONG);
        }
        return normalized;
    }

    private static BigDecimal nvl(BigDecimal value) {
        return value != null ? value : ZERO;
    }

    private static boolean positive(BigDecimal value) {
        return value != null && value.compareTo(ZERO) > 0;
    }

}
