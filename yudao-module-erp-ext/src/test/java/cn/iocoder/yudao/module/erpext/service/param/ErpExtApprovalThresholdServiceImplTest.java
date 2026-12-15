package cn.iocoder.yudao.module.erpext.service.param;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erpext.controller.admin.param.vo.ErpExtBizParamSaveReqVO;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ErpExtApprovalThresholdServiceImpl} 的单元测试类（连同真实 {@link ErpExtBizParamServiceImpl}）
 */
@Import({ErpExtApprovalThresholdServiceImpl.class, ErpExtBizParamServiceImpl.class})
public class ErpExtApprovalThresholdServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ErpExtApprovalThresholdService thresholdService;

    @Resource
    private ErpExtBizParamService bizParamService;

    @Test
    public void testDefaults() {
        assertEquals(0, new BigDecimal("100000.00").compareTo(thresholdService.getSaleOrderAmountThreshold()));
        assertEquals(0, new BigDecimal("10.00").compareTo(thresholdService.getSaleOrderDiscountThreshold()));
        assertEquals(0, new BigDecimal("50000.00").compareTo(thresholdService.getPurchaseOrderAmountThreshold()));
        assertEquals(0, new BigDecimal("5.00").compareTo(thresholdService.getOverIssueRatioThreshold()));
        assertEquals(0, new BigDecimal("1000.00").compareTo(thresholdService.getStockCheckLossAmountThreshold()));
        assertEquals(0, new BigDecimal("13.00").compareTo(thresholdService.getDefaultTaxRate()));
        assertFalse(thresholdService.isCreditLimitEnabled());
        assertFalse(thresholdService.isStockCheckBlindEnabled());
        assertFalse(thresholdService.isWorkOrderReserveEnabled());
        assertFalse(thresholdService.isBomApprovalEnabled());
        assertEquals("OUT", thresholdService.getRevenueConfirmTiming());
    }

    @Test
    public void testNeedApprovalBoundary() {
        // 严格大于阈值才触发审批（等于阈值不触发）
        assertFalse(thresholdService.isSaleOrderAmountNeedApproval(new BigDecimal("100000.00")));
        assertTrue(thresholdService.isSaleOrderAmountNeedApproval(new BigDecimal("100000.01")));
        assertFalse(thresholdService.isSaleDiscountNeedApproval(new BigDecimal("10")));
        assertTrue(thresholdService.isSaleDiscountNeedApproval(new BigDecimal("10.01")));
        assertFalse(thresholdService.isPurchaseOrderAmountNeedApproval(new BigDecimal("50000.00")));
        assertTrue(thresholdService.isPurchaseOrderAmountNeedApproval(new BigDecimal("50000.01")));
        assertFalse(thresholdService.isOverIssueNeedApproval(new BigDecimal("5")));
        assertTrue(thresholdService.isOverIssueNeedApproval(new BigDecimal("5.01")));
        assertFalse(thresholdService.isStockCheckLossNeedApproval(new BigDecimal("1000")));
        assertTrue(thresholdService.isStockCheckLossNeedApproval(new BigDecimal("1000.01")));
        // 空值不需要审批
        assertFalse(thresholdService.isSaleOrderAmountNeedApproval(null));
        assertFalse(thresholdService.isOverIssueNeedApproval(null));
    }

    @Test
    public void testOverrideFlowsThrough() {
        saveParam("sd.order.amount.threshold", "50000");
        saveParam("sd.credit.limit.enable", "true");
        saveParam("mfg.work.order.reserve.enable", "true");

        assertEquals(0, new BigDecimal("50000").compareTo(thresholdService.getSaleOrderAmountThreshold()));
        assertFalse(thresholdService.isSaleOrderAmountNeedApproval(new BigDecimal("50000")));
        assertTrue(thresholdService.isSaleOrderAmountNeedApproval(new BigDecimal("50000.01")));
        assertTrue(thresholdService.isCreditLimitEnabled());
        assertTrue(thresholdService.isWorkOrderReserveEnabled());
    }

    private void saveParam(String key, String value) {
        ErpExtBizParamSaveReqVO reqVO = new ErpExtBizParamSaveReqVO();
        reqVO.setParamKey(key);
        reqVO.setParamValue(value);
        bizParamService.saveParamValue(reqVO);
    }

}
