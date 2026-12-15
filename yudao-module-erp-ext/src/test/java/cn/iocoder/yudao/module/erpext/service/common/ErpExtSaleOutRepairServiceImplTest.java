package cn.iocoder.yudao.module.erpext.service.common;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleOutMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtSaleOutRepairServiceImpl} 的单元测试类
 */
public class ErpExtSaleOutRepairServiceImplTest extends BaseMockitoUnitTest {

    @InjectMocks
    private ErpExtSaleOutRepairServiceImpl saleOutRepairService;

    @Mock
    private ErpSaleOutMapper saleOutMapper;

    @Test
    public void testRepairSaleOutReceiptPrice_nullFilledWithZero() {
        when(saleOutMapper.selectById(10L)).thenReturn(ErpSaleOutDO.builder().id(10L).build());

        saleOutRepairService.repairSaleOutReceiptPrice(10L);

        ArgumentCaptor<ErpSaleOutDO> captor = ArgumentCaptor.forClass(ErpSaleOutDO.class);
        verify(saleOutMapper).updateById(captor.capture());
        assertEquals(10L, captor.getValue().getId());
        assertEquals(0, BigDecimal.ZERO.compareTo(captor.getValue().getReceiptPrice()));
    }

    @Test
    public void testRepairSaleOutReceiptPrice_existingValueKept() {
        when(saleOutMapper.selectById(10L)).thenReturn(ErpSaleOutDO.builder()
                .id(10L).receiptPrice(new BigDecimal("12.50")).build());

        saleOutRepairService.repairSaleOutReceiptPrice(10L);

        verify(saleOutMapper, never()).updateById(any(ErpSaleOutDO.class));
    }

    @Test
    public void testRepairSaleOutReceiptPrice_missingOrInvalidId() {
        saleOutRepairService.repairSaleOutReceiptPrice(null);
        saleOutRepairService.repairSaleOutReceiptPrice(99L);
        verify(saleOutMapper, never()).updateById(any(ErpSaleOutDO.class));
    }

}
