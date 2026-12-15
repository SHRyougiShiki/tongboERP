package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinancePaymentDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinancePaymentService;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinanceReceiptService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseInService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseOrderService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseReturnService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpSupplierService;
import cn.iocoder.yudao.module.erp.service.sale.ErpCustomerService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOutService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleReturnService;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtInvoicePageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtInvoiceSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtInvoiceMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtArBillSourceTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtInvoiceDirectionEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtInvoiceLinkTypeEnum;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtBizParamService;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_PARAM_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_DATE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_DIRECTION_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_LINK_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_LINK_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_LINK_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_NO_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_NO_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_NO_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_PARTY_MISMATCH;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.INVOICE_PARTY_REQUIRED;

/**
 * 发票登记 Service 实现类
 */
@Service
@Validated
public class ErpExtInvoiceServiceImpl implements ErpExtInvoiceService {

    @Resource
    private ErpExtInvoiceMapper invoiceMapper;

    @Resource
    private ErpExtArBillService arBillService;

    @Resource
    private ErpExtApBillService apBillService;

    @Resource
    private ErpExtBizParamService bizParamService;

    @Resource
    private ErpCustomerService customerService;

    @Resource
    private ErpSupplierService supplierService;

    @Resource
    private ErpSaleOrderService saleOrderService;

    @Resource
    private ErpSaleOutService saleOutService;

    @Resource
    private ErpSaleReturnService saleReturnService;

    @Resource
    private ErpPurchaseOrderService purchaseOrderService;

    @Resource
    private ErpPurchaseInService purchaseInService;

    @Resource
    private ErpPurchaseReturnService purchaseReturnService;

    @Resource
    private ErpFinanceReceiptService financeReceiptService;

    @Resource
    private ErpFinancePaymentService financePaymentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInvoice(ErpExtInvoiceSaveReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        String invoiceNo = reqVO.getInvoiceNo() == null ? null : reqVO.getInvoiceNo().trim();
        if (invoiceNo == null || invoiceNo.isEmpty()) {
            throw exception(INVOICE_NO_REQUIRED);
        }
        if (invoiceNo.length() > 64) {
            throw exception(INVOICE_NO_TOO_LONG);
        }
        ErpExtInvoiceDirectionEnum direction = ErpExtInvoiceDirectionEnum.valueOf(reqVO.getDirection());
        if (direction == null) {
            throw exception(INVOICE_DIRECTION_INVALID);
        }
        if (reqVO.getInvoiceDate() == null) {
            throw exception(INVOICE_DATE_REQUIRED);
        }
        if (reqVO.getPartyId() == null) {
            throw exception(INVOICE_PARTY_REQUIRED);
        }
        BigDecimal amount = reqVO.getAmount() == null ? null : reqVO.getAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxAmount = reqVO.getTaxAmount() == null ? null
                : reqVO.getTaxAmount().setScale(2, RoundingMode.HALF_UP);
        if (amount == null || amount.signum() == 0 || taxAmount == null || taxAmount.signum() < 0
                || taxAmount.abs().compareTo(amount.abs()) > 0) {
            throw exception(INVOICE_AMOUNT_INVALID);
        }
        String remark = normalizeRemark(reqVO.getRemark());

        ErpExtInvoiceLinkTypeEnum linkType = reqVO.getLinkType() == null
                ? ErpExtInvoiceLinkTypeEnum.NONE : ErpExtInvoiceLinkTypeEnum.valueOf(reqVO.getLinkType());
        if (linkType == null) {
            throw exception(INVOICE_LINK_INVALID);
        }
        if ((linkType == ErpExtInvoiceLinkTypeEnum.NONE) != (reqVO.getLinkId() == null)) {
            throw exception(INVOICE_LINK_INVALID);
        }

        // 往来单位必须存在（销项校验客户、进项校验供应商）
        if (direction == ErpExtInvoiceDirectionEnum.SALES) {
            customerService.validateCustomer(reqVO.getPartyId());
        } else {
            supplierService.validateSupplier(reqVO.getPartyId());
        }

        // 关联单据校验，同时返回采购入库单供后续差异调整使用
        ErpPurchaseInDO linkedPurchaseIn = validateLink(direction, linkType, reqVO.getLinkId(), reqVO.getPartyId());

        if (invoiceMapper.selectByInvoiceNo(direction.getType(), invoiceNo) != null) {
            throw exception(INVOICE_NO_DUPLICATE);
        }
        ErpExtInvoiceDO invoice = ErpExtInvoiceDO.builder()
                .invoiceNo(invoiceNo)
                .direction(direction.getType())
                .invoiceDate(reqVO.getInvoiceDate())
                .partyId(reqVO.getPartyId())
                .amount(amount)
                .taxAmount(taxAmount)
                .linkType(linkType.getType())
                .linkId(reqVO.getLinkId())
                .remark(remark)
                .build();
        try {
            invoiceMapper.insert(invoice);
        } catch (DuplicateKeyException e) {
            // 并发下由生成列唯一索引兜底
            throw exception(INVOICE_NO_DUPLICATE);
        }

        // 业务联动 1：进项发票关联采购入库，生成差异调整应付单
        if (direction == ErpExtInvoiceDirectionEnum.PURCHASE && linkType == ErpExtInvoiceLinkTypeEnum.PURCHASE_IN
                && linkedPurchaseIn != null) {
            apBillService.ensureBillForPurchaseIn(reqVO.getLinkId());
            if (linkedPurchaseIn.getTotalPrice() != null) {
                apBillService.createPurchaseInvoiceAdjustmentBill(invoice, linkedPurchaseIn.getTotalPrice());
            }
        }
        // 业务联动 2：按开票确认收入模式，销项发票关联销售出库且尚无出库应收单时生成应收单
        if (direction == ErpExtInvoiceDirectionEnum.SALES && linkType == ErpExtInvoiceLinkTypeEnum.SALE_OUT
                && isInvoiceRevenueTiming()) {
            ErpExtArBillDO existing = arBillService.getActiveBillBySource(
                    ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), reqVO.getLinkId());
            if (existing == null) {
                arBillService.createBillForInvoice(invoice);
            }
        }
        return invoice.getId();
    }

    @Override
    public ErpExtInvoiceDO getInvoice(Long id) {
        if (id == null) {
            throw exception(INVOICE_NOT_EXISTS);
        }
        ErpExtInvoiceDO invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw exception(INVOICE_NOT_EXISTS);
        }
        return invoice;
    }

    @Override
    public PageResult<ErpExtInvoiceDO> getInvoicePage(ErpExtInvoicePageReqVO reqVO) {
        if (reqVO == null) {
            throw exception(FINANCE_PARAM_REQUIRED);
        }
        return invoiceMapper.selectPage(reqVO);
    }

    /**
     * 校验关联单据方向、存在性、审核状态与往来单位，返回已加载的采购入库单（非该类型时返回 null）
     */
    private ErpPurchaseInDO validateLink(ErpExtInvoiceDirectionEnum direction, ErpExtInvoiceLinkTypeEnum linkType,
                                         Long linkId, Long partyId) {
        if (linkType == ErpExtInvoiceLinkTypeEnum.NONE) {
            return null;
        }
        if (direction == ErpExtInvoiceDirectionEnum.SALES) {
            switch (linkType) {
                case SALE_ORDER: {
                    ErpSaleOrderDO order = saleOrderService.getSaleOrder(linkId);
                    if (order == null || !ErpAuditStatus.APPROVE.getStatus().equals(order.getStatus())) {
                        throw exception(INVOICE_LINK_NOT_EXISTS);
                    }
                    if (!Objects.equals(order.getCustomerId(), partyId)) {
                        throw exception(INVOICE_PARTY_MISMATCH);
                    }
                    return null;
                }
                case SALE_OUT: {
                    ErpSaleOutDO saleOut = saleOutService.getSaleOut(linkId);
                    if (saleOut == null || !ErpAuditStatus.APPROVE.getStatus().equals(saleOut.getStatus())) {
                        throw exception(INVOICE_LINK_NOT_EXISTS);
                    }
                    if (!Objects.equals(saleOut.getCustomerId(), partyId)) {
                        throw exception(INVOICE_PARTY_MISMATCH);
                    }
                    return null;
                }
                case SALE_RETURN: {
                    ErpSaleReturnDO saleReturn = saleReturnService.getSaleReturn(linkId);
                    if (saleReturn == null || !ErpAuditStatus.APPROVE.getStatus().equals(saleReturn.getStatus())) {
                        throw exception(INVOICE_LINK_NOT_EXISTS);
                    }
                    if (!Objects.equals(saleReturn.getCustomerId(), partyId)) {
                        throw exception(INVOICE_PARTY_MISMATCH);
                    }
                    return null;
                }
                case RECEIPT: {
                    ErpFinanceReceiptDO receipt = financeReceiptService.getFinanceReceipt(linkId);
                    if (receipt == null || !ErpAuditStatus.APPROVE.getStatus().equals(receipt.getStatus())) {
                        throw exception(INVOICE_LINK_NOT_EXISTS);
                    }
                    if (!Objects.equals(receipt.getCustomerId(), partyId)) {
                        throw exception(INVOICE_PARTY_MISMATCH);
                    }
                    return null;
                }
                default:
                    throw exception(INVOICE_LINK_TYPE_INVALID);
            }
        }
        switch (linkType) {
            case PURCHASE_ORDER: {
                ErpPurchaseOrderDO order = purchaseOrderService.getPurchaseOrder(linkId);
                if (order == null || !ErpAuditStatus.APPROVE.getStatus().equals(order.getStatus())) {
                    throw exception(INVOICE_LINK_NOT_EXISTS);
                }
                if (!Objects.equals(order.getSupplierId(), partyId)) {
                    throw exception(INVOICE_PARTY_MISMATCH);
                }
                return null;
            }
            case PURCHASE_IN: {
                ErpPurchaseInDO purchaseIn = purchaseInService.getPurchaseIn(linkId);
                if (purchaseIn == null || !ErpAuditStatus.APPROVE.getStatus().equals(purchaseIn.getStatus())) {
                    throw exception(INVOICE_LINK_NOT_EXISTS);
                }
                if (!Objects.equals(purchaseIn.getSupplierId(), partyId)) {
                    throw exception(INVOICE_PARTY_MISMATCH);
                }
                return purchaseIn;
            }
            case PURCHASE_RETURN: {
                ErpPurchaseReturnDO purchaseReturn = purchaseReturnService.getPurchaseReturn(linkId);
                if (purchaseReturn == null || !ErpAuditStatus.APPROVE.getStatus().equals(purchaseReturn.getStatus())) {
                    throw exception(INVOICE_LINK_NOT_EXISTS);
                }
                if (!Objects.equals(purchaseReturn.getSupplierId(), partyId)) {
                    throw exception(INVOICE_PARTY_MISMATCH);
                }
                return null;
            }
            case PAYMENT: {
                ErpFinancePaymentDO payment = financePaymentService.getFinancePayment(linkId);
                if (payment == null || !ErpAuditStatus.APPROVE.getStatus().equals(payment.getStatus())) {
                    throw exception(INVOICE_LINK_NOT_EXISTS);
                }
                if (!Objects.equals(payment.getSupplierId(), partyId)) {
                    throw exception(INVOICE_PARTY_MISMATCH);
                }
                return null;
            }
            default:
                throw exception(INVOICE_LINK_TYPE_INVALID);
        }
    }

    private boolean isInvoiceRevenueTiming() {
        String timing = bizParamService.getString(ErpExtBizParamEnum.REVENUE_CONFIRM_TIMING.getKey());
        return "INVOICE".equalsIgnoreCase(timing == null ? null : timing.trim());
    }

    private static String normalizeRemark(String remark) {
        if (remark == null) {
            return null;
        }
        String trimmed = remark.trim();
        if (trimmed.length() > 500) {
            throw exception(FINANCE_REMARK_TOO_LONG);
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

}
