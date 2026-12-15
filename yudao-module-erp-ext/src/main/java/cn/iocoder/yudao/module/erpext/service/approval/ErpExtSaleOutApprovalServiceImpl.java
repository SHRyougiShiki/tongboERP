package cn.iocoder.yudao.module.erpext.service.approval;

import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutItemDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOutService;
import cn.iocoder.yudao.module.erpext.enums.ErpExtSaleOrderBizStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.service.common.ErpExtSaleOutRepairService;
import cn.iocoder.yudao.module.erpext.service.finance.ErpExtArBillService;
import cn.iocoder.yudao.module.erpext.service.sale.ErpExtSaleOrderExtService;
import cn.iocoder.yudao.module.erpext.service.stock.ErpExtStockReserveService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_OUT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_OUT_SELF_APPROVE_FORBIDDEN;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_OUT_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_OUT_UNAPPROVE_RECEIPT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CLOSED_OR_CANCELLED;

/**
 * 销售出库审核编排 Service 实现类
 */
@Service
@Validated
public class ErpExtSaleOutApprovalServiceImpl implements ErpExtSaleOutApprovalService {

    @Resource
    private ErpSaleOutService saleOutService;

    @Resource
    private ErpExtStockReserveService stockReserveService;

    @Resource
    private ErpExtSaleOrderExtService saleOrderExtService;

    @Resource
    private ErpExtSaleOutRepairService saleOutRepairService;

    @Resource
    private ErpExtArBillService arBillService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveSaleOut(Long outId, Long operatorId) {
        if (operatorId == null) {
            throw exception(APPROVAL_OPERATOR_REQUIRED);
        }
        ErpSaleOutDO saleOut = outId == null ? null : saleOutService.getSaleOut(outId);
        if (saleOut == null) {
            throw exception(SALE_OUT_NOT_EXISTS);
        }
        if (!ErpAuditStatus.PROCESS.getStatus().equals(saleOut.getStatus())) {
            throw exception(SALE_OUT_STATUS_INVALID);
        }
        // 已关闭/已取消的销售订单不能继续出库（FR-SD-06）
        if (saleOut.getOrderId() != null && !ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus().equals(
                saleOrderExtService.getBizStatus(saleOut.getOrderId()))) {
            throw exception(SALE_ORDER_EXT_CLOSED_OR_CANCELLED);
        }
        // BR-05：单据创建人不能审核本人创建的单据
        if (saleOut.getCreator() != null && Objects.equals(saleOut.getCreator(), String.valueOf(operatorId))) {
            throw exception(SALE_OUT_SELF_APPROVE_FORBIDDEN);
        }

        // 1. 先核销销售订单占用（尽力而为：无占用/占用不足不阻断出库；上游库存不足时下方抛异常整体回滚）
        List<ErpSaleOutItemDO> items = saleOutService.getSaleOutItemListByOutId(outId);
        if (items != null) {
            for (ErpSaleOutItemDO item : items) {
                if (item.getOrderItemId() == null || item.getWarehouseId() == null
                        || item.getCount() == null || item.getCount().compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                stockReserveService.consumeUpTo(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(),
                        item.getOrderItemId(), item.getWarehouseId(), item.getCount());
            }
        }
        // 2. 调用上游审核：扣减现存量并写库存流水（ADR-01：唯一库存账本入口）
        saleOutService.updateSaleOutStatus(outId, ErpAuditStatus.APPROVE.getStatus());
        // 3. 按收入确认时点生成应收单（OUT 模式生成；INVOICE 模式跳过，改由销项发票触发）
        arBillService.createBillOnSaleOutApproved(outId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unapproveSaleOut(Long outId, Long operatorId) {
        if (operatorId == null) {
            throw exception(APPROVAL_OPERATOR_REQUIRED);
        }
        ErpSaleOutDO saleOut = outId == null ? null : saleOutService.getSaleOut(outId);
        if (saleOut == null) {
            throw exception(SALE_OUT_NOT_EXISTS);
        }
        if (!ErpAuditStatus.APPROVE.getStatus().equals(saleOut.getStatus())) {
            throw exception(SALE_OUT_STATUS_INVALID);
        }
        // 与上游一致：已收款（核销过）的出库单不能反审核
        if (saleOut.getReceiptPrice() != null && saleOut.getReceiptPrice().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_OUT_UNAPPROVE_RECEIPT_EXISTS);
        }

        // 1. 处理应收单：已登记发票或已核销则拒绝；未核销则作废，重新审核后可重新生成
        arBillService.handleSaleOutUnapprove(outId);

        // 2. 调用上游反审核：恢复现存量并写反向库存流水
        //    上游反审核直接对 receiptPrice 调 compareTo，NULL 会 NPE；先补 0（upstream-patches #2）
        saleOutRepairService.repairSaleOutReceiptPrice(outId);
        saleOutService.updateSaleOutStatus(outId, ErpAuditStatus.PROCESS.getStatus());

        // 3. 所属订单仍正常时，把本次出库数量重新占用（与审核时核销对称）
        Long orderId = saleOut.getOrderId();
        if (orderId == null || !ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus().equals(
                saleOrderExtService.getBizStatus(orderId))) {
            return;
        }
        List<ErpSaleOutItemDO> items = saleOutService.getSaleOutItemListByOutId(outId);
        if (items == null) {
            return;
        }
        for (ErpSaleOutItemDO item : items) {
            if (item.getProductId() == null || item.getOrderItemId() == null || item.getWarehouseId() == null
                    || item.getCount() == null || item.getCount().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            stockReserveService.reserve(item.getProductId(), item.getWarehouseId(),
                    ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), orderId, item.getOrderItemId(),
                    saleOut.getOrderNo(), item.getCount());
        }
    }

}
