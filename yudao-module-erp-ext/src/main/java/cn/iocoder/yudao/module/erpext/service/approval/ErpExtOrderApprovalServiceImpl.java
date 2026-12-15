package cn.iocoder.yudao.module.erpext.service.approval;

import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderItemDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseOrderService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import cn.iocoder.yudao.module.erpext.controller.admin.approval.vo.ErpExtApprovalSubmitRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.approval.ErpExtApprovalDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderItemExtDO;
import cn.iocoder.yudao.module.erpext.enums.ErpExtApprovalBizTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtApprovalStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtMaterialTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtSaleOrderBizStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.service.common.ErpExtOrderCounterRepairService;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtApprovalThresholdService;
import cn.iocoder.yudao.module.erpext.service.product.ErpExtProductService;
import cn.iocoder.yudao.module.erpext.service.sale.ErpExtSaleOrderExtService;
import cn.iocoder.yudao.module.erpext.service.stock.ErpExtStockReserveService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_NOT_SUBMITTER;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_ORDER_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_PURCHASE_ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_SALE_ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_SELF_FORBIDDEN;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CLOSED_OR_CANCELLED;

/**
 * 销售/采购订单审批编排 Service 实现类
 */
@Service
@Validated
public class ErpExtOrderApprovalServiceImpl implements ErpExtOrderApprovalService {

    @Resource
    private ErpExtApprovalService approvalService;

    @Resource
    private ErpExtApprovalThresholdService thresholdService;

    @Resource
    private ErpExtProductService productExtService;

    @Resource
    private ErpExtStockReserveService stockReserveService;

    @Resource
    private ErpExtOrderCounterRepairService orderCounterRepairService;

    @Resource
    private ErpExtSaleOrderExtService saleOrderExtService;

    @Resource
    private ErpSaleOrderService saleOrderService;

    @Resource
    private ErpPurchaseOrderService purchaseOrderService;

    // ========== 销售订单 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtApprovalSubmitRespVO submitSaleOrder(Long orderId, Long operatorId) {
        validateOperator(operatorId);
        ErpSaleOrderDO saleOrder = validateSaleOrderForSubmit(orderId);
        boolean needApproval = thresholdService.isSaleOrderAmountNeedApproval(saleOrder.getTotalPrice())
                || thresholdService.isSaleDiscountNeedApproval(saleOrder.getDiscountPercent());
        Long approvalId = approvalService.createPending(ErpExtApprovalBizTypeEnum.SALE_ORDER.getType(),
                orderId, saleOrder.getNo(), operatorId);
        if (needApproval) {
            return ErpExtApprovalSubmitRespVO.builder()
                    .approvalId(approvalId)
                    .status(ErpExtApprovalStatusEnum.PENDING.getStatus())
                    .needApproval(true)
                    .build();
        }
        // 阈值内自动通过：审批记录 + 上游审核 + 占用库存在同一事务完成
        approvalService.markAutoApproved(approvalId);
        approveSaleOrderInternal(saleOrder);
        return ErpExtApprovalSubmitRespVO.builder()
                .approvalId(approvalId)
                .status(ErpExtApprovalStatusEnum.APPROVED.getStatus())
                .needApproval(false)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveSaleOrder(Long orderId, Long approverId) {
        validateOperator(approverId);
        ErpSaleOrderDO saleOrder = getSaleOrderOrThrow(orderId);
        ErpExtApprovalDO pending = approvalService.getPendingForUpdate(
                ErpExtApprovalBizTypeEnum.SALE_ORDER.getType(), orderId);
        if (Objects.equals(pending.getSubmitterId(), approverId)) {
            throw exception(APPROVAL_SELF_FORBIDDEN);
        }
        validateOrderStatusForApprove(saleOrder.getStatus());
        validateSaleOrderNotClosed(orderId);
        approvalService.markApproved(pending.getId(), approverId);
        approveSaleOrderInternal(saleOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectSaleOrder(Long orderId, Long approverId, String reason) {
        validateOperator(approverId);
        getSaleOrderOrThrow(orderId);
        ErpExtApprovalDO pending = approvalService.getPendingForUpdate(
                ErpExtApprovalBizTypeEnum.SALE_ORDER.getType(), orderId);
        approvalService.markRejected(pending.getId(), approverId, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawSaleOrder(Long orderId, Long operatorId) {
        validateOperator(operatorId);
        getSaleOrderOrThrow(orderId);
        ErpExtApprovalDO pending = approvalService.getPendingForUpdate(
                ErpExtApprovalBizTypeEnum.SALE_ORDER.getType(), orderId);
        if (!Objects.equals(pending.getSubmitterId(), operatorId)) {
            throw exception(APPROVAL_NOT_SUBMITTER);
        }
        approvalService.markWithdrawn(pending.getId());
    }

    private ErpSaleOrderDO validateSaleOrderForSubmit(Long orderId) {
        ErpSaleOrderDO saleOrder = getSaleOrderOrThrow(orderId);
        if (!ErpAuditStatus.PROCESS.getStatus().equals(saleOrder.getStatus())) {
            throw exception(APPROVAL_ORDER_STATUS_INVALID);
        }
        validateSaleOrderNotClosed(orderId);
        return saleOrder;
    }

    private void validateSaleOrderNotClosed(Long orderId) {
        if (!ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus().equals(saleOrderExtService.getBizStatus(orderId))) {
            throw exception(SALE_ORDER_EXT_CLOSED_OR_CANCELLED);
        }
    }

    private ErpSaleOrderDO getSaleOrderOrThrow(Long orderId) {
        ErpSaleOrderDO saleOrder = orderId == null ? null : saleOrderService.getSaleOrder(orderId);
        if (saleOrder == null) {
            throw exception(APPROVAL_SALE_ORDER_NOT_EXISTS);
        }
        return saleOrder;
    }

    /**
     * 上游审核销售订单 + 按物料扩展默认仓库占用库存。
     * 占用数量不超过当前可用量（可能为 0），不阻断订单审核；无默认仓库/虚拟件的行不占用。
     */
    private void approveSaleOrderInternal(ErpSaleOrderDO saleOrder) {
        // 绕过上游缺陷：先补齐 out_count/return_count 的 NULL，否则后续创建出库单/退货单时上游 NPE
        orderCounterRepairService.repairSaleOrderCounters(saleOrder.getId());
        erpSaleOrderServiceUpdateStatus(saleOrder.getId());
        List<ErpSaleOrderItemDO> items = saleOrderService.getSaleOrderItemListByOrderId(saleOrder.getId());
        if (items == null) {
            return;
        }
        // 订单行扩展指定的发货仓库优先于物料扩展默认仓库（FR-SD-01/FR-INV-10）
        Map<Long, ErpExtSaleOrderItemExtDO> itemExtMap = new HashMap<>();
        List<ErpExtSaleOrderItemExtDO> itemExtList = saleOrderExtService.getItemExtList(saleOrder.getId());
        if (itemExtList != null) {
            for (ErpExtSaleOrderItemExtDO itemExt : itemExtList) {
                itemExtMap.put(itemExt.getOrderItemId(), itemExt);
            }
        }
        for (ErpSaleOrderItemDO item : items) {
            if (item.getProductId() == null || item.getCount() == null
                    || item.getCount().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            ErpExtProductDO ext = productExtService.getProductExt(item.getProductId());
            if (ext != null && ErpExtMaterialTypeEnum.VIRTUAL.getType().equals(ext.getMaterialType())) {
                continue;
            }
            ErpExtSaleOrderItemExtDO itemExt = itemExtMap.get(item.getId());
            Long warehouseId = itemExt != null ? itemExt.getWarehouseId() : null;
            if (warehouseId == null && ext != null) {
                warehouseId = ext.getDefaultWarehouseId();
            }
            if (warehouseId == null) {
                continue;
            }
            stockReserveService.reserve(item.getProductId(), warehouseId,
                    ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(),
                    saleOrder.getId(), item.getId(), saleOrder.getNo(), item.getCount());
        }
    }

    private void erpSaleOrderServiceUpdateStatus(Long orderId) {
        saleOrderService.updateSaleOrderStatus(orderId, ErpAuditStatus.APPROVE.getStatus());
    }

    // ========== 采购订单 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtApprovalSubmitRespVO submitPurchaseOrder(Long orderId, Long operatorId) {
        validateOperator(operatorId);
        ErpPurchaseOrderDO purchaseOrder = validatePurchaseOrderForSubmit(orderId);
        boolean needApproval = thresholdService.isPurchaseOrderAmountNeedApproval(purchaseOrder.getTotalPrice());
        Long approvalId = approvalService.createPending(ErpExtApprovalBizTypeEnum.PURCHASE_ORDER.getType(),
                orderId, purchaseOrder.getNo(), operatorId);
        if (needApproval) {
            return ErpExtApprovalSubmitRespVO.builder()
                    .approvalId(approvalId)
                    .status(ErpExtApprovalStatusEnum.PENDING.getStatus())
                    .needApproval(true)
                    .build();
        }
        approvalService.markAutoApproved(approvalId);
        orderCounterRepairService.repairPurchaseOrderCounters(orderId);
        purchaseOrderService.updatePurchaseOrderStatus(orderId, ErpAuditStatus.APPROVE.getStatus());
        return ErpExtApprovalSubmitRespVO.builder()
                .approvalId(approvalId)
                .status(ErpExtApprovalStatusEnum.APPROVED.getStatus())
                .needApproval(false)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvePurchaseOrder(Long orderId, Long approverId) {
        validateOperator(approverId);
        ErpPurchaseOrderDO purchaseOrder = getPurchaseOrderOrThrow(orderId);
        ErpExtApprovalDO pending = approvalService.getPendingForUpdate(
                ErpExtApprovalBizTypeEnum.PURCHASE_ORDER.getType(), orderId);
        if (Objects.equals(pending.getSubmitterId(), approverId)) {
            throw exception(APPROVAL_SELF_FORBIDDEN);
        }
        validateOrderStatusForApprove(purchaseOrder.getStatus());
        approvalService.markApproved(pending.getId(), approverId);
        orderCounterRepairService.repairPurchaseOrderCounters(orderId);
        purchaseOrderService.updatePurchaseOrderStatus(orderId, ErpAuditStatus.APPROVE.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectPurchaseOrder(Long orderId, Long approverId, String reason) {
        validateOperator(approverId);
        getPurchaseOrderOrThrow(orderId);
        ErpExtApprovalDO pending = approvalService.getPendingForUpdate(
                ErpExtApprovalBizTypeEnum.PURCHASE_ORDER.getType(), orderId);
        approvalService.markRejected(pending.getId(), approverId, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawPurchaseOrder(Long orderId, Long operatorId) {
        validateOperator(operatorId);
        getPurchaseOrderOrThrow(orderId);
        ErpExtApprovalDO pending = approvalService.getPendingForUpdate(
                ErpExtApprovalBizTypeEnum.PURCHASE_ORDER.getType(), orderId);
        if (!Objects.equals(pending.getSubmitterId(), operatorId)) {
            throw exception(APPROVAL_NOT_SUBMITTER);
        }
        approvalService.markWithdrawn(pending.getId());
    }

    private ErpPurchaseOrderDO validatePurchaseOrderForSubmit(Long orderId) {
        ErpPurchaseOrderDO purchaseOrder = getPurchaseOrderOrThrow(orderId);
        if (!ErpAuditStatus.PROCESS.getStatus().equals(purchaseOrder.getStatus())) {
            throw exception(APPROVAL_ORDER_STATUS_INVALID);
        }
        return purchaseOrder;
    }

    private ErpPurchaseOrderDO getPurchaseOrderOrThrow(Long orderId) {
        ErpPurchaseOrderDO purchaseOrder = orderId == null ? null
                : purchaseOrderService.getPurchaseOrder(orderId);
        if (purchaseOrder == null) {
            throw exception(APPROVAL_PURCHASE_ORDER_NOT_EXISTS);
        }
        return purchaseOrder;
    }

    // ========== 通用校验 ==========

    private static void validateOperator(Long operatorId) {
        if (operatorId == null) {
            throw exception(APPROVAL_OPERATOR_REQUIRED);
        }
    }

    private static void validateOrderStatusForApprove(Integer status) {
        if (!ErpAuditStatus.PROCESS.getStatus().equals(status)) {
            throw exception(APPROVAL_ORDER_STATUS_INVALID);
        }
    }

}
