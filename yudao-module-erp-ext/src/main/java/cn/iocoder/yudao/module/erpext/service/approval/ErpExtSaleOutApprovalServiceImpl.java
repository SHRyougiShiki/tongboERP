package cn.iocoder.yudao.module.erpext.service.approval;

import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutItemDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOutService;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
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
    }

}
