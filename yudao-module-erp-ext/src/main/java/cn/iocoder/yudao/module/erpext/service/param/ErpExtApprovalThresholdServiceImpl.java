package cn.iocoder.yudao.module.erpext.service.param;

import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

/**
 * 审批阈值读取服务实现类
 */
@Service
@Validated
public class ErpExtApprovalThresholdServiceImpl implements ErpExtApprovalThresholdService {

    @Resource
    private ErpExtBizParamService bizParamService;

    @Override
    public BigDecimal getSaleOrderAmountThreshold() {
        return bizParamService.getDecimal(ErpExtBizParamEnum.SALE_ORDER_AMOUNT_THRESHOLD.getKey());
    }

    @Override
    public BigDecimal getSaleOrderDiscountThreshold() {
        return bizParamService.getDecimal(ErpExtBizParamEnum.SALE_ORDER_DISCOUNT_THRESHOLD.getKey());
    }

    @Override
    public BigDecimal getPurchaseOrderAmountThreshold() {
        return bizParamService.getDecimal(ErpExtBizParamEnum.PURCHASE_ORDER_AMOUNT_THRESHOLD.getKey());
    }

    @Override
    public BigDecimal getOverIssueRatioThreshold() {
        return bizParamService.getDecimal(ErpExtBizParamEnum.OVER_ISSUE_RATIO_THRESHOLD.getKey());
    }

    @Override
    public BigDecimal getStockCheckLossAmountThreshold() {
        return bizParamService.getDecimal(ErpExtBizParamEnum.STOCK_CHECK_LOSS_AMOUNT_THRESHOLD.getKey());
    }

    @Override
    public BigDecimal getDefaultTaxRate() {
        return bizParamService.getDecimal(ErpExtBizParamEnum.DEFAULT_TAX_RATE.getKey());
    }

    @Override
    public boolean isCreditLimitEnabled() {
        return Boolean.TRUE.equals(bizParamService.getBoolean(ErpExtBizParamEnum.CREDIT_LIMIT_ENABLE.getKey()));
    }

    @Override
    public boolean isStockCheckBlindEnabled() {
        return Boolean.TRUE.equals(bizParamService.getBoolean(ErpExtBizParamEnum.STOCK_CHECK_BLIND_ENABLE.getKey()));
    }

    @Override
    public boolean isWorkOrderReserveEnabled() {
        return Boolean.TRUE.equals(bizParamService.getBoolean(ErpExtBizParamEnum.WORK_ORDER_RESERVE_ENABLE.getKey()));
    }

    @Override
    public boolean isBomApprovalEnabled() {
        return Boolean.TRUE.equals(bizParamService.getBoolean(ErpExtBizParamEnum.BOM_APPROVAL_ENABLE.getKey()));
    }

    @Override
    public String getRevenueConfirmTiming() {
        return bizParamService.getString(ErpExtBizParamEnum.REVENUE_CONFIRM_TIMING.getKey());
    }

    @Override
    public boolean isSaleOrderAmountNeedApproval(BigDecimal totalAmount) {
        return exceeds(totalAmount, getSaleOrderAmountThreshold());
    }

    @Override
    public boolean isSaleDiscountNeedApproval(BigDecimal discountPercent) {
        return exceeds(discountPercent, getSaleOrderDiscountThreshold());
    }

    @Override
    public boolean isPurchaseOrderAmountNeedApproval(BigDecimal totalAmount) {
        return exceeds(totalAmount, getPurchaseOrderAmountThreshold());
    }

    @Override
    public boolean isOverIssueNeedApproval(BigDecimal overIssueRatioPercent) {
        return exceeds(overIssueRatioPercent, getOverIssueRatioThreshold());
    }

    @Override
    public boolean isStockCheckLossNeedApproval(BigDecimal lossAmount) {
        return exceeds(lossAmount, getStockCheckLossAmountThreshold());
    }

    private static boolean exceeds(BigDecimal value, BigDecimal threshold) {
        return value != null && threshold != null && value.compareTo(threshold) > 0;
    }

}
