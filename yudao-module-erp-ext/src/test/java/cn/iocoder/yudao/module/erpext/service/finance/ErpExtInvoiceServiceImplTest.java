package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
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
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtInvoiceMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtArBillSourceTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtInvoiceDirectionEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtInvoiceLinkTypeEnum;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtBizParamService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtInvoiceServiceImpl} 的单元测试类
 */
@Import(ErpExtInvoiceServiceImpl.class)
public class ErpExtInvoiceServiceImplTest extends BaseDbUnitTest {

    private static final Long CUSTOMER_ID = 5L;
    private static final Long SUPPLIER_ID = 7L;
    private static final LocalDate INVOICE_DATE = LocalDate.of(2026, 12, 15);

    @Resource
    private ErpExtInvoiceService invoiceService;

    @Resource
    private ErpExtInvoiceMapper invoiceMapper;

    @MockitoBean
    private ErpCustomerService customerService;
    @MockitoBean
    private ErpSupplierService supplierService;
    @MockitoBean
    private ErpSaleOrderService saleOrderService;
    @MockitoBean
    private ErpSaleOutService saleOutService;
    @MockitoBean
    private ErpSaleReturnService saleReturnService;
    @MockitoBean
    private ErpPurchaseOrderService purchaseOrderService;
    @MockitoBean
    private ErpPurchaseInService purchaseInService;
    @MockitoBean
    private ErpPurchaseReturnService purchaseReturnService;
    @MockitoBean
    private ErpFinanceReceiptService financeReceiptService;
    @MockitoBean
    private ErpFinancePaymentService financePaymentService;
    @MockitoBean
    private ErpExtArBillService arBillService;
    @MockitoBean
    private ErpExtApBillService apBillService;
    @MockitoBean
    private ErpExtBizParamService bizParamService;

    // ========== 无关联登记与查询 ==========

    @Test
    public void testCreateInvoice_noLink_successAndQuery() {
        ErpExtInvoiceSaveReqVO reqVO = buildReq(" INV-001 ", ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE,
                CUSTOMER_ID, "113.00", "13.00", null, null);
        reqVO.setRemark("  备注  ");

        Long id = invoiceService.createInvoice(reqVO);

        assertNotNull(id);
        verify(customerService).validateCustomer(CUSTOMER_ID);
        verifyNoInteractions(supplierService);
        ErpExtInvoiceDO invoice = invoiceService.getInvoice(id);
        assertEquals("INV-001", invoice.getInvoiceNo());
        assertEquals(ErpExtInvoiceDirectionEnum.SALES.getType(), invoice.getDirection());
        assertEquals(INVOICE_DATE, invoice.getInvoiceDate());
        assertEquals(CUSTOMER_ID, invoice.getPartyId());
        assertEquals(new BigDecimal("113.00"), invoice.getAmount());
        assertEquals(new BigDecimal("13.00"), invoice.getTaxAmount());
        assertEquals(ErpExtInvoiceLinkTypeEnum.NONE.getType(), invoice.getLinkType());
        assertEquals(null, invoice.getLinkId());
        assertEquals("备注", invoice.getRemark());

        // 分页查询
        invoiceService.createInvoice(buildReq("INV-P1", ErpExtInvoiceDirectionEnum.PURCHASE,
                LocalDate.of(2026, 12, 10), SUPPLIER_ID, "-56.50", "6.50",
                ErpExtInvoiceLinkTypeEnum.NONE.getType(), null));
        verify(supplierService).validateSupplier(SUPPLIER_ID);

        ErpExtInvoicePageReqVO pageReq = new ErpExtInvoicePageReqVO();
        assertEquals(2L, invoiceService.getInvoicePage(pageReq).getTotal());

        pageReq.setDirection(ErpExtInvoiceDirectionEnum.SALES.getType());
        PageResult<ErpExtInvoiceDO> salesPage = invoiceService.getInvoicePage(pageReq);
        assertEquals(1L, salesPage.getTotal());
        assertEquals("INV-001", salesPage.getList().get(0).getInvoiceNo());

        pageReq = new ErpExtInvoicePageReqVO();
        pageReq.setPartyId(SUPPLIER_ID);
        assertEquals(1L, invoiceService.getInvoicePage(pageReq).getTotal());

        pageReq = new ErpExtInvoicePageReqVO();
        pageReq.setInvoiceDateStart(LocalDate.of(2026, 12, 12));
        pageReq.setInvoiceDateEnd(LocalDate.of(2026, 12, 31));
        assertEquals(1L, invoiceService.getInvoicePage(pageReq).getTotal());

        pageReq = new ErpExtInvoicePageReqVO();
        pageReq.setInvoiceNo("INV");
        assertEquals(2L, invoiceService.getInvoicePage(pageReq).getTotal());

        assertServiceException(() -> invoiceService.getInvoice(null), INVOICE_NOT_EXISTS);
        assertServiceException(() -> invoiceService.getInvoice(999L), INVOICE_NOT_EXISTS);
    }

    @Test
    public void testCreateInvoice_parameterValidation() {
        assertServiceException(() -> invoiceService.createInvoice(null), FINANCE_PARAM_REQUIRED);

        String no = "V-001";
        assertServiceException(() -> invoiceService.createInvoice(buildReq(null,
                ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID, "100", "10", null, null)),
                INVOICE_NO_REQUIRED);
        assertServiceException(() -> invoiceService.createInvoice(buildReq("   ",
                ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID, "100", "10", null, null)),
                INVOICE_NO_REQUIRED);
        assertServiceException(() -> invoiceService.createInvoice(buildReq("X".repeat(65),
                ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID, "100", "10", null, null)),
                INVOICE_NO_TOO_LONG);

        ErpExtInvoiceSaveReqVO noDirection = buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE,
                CUSTOMER_ID, "100", "10", null, null);
        noDirection.setDirection(null);
        expectInvalid(noDirection, INVOICE_DIRECTION_INVALID);
        ErpExtInvoiceSaveReqVO badDirection = buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE,
                CUSTOMER_ID, "100", "10", null, null);
        badDirection.setDirection(9);
        expectInvalid(badDirection, INVOICE_DIRECTION_INVALID);

        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, null, CUSTOMER_ID,
                "100", "10", null, null), INVOICE_DATE_REQUIRED);
        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, null,
                "100", "10", null, null), INVOICE_PARTY_REQUIRED);
        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID,
                null, "10", null, null), INVOICE_AMOUNT_INVALID);
        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID,
                "0", "0", null, null), INVOICE_AMOUNT_INVALID);
        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID,
                "100", null, null, null), INVOICE_AMOUNT_INVALID);
        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID,
                "100", "-1", null, null), INVOICE_AMOUNT_INVALID);
        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID,
                "100", "100.01", null, null), INVOICE_AMOUNT_INVALID);

        ErpExtInvoiceSaveReqVO longRemark = buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE,
                CUSTOMER_ID, "100", "10", null, null);
        longRemark.setRemark("错".repeat(501));
        expectInvalid(longRemark, FINANCE_REMARK_TOO_LONG);

        // 关联单据参数不完整/类型非法
        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID,
                "100", "10", 9, 1L), INVOICE_LINK_INVALID);
        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID,
                "100", "10", 0, 1L), INVOICE_LINK_INVALID);
        expectInvalid(buildReq(no, ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID,
                "100", "10", 2, null), INVOICE_LINK_INVALID);

        assertEquals(0, invoiceMapper.selectList().size());
        verifyNoInteractions(customerService, supplierService);
    }

    @Test
    public void testCreateInvoice_duplicateNoOnlySameDirection() {
        Long id = invoiceService.createInvoice(buildReq("DUP-001", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", null, null));
        assertServiceException(() -> invoiceService.createInvoice(buildReq("DUP-001",
                ErpExtInvoiceDirectionEnum.SALES, INVOICE_DATE, CUSTOMER_ID, "200", "26", null, null)),
                INVOICE_NO_DUPLICATE);
        assertEquals(1, invoiceMapper.selectList().size());

        // 不同方向允许同号
        Long purchaseId = invoiceService.createInvoice(buildReq("DUP-001", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "200", "26", null, null));
        assertNotNull(purchaseId);
        assertTrue(!purchaseId.equals(id));
        assertEquals(2, invoiceMapper.selectList().size());
    }

    // ========== 关联单据校验 ==========

    @Test
    public void testCreateInvoice_linkDirectionMismatchAndMissingDoc() {
        // 销项发票不能关联采购单据
        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-1", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PURCHASE_IN.getType(), 1L)),
                INVOICE_LINK_TYPE_INVALID);
        // 进项发票不能关联销售单据
        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-2", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_OUT.getType(), 1L)),
                INVOICE_LINK_TYPE_INVALID);

        // 各类关联单据不存在或未审核
        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-3", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_ORDER.getType(), 20L)),
                INVOICE_LINK_NOT_EXISTS);
        when(saleOrderService.getSaleOrder(20L)).thenReturn(ErpSaleOrderDO.builder().id(20L)
                .status(ErpAuditStatus.PROCESS.getStatus()).customerId(CUSTOMER_ID).build());
        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-3", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_ORDER.getType(), 20L)),
                INVOICE_LINK_NOT_EXISTS);

        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-4", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_OUT.getType(), 100L)),
                INVOICE_LINK_NOT_EXISTS);
        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-5", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_RETURN.getType(), 200L)),
                INVOICE_LINK_NOT_EXISTS);
        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-6", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.RECEIPT.getType(), 300L)),
                INVOICE_LINK_NOT_EXISTS);

        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-7", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PURCHASE_ORDER.getType(), 400L)),
                INVOICE_LINK_NOT_EXISTS);
        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-8", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PURCHASE_IN.getType(), 500L)),
                INVOICE_LINK_NOT_EXISTS);
        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-9", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PURCHASE_RETURN.getType(), 600L)),
                INVOICE_LINK_NOT_EXISTS);
        assertServiceException(() -> invoiceService.createInvoice(buildReq("L-10", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PAYMENT.getType(), 700L)),
                INVOICE_LINK_NOT_EXISTS);
        assertEquals(0, invoiceMapper.selectList().size());
    }

    @Test
    public void testCreateInvoice_partyMismatch() {
        when(saleOrderService.getSaleOrder(20L)).thenReturn(ErpSaleOrderDO.builder().id(20L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(99L).build());
        assertServiceException(() -> invoiceService.createInvoice(buildReq("M-1", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_ORDER.getType(), 20L)),
                INVOICE_PARTY_MISMATCH);

        when(saleOutService.getSaleOut(100L)).thenReturn(ErpSaleOutDO.builder().id(100L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(99L).build());
        assertServiceException(() -> invoiceService.createInvoice(buildReq("M-2", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_OUT.getType(), 100L)),
                INVOICE_PARTY_MISMATCH);

        when(saleReturnService.getSaleReturn(200L)).thenReturn(ErpSaleReturnDO.builder().id(200L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(99L).build());
        assertServiceException(() -> invoiceService.createInvoice(buildReq("M-3", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_RETURN.getType(), 200L)),
                INVOICE_PARTY_MISMATCH);

        when(financeReceiptService.getFinanceReceipt(300L)).thenReturn(ErpFinanceReceiptDO.builder().id(300L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(99L).build());
        assertServiceException(() -> invoiceService.createInvoice(buildReq("M-4", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.RECEIPT.getType(), 300L)),
                INVOICE_PARTY_MISMATCH);

        when(purchaseOrderService.getPurchaseOrder(400L)).thenReturn(ErpPurchaseOrderDO.builder().id(400L)
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(99L).build());
        assertServiceException(() -> invoiceService.createInvoice(buildReq("M-5", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PURCHASE_ORDER.getType(), 400L)),
                INVOICE_PARTY_MISMATCH);

        when(purchaseInService.getPurchaseIn(500L)).thenReturn(ErpPurchaseInDO.builder().id(500L)
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(99L).build());
        assertServiceException(() -> invoiceService.createInvoice(buildReq("M-6", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PURCHASE_IN.getType(), 500L)),
                INVOICE_PARTY_MISMATCH);

        when(purchaseReturnService.getPurchaseReturn(600L)).thenReturn(ErpPurchaseReturnDO.builder().id(600L)
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(99L).build());
        assertServiceException(() -> invoiceService.createInvoice(buildReq("M-7", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PURCHASE_RETURN.getType(), 600L)),
                INVOICE_PARTY_MISMATCH);

        when(financePaymentService.getFinancePayment(700L)).thenReturn(ErpFinancePaymentDO.builder().id(700L)
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(99L).build());
        assertServiceException(() -> invoiceService.createInvoice(buildReq("M-8", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PAYMENT.getType(), 700L)),
                INVOICE_PARTY_MISMATCH);
        assertEquals(0, invoiceMapper.selectList().size());
    }

    // ========== 业务联动 ==========

    @Test
    public void testCreateInvoice_salesLinksOutModeNoArBill() {
        when(bizParamService.getString(ErpExtBizParamEnum.REVENUE_CONFIRM_TIMING.getKey())).thenReturn("OUT");
        when(saleOrderService.getSaleOrder(20L)).thenReturn(ErpSaleOrderDO.builder().id(20L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID).build());
        when(saleOutService.getSaleOut(100L)).thenReturn(ErpSaleOutDO.builder().id(100L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID).build());
        when(saleReturnService.getSaleReturn(200L)).thenReturn(ErpSaleReturnDO.builder().id(200L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID).build());
        when(financeReceiptService.getFinanceReceipt(300L)).thenReturn(ErpFinanceReceiptDO.builder().id(300L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID).build());

        Long orderLinkId = invoiceService.createInvoice(buildReq("S-1", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_ORDER.getType(), 20L));
        Long outLinkId = invoiceService.createInvoice(buildReq("S-2", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.SALE_OUT.getType(), 100L));
        Long returnLinkId = invoiceService.createInvoice(buildReq("S-3", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "-50", "6.50", ErpExtInvoiceLinkTypeEnum.SALE_RETURN.getType(), 200L));
        Long receiptLinkId = invoiceService.createInvoice(buildReq("S-4", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.RECEIPT.getType(), 300L));

        assertEquals(ErpExtInvoiceLinkTypeEnum.SALE_OUT.getType(),
                invoiceService.getInvoice(outLinkId).getLinkType());
        assertEquals(100L, invoiceService.getInvoice(outLinkId).getLinkId());
        assertEquals(ErpExtInvoiceLinkTypeEnum.SALE_RETURN.getType(),
                invoiceService.getInvoice(returnLinkId).getLinkType());
        assertEquals(ErpExtInvoiceLinkTypeEnum.RECEIPT.getType(),
                invoiceService.getInvoice(receiptLinkId).getLinkType());
        assertNotNull(invoiceService.getInvoice(orderLinkId));
        // OUT 模式：销项发票不触发应收生成
        verifyNoInteractions(arBillService, apBillService);
    }

    @Test
    public void testCreateInvoice_invoiceModeCreatesArBillOnlyWhenAbsent() {
        when(bizParamService.getString(ErpExtBizParamEnum.REVENUE_CONFIRM_TIMING.getKey())).thenReturn("INVOICE");
        when(saleOutService.getSaleOut(100L)).thenReturn(ErpSaleOutDO.builder().id(100L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID).build());
        when(saleOutService.getSaleOut(101L)).thenReturn(ErpSaleOutDO.builder().id(101L)
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID).build());
        when(arBillService.getActiveBillBySource(ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 100L))
                .thenReturn(null);
        when(arBillService.getActiveBillBySource(ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 101L))
                .thenReturn(ErpExtArBillDO.builder().id(900L).build());

        Long id = invoiceService.createInvoice(buildReq("I-1", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "113.00", "13.00", ErpExtInvoiceLinkTypeEnum.SALE_OUT.getType(), 100L));
        invoiceService.createInvoice(buildReq("I-2", ErpExtInvoiceDirectionEnum.SALES,
                INVOICE_DATE, CUSTOMER_ID, "113.00", "13.00", ErpExtInvoiceLinkTypeEnum.SALE_OUT.getType(), 101L));

        ArgumentCaptor<ErpExtInvoiceDO> captor = ArgumentCaptor.forClass(ErpExtInvoiceDO.class);
        verify(arBillService, times(1)).createBillForInvoice(captor.capture());
        assertEquals(id, captor.getValue().getId());
        assertEquals("I-1", captor.getValue().getInvoiceNo());
        verify(arBillService).getActiveBillBySource(ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 101L);
    }

    @Test
    public void testCreateInvoice_purchaseInLinkAdjustsApBill() {
        when(purchaseInService.getPurchaseIn(500L)).thenReturn(ErpPurchaseInDO.builder().id(500L)
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(SUPPLIER_ID)
                .totalPrice(new BigDecimal("100.00")).build());
        when(purchaseInService.getPurchaseIn(501L)).thenReturn(ErpPurchaseInDO.builder().id(501L)
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(SUPPLIER_ID)
                .totalPrice(null).build());
        when(apBillService.ensureBillForPurchaseIn(500L)).thenReturn(ErpExtApBillDO.builder().id(801L).build());
        when(apBillService.ensureBillForPurchaseIn(501L)).thenReturn(ErpExtApBillDO.builder().id(802L).build());

        Long id = invoiceService.createInvoice(buildReq("P-1", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "130.00", "13.00",
                ErpExtInvoiceLinkTypeEnum.PURCHASE_IN.getType(), 500L));

        verify(apBillService).ensureBillForPurchaseIn(500L);
        ArgumentCaptor<ErpExtInvoiceDO> invoiceCaptor = ArgumentCaptor.forClass(ErpExtInvoiceDO.class);
        verify(apBillService).createPurchaseInvoiceAdjustmentBill(invoiceCaptor.capture(),
                eq(new BigDecimal("100.00")));
        assertEquals(id, invoiceCaptor.getValue().getId());
        assertEquals("P-1", invoiceCaptor.getValue().getInvoiceNo());

        // 入库单金额为空：仍确保基础应付单存在，但不生成差异调整单
        invoiceService.createInvoice(buildReq("P-2", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "130.00", "13.00",
                ErpExtInvoiceLinkTypeEnum.PURCHASE_IN.getType(), 501L));
        verify(apBillService).ensureBillForPurchaseIn(501L);
        verify(apBillService, times(1)).createPurchaseInvoiceAdjustmentBill(any(), any());
    }

    @Test
    public void testCreateInvoice_purchaseOtherLinks() {
        when(purchaseOrderService.getPurchaseOrder(400L)).thenReturn(ErpPurchaseOrderDO.builder().id(400L)
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(SUPPLIER_ID).build());
        when(purchaseReturnService.getPurchaseReturn(600L)).thenReturn(ErpPurchaseReturnDO.builder().id(600L)
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(SUPPLIER_ID).build());
        when(financePaymentService.getFinancePayment(700L)).thenReturn(ErpFinancePaymentDO.builder().id(700L)
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(SUPPLIER_ID).build());

        Long orderId = invoiceService.createInvoice(buildReq("PO-1", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PURCHASE_ORDER.getType(), 400L));
        Long returnId = invoiceService.createInvoice(buildReq("PR-1", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "-50", "6.50",
                ErpExtInvoiceLinkTypeEnum.PURCHASE_RETURN.getType(), 600L));
        Long paymentId = invoiceService.createInvoice(buildReq("PAY-1", ErpExtInvoiceDirectionEnum.PURCHASE,
                INVOICE_DATE, SUPPLIER_ID, "100", "13", ErpExtInvoiceLinkTypeEnum.PAYMENT.getType(), 700L));

        assertEquals(ErpExtInvoiceLinkTypeEnum.PURCHASE_ORDER.getType(),
                invoiceService.getInvoice(orderId).getLinkType());
        assertEquals(ErpExtInvoiceLinkTypeEnum.PURCHASE_RETURN.getType(),
                invoiceService.getInvoice(returnId).getLinkType());
        assertEquals(ErpExtInvoiceLinkTypeEnum.PAYMENT.getType(),
                invoiceService.getInvoice(paymentId).getLinkType());
        // 非采购入库关联不触发应付单联动
        verify(apBillService, never()).ensureBillForPurchaseIn(any());
        verify(apBillService, never()).createPurchaseInvoiceAdjustmentBill(any(), any());
        verifyNoInteractions(arBillService);
    }

    // ========== 测试数据 ==========

    private void expectInvalid(ErpExtInvoiceSaveReqVO reqVO,
                               cn.iocoder.yudao.framework.common.exception.ErrorCode errorCode) {
        assertServiceException(() -> invoiceService.createInvoice(reqVO), errorCode);
    }

    private static ErpExtInvoiceSaveReqVO buildReq(String invoiceNo, ErpExtInvoiceDirectionEnum direction,
                                                   LocalDate date, Long partyId, String amount, String taxAmount,
                                                   Integer linkType, Long linkId) {
        ErpExtInvoiceSaveReqVO reqVO = new ErpExtInvoiceSaveReqVO();
        reqVO.setInvoiceNo(invoiceNo);
        reqVO.setDirection(direction == null ? null : direction.getType());
        reqVO.setInvoiceDate(date);
        reqVO.setPartyId(partyId);
        reqVO.setAmount(amount == null ? null : new BigDecimal(amount));
        reqVO.setTaxAmount(taxAmount == null ? null : new BigDecimal(taxAmount));
        reqVO.setLinkType(linkType);
        reqVO.setLinkId(linkId);
        return reqVO;
    }

}
