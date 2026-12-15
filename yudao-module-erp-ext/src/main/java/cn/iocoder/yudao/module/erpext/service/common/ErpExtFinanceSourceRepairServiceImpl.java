package cn.iocoder.yudao.module.erpext.service.common;

import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import cn.iocoder.yudao.module.erp.dal.mysql.purchase.ErpPurchaseInMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.purchase.ErpPurchaseReturnMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleOutMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleReturnMapper;
import cn.iocoder.yudao.module.erp.enums.common.ErpBizTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

/**
 * 财务收付款来源单据可空金额修复 Service 实现类
 */
@Service
@Validated
public class ErpExtFinanceSourceRepairServiceImpl implements ErpExtFinanceSourceRepairService {

    @Resource
    private ErpSaleOutMapper saleOutMapper;
    @Resource
    private ErpSaleReturnMapper saleReturnMapper;
    @Resource
    private ErpPurchaseInMapper purchaseInMapper;
    @Resource
    private ErpPurchaseReturnMapper purchaseReturnMapper;

    @Override
    public void repairReceiptSource(Integer bizType, Long bizId) {
        if (bizType == null || bizId == null) {
            return;
        }
        if (ErpBizTypeEnum.SALE_OUT.getType().equals(bizType)) {
            ErpSaleOutDO saleOut = saleOutMapper.selectById(bizId);
            if (saleOut != null && saleOut.getReceiptPrice() == null) {
                saleOutMapper.updateById(new ErpSaleOutDO().setId(bizId).setReceiptPrice(BigDecimal.ZERO));
            }
        } else if (ErpBizTypeEnum.SALE_RETURN.getType().equals(bizType)) {
            ErpSaleReturnDO saleReturn = saleReturnMapper.selectById(bizId);
            if (saleReturn != null && saleReturn.getRefundPrice() == null) {
                saleReturnMapper.updateById(new ErpSaleReturnDO().setId(bizId).setRefundPrice(BigDecimal.ZERO));
            }
        }
    }

    @Override
    public void repairPaymentSource(Integer bizType, Long bizId) {
        if (bizType == null || bizId == null) {
            return;
        }
        if (ErpBizTypeEnum.PURCHASE_IN.getType().equals(bizType)) {
            ErpPurchaseInDO purchaseIn = purchaseInMapper.selectById(bizId);
            if (purchaseIn != null && purchaseIn.getPaymentPrice() == null) {
                purchaseInMapper.updateById(new ErpPurchaseInDO().setId(bizId).setPaymentPrice(BigDecimal.ZERO));
            }
        } else if (ErpBizTypeEnum.PURCHASE_RETURN.getType().equals(bizType)) {
            ErpPurchaseReturnDO purchaseReturn = purchaseReturnMapper.selectById(bizId);
            if (purchaseReturn != null && purchaseReturn.getRefundPrice() == null) {
                purchaseReturnMapper.updateById(new ErpPurchaseReturnDO().setId(bizId).setRefundPrice(BigDecimal.ZERO));
            }
        }
    }

}
