package cn.iocoder.yudao.module.erpext.service.common;

import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseOrderItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.purchase.ErpPurchaseOrderItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.purchase.ErpPurchaseOrderMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleOrderItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleOrderMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单执行数量字段修复 Service 实现类
 */
@Service
@Validated
public class ErpExtOrderCounterRepairServiceImpl implements ErpExtOrderCounterRepairService {

    @Resource
    private ErpSaleOrderMapper saleOrderMapper;
    @Resource
    private ErpSaleOrderItemMapper saleOrderItemMapper;
    @Resource
    private ErpPurchaseOrderMapper purchaseOrderMapper;
    @Resource
    private ErpPurchaseOrderItemMapper purchaseOrderItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void repairSaleOrderCounters(Long orderId) {
        ErpSaleOrderDO order = saleOrderMapper.selectById(orderId);
        if (order == null) {
            return;
        }
        ErpSaleOrderDO headerUpdate = new ErpSaleOrderDO();
        headerUpdate.setId(orderId);
        boolean updateHeader = false;
        if (order.getOutCount() == null) {
            headerUpdate.setOutCount(BigDecimal.ZERO);
            updateHeader = true;
        }
        if (order.getReturnCount() == null) {
            headerUpdate.setReturnCount(BigDecimal.ZERO);
            updateHeader = true;
        }
        if (updateHeader) {
            saleOrderMapper.updateById(headerUpdate);
        }
        List<ErpSaleOrderItemDO> items = saleOrderItemMapper.selectListByOrderId(orderId);
        for (ErpSaleOrderItemDO item : items) {
            if (item.getOutCount() != null && item.getReturnCount() != null) {
                continue;
            }
            ErpSaleOrderItemDO itemUpdate = new ErpSaleOrderItemDO();
            itemUpdate.setId(item.getId());
            if (item.getOutCount() == null) {
                itemUpdate.setOutCount(BigDecimal.ZERO);
            }
            if (item.getReturnCount() == null) {
                itemUpdate.setReturnCount(BigDecimal.ZERO);
            }
            saleOrderItemMapper.updateById(itemUpdate);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void repairPurchaseOrderCounters(Long orderId) {
        ErpPurchaseOrderDO order = purchaseOrderMapper.selectById(orderId);
        if (order == null) {
            return;
        }
        ErpPurchaseOrderDO headerUpdate = new ErpPurchaseOrderDO();
        headerUpdate.setId(orderId);
        boolean updateHeader = false;
        if (order.getInCount() == null) {
            headerUpdate.setInCount(BigDecimal.ZERO);
            updateHeader = true;
        }
        if (order.getReturnCount() == null) {
            headerUpdate.setReturnCount(BigDecimal.ZERO);
            updateHeader = true;
        }
        if (updateHeader) {
            purchaseOrderMapper.updateById(headerUpdate);
        }
        List<ErpPurchaseOrderItemDO> items = purchaseOrderItemMapper.selectListByOrderId(orderId);
        for (ErpPurchaseOrderItemDO item : items) {
            if (item.getInCount() != null && item.getReturnCount() != null) {
                continue;
            }
            ErpPurchaseOrderItemDO itemUpdate = new ErpPurchaseOrderItemDO();
            itemUpdate.setId(item.getId());
            if (item.getInCount() == null) {
                itemUpdate.setInCount(BigDecimal.ZERO);
            }
            if (item.getReturnCount() == null) {
                itemUpdate.setReturnCount(BigDecimal.ZERO);
            }
            purchaseOrderItemMapper.updateById(itemUpdate);
        }
    }

}
