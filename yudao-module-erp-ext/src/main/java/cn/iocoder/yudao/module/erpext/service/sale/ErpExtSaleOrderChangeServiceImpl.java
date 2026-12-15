package cn.iocoder.yudao.module.erpext.service.sale;

import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleOrderMapper;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderChangeReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderChangeDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderItemExtDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.sale.ErpExtSaleOrderChangeMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtMaterialTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtSaleOrderBizStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.service.product.ErpExtProductService;
import cn.iocoder.yudao.module.erpext.service.stock.ErpExtStockReserveService;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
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
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_BELOW_SHIPPED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_ITEM_EMPTY;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_REASON_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_REASON_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_SHIPPED_ITEM_CHANGED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ITEM_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ITEM_NOT_IN_ORDER;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_STATUS_INVALID;

/**
 * 销售订单变更 Service 实现类
 */
@Service
@Validated
public class ErpExtSaleOrderChangeServiceImpl implements ErpExtSaleOrderChangeService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    @Resource
    private ErpExtSaleOrderChangeMapper changeMapper;

    @Resource
    private ErpSaleOrderService saleOrderService;

    @Resource
    private ErpSaleOrderMapper saleOrderMapper;

    @Resource
    private ErpExtSaleOrderExtService saleOrderExtService;

    @Resource
    private ErpExtProductService productExtService;

    @Resource
    private ErpExtStockReserveService stockReserveService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeSaleOrder(ErpExtSaleOrderChangeReqVO reqVO, Long operatorId) {
        if (operatorId == null) {
            throw exception(APPROVAL_OPERATOR_REQUIRED);
        }
        Long orderId = reqVO.getId();
        ErpSaleOrderDO order = orderId == null ? null : saleOrderService.getSaleOrder(orderId);
        if (order == null) {
            throw exception(SALE_ORDER_EXT_ORDER_NOT_EXISTS);
        }
        if (!ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus().equals(saleOrderExtService.getBizStatus(orderId))) {
            throw exception(SALE_ORDER_EXT_STATUS_INVALID);
        }
        boolean approved = ErpAuditStatus.APPROVE.getStatus().equals(order.getStatus());
        if (!approved && !ErpAuditStatus.PROCESS.getStatus().equals(order.getStatus())) {
            throw exception(SALE_ORDER_EXT_STATUS_INVALID);
        }
        String reason = normalize(reqVO.getChangeReason());
        if (reason == null) {
            throw exception(SALE_ORDER_EXT_CHANGE_REASON_REQUIRED);
        }
        if (reason.length() > 500) {
            throw exception(SALE_ORDER_EXT_CHANGE_REASON_TOO_LONG);
        }
        if (reqVO.getItems() == null || reqVO.getItems().isEmpty()) {
            throw exception(SALE_ORDER_EXT_CHANGE_ITEM_EMPTY);
        }

        // 1. 校验变更后明细：归属、重复、已出库净数量保护
        List<ErpSaleOrderItemDO> oldItems = saleOrderService.getSaleOrderItemListByOrderId(orderId);
        Map<Long, ErpSaleOrderItemDO> oldMap = new HashMap<>();
        if (oldItems != null) {
            for (ErpSaleOrderItemDO oldItem : oldItems) {
                oldMap.put(oldItem.getId(), oldItem);
            }
        }
        Set<Long> newIds = new HashSet<>();
        for (ErpExtSaleOrderChangeReqVO.Item newItem : reqVO.getItems()) {
            if (newItem.getId() == null) {
                continue;
            }
            ErpSaleOrderItemDO oldItem = oldMap.get(newItem.getId());
            if (oldItem == null) {
                throw exception(SALE_ORDER_EXT_ITEM_NOT_IN_ORDER, newItem.getId());
            }
            if (!newIds.add(newItem.getId())) {
                throw exception(SALE_ORDER_EXT_ITEM_DUPLICATE, newItem.getId());
            }
            BigDecimal netShipped = netShipped(oldItem);
            if (netShipped.compareTo(ZERO) > 0) {
                if (!Objects.equals(oldItem.getProductId(), newItem.getProductId())) {
                    throw exception(SALE_ORDER_EXT_CHANGE_SHIPPED_ITEM_CHANGED, newItem.getId());
                }
                if (newItem.getCount() == null || newItem.getCount().compareTo(netShipped) < 0) {
                    throw exception(SALE_ORDER_EXT_CHANGE_BELOW_SHIPPED, newItem.getId(), netShipped);
                }
            }
        }
        for (ErpSaleOrderItemDO oldItem : oldMap.values()) {
            if (netShipped(oldItem).compareTo(ZERO) > 0 && !newIds.contains(oldItem.getId())) {
                throw exception(SALE_ORDER_EXT_CHANGE_SHIPPED_ITEM_CHANGED, oldItem.getId());
            }
        }

        // 2. 变更前快照
        String beforeSnapshot = buildSnapshot(order, oldItems);

        // 3. 调用上游整单更新（上游 updateSaleOrder 只允许未审核单据；
        //    已审核订单临时把状态置为未审核调用上游更新，成功后立刻恢复已审核，同一事务内完成）
        ErpSaleOrderSaveReqVO saveReq = toSaveReq(reqVO);
        if (approved) {
            updateStatus(orderId, ErpAuditStatus.PROCESS.getStatus());
        }
        saleOrderService.updateSaleOrder(saveReq);
        if (approved) {
            updateStatus(orderId, ErpAuditStatus.APPROVE.getStatus());
            // 按变更后的未发数量重算库存占用
            reReserve(order);
        }

        // 4. 变更后快照 + 变更记录（版本号递增）
        ErpSaleOrderDO latestOrder = saleOrderService.getSaleOrder(orderId);
        List<ErpSaleOrderItemDO> latestItems = saleOrderService.getSaleOrderItemListByOrderId(orderId);
        String afterSnapshot = buildSnapshot(latestOrder != null ? latestOrder : order,
                latestItems != null ? latestItems : oldItems);
        insertChangeRecord(orderId, reason, beforeSnapshot, afterSnapshot);
    }

    @Override
    public List<ErpExtSaleOrderChangeDO> getChangeList(Long orderId) {
        if (orderId == null) {
            return List.of();
        }
        return changeMapper.selectListByOrderId(orderId);
    }

    private void updateStatus(Long orderId, Integer status) {
        ErpSaleOrderDO update = new ErpSaleOrderDO();
        update.setId(orderId);
        update.setStatus(status);
        saleOrderMapper.updateById(update);
    }

    /**
     * 已审核订单变更后重算占用：先释放订单全部有效占用，再按每行未发数量（订单数量 − 已出库净数量）重新占用。
     */
    private void reReserve(ErpSaleOrderDO order) {
        Long orderId = order.getId();
        stockReserveService.release(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), orderId);
        List<ErpSaleOrderItemDO> items = saleOrderService.getSaleOrderItemListByOrderId(orderId);
        if (items == null) {
            return;
        }
        Map<Long, ErpExtSaleOrderItemExtDO> itemExtMap = new HashMap<>();
        for (ErpExtSaleOrderItemExtDO itemExt : saleOrderExtService.getItemExtList(orderId)) {
            itemExtMap.put(itemExt.getOrderItemId(), itemExt);
        }
        for (ErpSaleOrderItemDO item : items) {
            if (item.getProductId() == null || item.getCount() == null) {
                continue;
            }
            BigDecimal remain = item.getCount().subtract(netShipped(item));
            if (remain.compareTo(ZERO) <= 0) {
                continue;
            }
            ErpExtSaleOrderItemExtDO itemExt = itemExtMap.get(item.getId());
            Long warehouseId = itemExt != null ? itemExt.getWarehouseId() : null;
            ErpExtProductDO productExt = productExtService.getProductExt(item.getProductId());
            if (productExt != null && ErpExtMaterialTypeEnum.VIRTUAL.getType().equals(productExt.getMaterialType())) {
                continue;
            }
            if (warehouseId == null && productExt != null) {
                warehouseId = productExt.getDefaultWarehouseId();
            }
            if (warehouseId == null) {
                continue;
            }
            stockReserveService.reserve(item.getProductId(), warehouseId,
                    ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), orderId, item.getId(),
                    order.getNo(), remain);
        }
    }

    private void insertChangeRecord(Long orderId, String reason, String beforeSnapshot, String afterSnapshot) {
        for (int attempt = 0; attempt < 2; attempt++) {
            int versionNo = changeMapper.selectListByOrderId(orderId).size() + 1;
            try {
                changeMapper.insert(ErpExtSaleOrderChangeDO.builder()
                        .orderId(orderId)
                        .versionNo(versionNo)
                        .changeReason(reason)
                        .beforeSnapshot(beforeSnapshot)
                        .afterSnapshot(afterSnapshot)
                        .build());
                return;
            } catch (DuplicateKeyException e) {
                if (attempt == 1) {
                    throw e;
                }
            }
        }
    }

    private ErpSaleOrderSaveReqVO toSaveReq(ErpExtSaleOrderChangeReqVO reqVO) {
        ErpSaleOrderSaveReqVO saveReq = new ErpSaleOrderSaveReqVO();
        saveReq.setId(reqVO.getId());
        saveReq.setCustomerId(reqVO.getCustomerId());
        saveReq.setOrderTime(reqVO.getOrderTime());
        saveReq.setSaleUserId(reqVO.getSaleUserId());
        saveReq.setAccountId(reqVO.getAccountId());
        saveReq.setDiscountPercent(reqVO.getDiscountPercent());
        saveReq.setDepositPrice(reqVO.getDepositPrice());
        saveReq.setFileUrl(reqVO.getFileUrl());
        saveReq.setRemark(reqVO.getRemark());
        List<ErpSaleOrderSaveReqVO.Item> items = new ArrayList<>();
        for (ErpExtSaleOrderChangeReqVO.Item reqItem : reqVO.getItems()) {
            ErpSaleOrderSaveReqVO.Item item = new ErpSaleOrderSaveReqVO.Item();
            item.setId(reqItem.getId());
            item.setProductId(reqItem.getProductId());
            item.setProductUnitId(reqItem.getProductUnitId());
            item.setProductPrice(reqItem.getProductPrice());
            item.setCount(reqItem.getCount());
            item.setTaxPercent(reqItem.getTaxPercent());
            item.setRemark(reqItem.getRemark());
            items.add(item);
        }
        saveReq.setItems(items);
        return saveReq;
    }

    private static String buildSnapshot(ErpSaleOrderDO order, List<ErpSaleOrderItemDO> items) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", order.getId());
        map.put("no", order.getNo());
        map.put("customerId", order.getCustomerId());
        map.put("accountId", order.getAccountId());
        map.put("saleUserId", order.getSaleUserId());
        map.put("orderTime", order.getOrderTime() != null ? order.getOrderTime().toString() : null);
        map.put("discountPercent", order.getDiscountPercent());
        map.put("depositPrice", order.getDepositPrice());
        map.put("remark", order.getRemark());
        map.put("totalCount", order.getTotalCount());
        map.put("totalPrice", order.getTotalPrice());
        map.put("totalProductPrice", order.getTotalProductPrice());
        map.put("totalTaxPrice", order.getTotalTaxPrice());
        List<Map<String, Object>> itemList = new ArrayList<>();
        if (items != null) {
            for (ErpSaleOrderItemDO item : items) {
                Map<String, Object> im = new LinkedHashMap<>();
                im.put("id", item.getId());
                im.put("productId", item.getProductId());
                im.put("productUnitId", item.getProductUnitId());
                im.put("productPrice", item.getProductPrice());
                im.put("count", item.getCount());
                im.put("totalPrice", item.getTotalPrice());
                im.put("taxPercent", item.getTaxPercent());
                im.put("taxPrice", item.getTaxPrice());
                im.put("remark", item.getRemark());
                im.put("outCount", item.getOutCount());
                im.put("returnCount", item.getReturnCount());
                itemList.add(im);
            }
        }
        map.put("items", itemList);
        return JSONUtil.toJsonStr(map);
    }

    private static BigDecimal netShipped(ErpSaleOrderItemDO item) {
        BigDecimal out = item.getOutCount() != null ? item.getOutCount() : ZERO;
        BigDecimal ret = item.getReturnCount() != null ? item.getReturnCount() : ZERO;
        return out.subtract(ret).max(ZERO);
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

}
