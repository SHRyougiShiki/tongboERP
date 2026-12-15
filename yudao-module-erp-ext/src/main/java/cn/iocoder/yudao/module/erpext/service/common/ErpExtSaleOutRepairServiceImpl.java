package cn.iocoder.yudao.module.erpext.service.common;

import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleOutMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

/**
 * 销售出库单上游可空字段修复 Service 实现类
 */
@Service
@Validated
public class ErpExtSaleOutRepairServiceImpl implements ErpExtSaleOutRepairService {

    @Resource
    private ErpSaleOutMapper saleOutMapper;

    @Override
    public void repairSaleOutReceiptPrice(Long outId) {
        if (outId == null) {
            return;
        }
        ErpSaleOutDO saleOut = saleOutMapper.selectById(outId);
        if (saleOut == null || saleOut.getReceiptPrice() != null) {
            return;
        }
        saleOutMapper.updateById(new ErpSaleOutDO().setId(outId).setReceiptPrice(BigDecimal.ZERO));
    }

}
