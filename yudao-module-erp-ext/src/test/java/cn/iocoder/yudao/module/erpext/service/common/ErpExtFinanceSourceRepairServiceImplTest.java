package cn.iocoder.yudao.module.erpext.service.common;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import cn.iocoder.yudao.module.erp.dal.mysql.purchase.ErpPurchaseInMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.purchase.ErpPurchaseReturnMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleOutMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleReturnMapper;
import cn.iocoder.yudao.module.erp.enums.common.ErpBizTypeEnum;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtFinanceSourceRepairServiceImpl} 的单元测试类
 */
public class ErpExtFinanceSourceRepairServiceImplTest extends BaseMockitoUnitTest {

    @InjectMocks
    private ErpExtFinanceSourceRepairServiceImpl repairService;

    @Mock
    private ErpSaleOutMapper saleOutMapper;
    @Mock
    private ErpSaleReturnMapper saleReturnMapper;
    @Mock
    private ErpPurchaseInMapper purchaseInMapper;
    @Mock
    private ErpPurchaseReturnMapper purchaseReturnMapper;

    @Test
    public void testRepairReceiptSource_saleOut() {
        when(saleOutMapper.selectById(10L)).thenReturn(ErpSaleOutDO.builder().id(10L).build());
        when(saleOutMapper.selectById(11L)).thenReturn(ErpSaleOutDO.builder().id(11L)
                .receiptPrice(new BigDecimal("12.50")).build());

        repairService.repairReceiptSource(ErpBizTypeEnum.SALE_OUT.getType(), 10L);

        ArgumentCaptor<ErpSaleOutDO> captor = ArgumentCaptor.forClass(ErpSaleOutDO.class);
        verify(saleOutMapper).updateById(captor.capture());
        assertEquals(10L, captor.getValue().getId());
        assertEquals(0, BigDecimal.ZERO.compareTo(captor.getValue().getReceiptPrice()));

        // 已有值不动；来源不存在/参数非法忽略
        repairService.repairReceiptSource(ErpBizTypeEnum.SALE_OUT.getType(), 11L);
        repairService.repairReceiptSource(ErpBizTypeEnum.SALE_OUT.getType(), 99L);
        repairService.repairReceiptSource(ErpBizTypeEnum.SALE_OUT.getType(), null);
        repairService.repairReceiptSource(null, 10L);
        repairService.repairReceiptSource(ErpBizTypeEnum.SALE_RETURN.getType(), null);
        verify(saleOutMapper, times(1)).updateById(any(ErpSaleOutDO.class));
    }

    @Test
    public void testRepairReceiptSource_saleReturn() {
        when(saleReturnMapper.selectById(20L)).thenReturn(ErpSaleReturnDO.builder().id(20L).build());
        when(saleReturnMapper.selectById(21L)).thenReturn(ErpSaleReturnDO.builder().id(21L)
                .refundPrice(new BigDecimal("-5.00")).build());

        repairService.repairReceiptSource(ErpBizTypeEnum.SALE_RETURN.getType(), 20L);

        ArgumentCaptor<ErpSaleReturnDO> captor = ArgumentCaptor.forClass(ErpSaleReturnDO.class);
        verify(saleReturnMapper).updateById(captor.capture());
        assertEquals(20L, captor.getValue().getId());
        assertEquals(0, BigDecimal.ZERO.compareTo(captor.getValue().getRefundPrice()));

        repairService.repairReceiptSource(ErpBizTypeEnum.SALE_RETURN.getType(), 21L);
        repairService.repairReceiptSource(ErpBizTypeEnum.SALE_RETURN.getType(), 99L);
        // 采购类型不会影响收款来源
        repairService.repairReceiptSource(ErpBizTypeEnum.PURCHASE_IN.getType(), 20L);
        verify(saleReturnMapper, times(1)).updateById(any(ErpSaleReturnDO.class));
        verifyNoInteractions(purchaseInMapper, purchaseReturnMapper);
    }

    @Test
    public void testRepairPaymentSource_purchaseIn() {
        when(purchaseInMapper.selectById(30L)).thenReturn(ErpPurchaseInDO.builder().id(30L).build());
        when(purchaseInMapper.selectById(31L)).thenReturn(ErpPurchaseInDO.builder().id(31L)
                .paymentPrice(new BigDecimal("100.00")).build());

        repairService.repairPaymentSource(ErpBizTypeEnum.PURCHASE_IN.getType(), 30L);

        ArgumentCaptor<ErpPurchaseInDO> captor = ArgumentCaptor.forClass(ErpPurchaseInDO.class);
        verify(purchaseInMapper).updateById(captor.capture());
        assertEquals(30L, captor.getValue().getId());
        assertEquals(0, BigDecimal.ZERO.compareTo(captor.getValue().getPaymentPrice()));

        repairService.repairPaymentSource(ErpBizTypeEnum.PURCHASE_IN.getType(), 31L);
        repairService.repairPaymentSource(ErpBizTypeEnum.PURCHASE_IN.getType(), 99L);
        repairService.repairPaymentSource(ErpBizTypeEnum.PURCHASE_IN.getType(), null);
        repairService.repairPaymentSource(null, 30L);
        repairService.repairPaymentSource(ErpBizTypeEnum.SALE_OUT.getType(), 30L);
        verify(purchaseInMapper, times(1)).updateById(any(ErpPurchaseInDO.class));
        verifyNoInteractions(saleOutMapper, saleReturnMapper);
    }

    @Test
    public void testRepairPaymentSource_purchaseReturn() {
        when(purchaseReturnMapper.selectById(40L)).thenReturn(ErpPurchaseReturnDO.builder().id(40L).build());
        when(purchaseReturnMapper.selectById(41L)).thenReturn(ErpPurchaseReturnDO.builder().id(41L)
                .refundPrice(new BigDecimal("-3.00")).build());

        repairService.repairPaymentSource(ErpBizTypeEnum.PURCHASE_RETURN.getType(), 40L);

        ArgumentCaptor<ErpPurchaseReturnDO> captor = ArgumentCaptor.forClass(ErpPurchaseReturnDO.class);
        verify(purchaseReturnMapper).updateById(captor.capture());
        assertEquals(40L, captor.getValue().getId());
        assertEquals(0, BigDecimal.ZERO.compareTo(captor.getValue().getRefundPrice()));

        repairService.repairPaymentSource(ErpBizTypeEnum.PURCHASE_RETURN.getType(), 41L);
        repairService.repairPaymentSource(ErpBizTypeEnum.PURCHASE_RETURN.getType(), 99L);
        repairService.repairPaymentSource(ErpBizTypeEnum.PURCHASE_RETURN.getType(), null);
        verify(purchaseReturnMapper, times(1)).updateById(any(ErpPurchaseReturnDO.class));
        verifyNoInteractions(saleOutMapper, saleReturnMapper);
    }

}
