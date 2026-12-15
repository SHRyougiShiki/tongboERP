package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpSupplierDO;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseInService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseReturnService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpSupplierService;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAgingRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillManualReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtApBillMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtApBillSourceTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_BIZ_DATE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_MANUAL_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_SOURCE_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_SOURCE_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_SOURCE_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_SUPPLIER_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_PARAM_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_REMARK_TOO_LONG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtApBillServiceImpl} 的单元测试类
 */
@Import(ErpExtApBillServiceImpl.class)
public class ErpExtApBillServiceImplTest extends BaseDbUnitTest {

    private static final Long SUPPLIER_ID = 7L;
    private static final Long OTHER_SUPPLIER_ID = 8L;

    @Resource
    private ErpExtApBillService apBillService;

    @Resource
    private ErpExtApBillMapper billMapper;

    @MockitoBean
    private ErpNoRedisDAO noRedisDAO;

    @MockitoBean
    private ErpPurchaseInService purchaseInService;

    @MockitoBean
    private ErpPurchaseReturnService purchaseReturnService;

    @MockitoBean
    private ErpSupplierService supplierService;

    private final AtomicInteger seq = new AtomicInteger();

    @BeforeEach
    public void setUp() {
        when(noRedisDAO.generate(ErpExtApBillServiceImpl.BILL_NO_PREFIX))
                .thenAnswer(invocation -> "AP" + seq.incrementAndGet());
    }

    // ========== 手工应付单 ==========

    @Test
    public void testManualCreate_success() {
        ErpExtApBillManualReqVO reqVO = new ErpExtApBillManualReqVO();
        reqVO.setSupplierId(SUPPLIER_ID);
        reqVO.setBizDate(LocalDate.of(2026, 11, 2));
        reqVO.setTotalAmount(new BigDecimal("-50.005"));
        reqVO.setRemark("  调整  ");

        Long id = apBillService.manualCreate(reqVO);

        assertNotNull(id);
        verify(supplierService).validateSupplier(SUPPLIER_ID);
        ErpExtApBillDO bill = billMapper.selectById(id);
        assertEquals("AP1", bill.getBillNo());
        assertEquals(SUPPLIER_ID, bill.getSupplierId());
        assertEquals(ErpExtApBillSourceTypeEnum.MANUAL.getType(), bill.getSourceType());
        assertEquals(LocalDate.of(2026, 11, 2), bill.getBizDate());
        assertEquals(new BigDecimal("-50.01"), bill.getTotalAmount());
        assertEquals(0, BigDecimal.ZERO.compareTo(bill.getSettledAmount()));
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), bill.getStatus());
        assertEquals("调整", bill.getRemark());
    }

    @Test
    public void testManualCreate_validationErrors() {
        assertServiceException(() -> apBillService.manualCreate(null), FINANCE_PARAM_REQUIRED);

        ErpExtApBillManualReqVO reqVO = new ErpExtApBillManualReqVO();
        reqVO.setBizDate(LocalDate.of(2026, 11, 2));
        reqVO.setTotalAmount(BigDecimal.TEN);
        assertServiceException(() -> apBillService.manualCreate(reqVO), AP_BILL_SUPPLIER_REQUIRED);

        reqVO.setSupplierId(SUPPLIER_ID);
        reqVO.setBizDate(null);
        assertServiceException(() -> apBillService.manualCreate(reqVO), AP_BILL_BIZ_DATE_REQUIRED);

        reqVO.setBizDate(LocalDate.of(2026, 11, 2));
        reqVO.setTotalAmount(null);
        assertServiceException(() -> apBillService.manualCreate(reqVO), AP_BILL_MANUAL_AMOUNT_INVALID);
        reqVO.setTotalAmount(BigDecimal.ZERO);
        assertServiceException(() -> apBillService.manualCreate(reqVO), AP_BILL_MANUAL_AMOUNT_INVALID);

        reqVO.setTotalAmount(BigDecimal.TEN);
        reqVO.setRemark("错".repeat(501));
        assertServiceException(() -> apBillService.manualCreate(reqVO), FINANCE_REMARK_TOO_LONG);
        assertEquals(0, billMapper.selectList().size());
        verify(supplierService, never()).validateSupplier(any());
    }

    // ========== 由采购入库/退货生成 ==========

    @Test
    public void testGenerateFromPurchaseIn_successAndIdempotent() {
        ErpPurchaseInDO purchaseIn = ErpPurchaseInDO.builder().id(300L).no("CGRK001")
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(SUPPLIER_ID)
                .inTime(LocalDateTime.of(2026, 12, 15, 9, 0))
                .totalPrice(new BigDecimal("113.00")).build();
        when(purchaseInService.getPurchaseIn(300L)).thenReturn(purchaseIn);

        Long id = apBillService.generateFromPurchaseIn(300L);
        assertEquals(id, apBillService.generateFromPurchaseIn(300L));

        ErpExtApBillDO bill = billMapper.selectById(id);
        assertEquals("AP1", bill.getBillNo());
        assertEquals(SUPPLIER_ID, bill.getSupplierId());
        assertEquals(ErpExtApBillSourceTypeEnum.PURCHASE_IN.getType(), bill.getSourceType());
        assertEquals(300L, bill.getSourceId());
        assertEquals("CGRK001", bill.getSourceNo());
        assertEquals(LocalDate.of(2026, 12, 15), bill.getBizDate());
        assertEquals(new BigDecimal("113.00"), bill.getTotalAmount());
        assertEquals(0, BigDecimal.ZERO.compareTo(bill.getSettledAmount()));
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), bill.getStatus());
        verify(noRedisDAO).generate(ErpExtApBillServiceImpl.BILL_NO_PREFIX);
    }

    @Test
    public void testGenerateFromPurchaseIn_invalidSource() {
        assertServiceException(() -> apBillService.generateFromPurchaseIn(null), AP_BILL_SOURCE_NOT_EXISTS);
        assertServiceException(() -> apBillService.generateFromPurchaseIn(300L), AP_BILL_SOURCE_NOT_EXISTS);

        when(purchaseInService.getPurchaseIn(300L)).thenReturn(ErpPurchaseInDO.builder().id(300L)
                .status(ErpAuditStatus.PROCESS.getStatus()).totalPrice(BigDecimal.TEN).build());
        assertServiceException(() -> apBillService.generateFromPurchaseIn(300L), AP_BILL_SOURCE_STATUS_INVALID);

        when(purchaseInService.getPurchaseIn(301L)).thenReturn(ErpPurchaseInDO.builder().id(301L)
                .status(ErpAuditStatus.APPROVE.getStatus()).totalPrice(BigDecimal.ZERO).build());
        assertServiceException(() -> apBillService.generateFromPurchaseIn(301L), AP_BILL_SOURCE_AMOUNT_INVALID);
        assertEquals(0, billMapper.selectList().size());
    }

    @Test
    public void testGenerateFromPurchaseReturn_negativeAmountAndInvalid() {
        ErpPurchaseReturnDO purchaseReturn = ErpPurchaseReturnDO.builder().id(400L).no("CGTH001")
                .status(ErpAuditStatus.APPROVE.getStatus()).supplierId(SUPPLIER_ID)
                .returnTime(LocalDateTime.of(2026, 12, 13, 8, 0))
                .totalPrice(new BigDecimal("11.30")).build();
        when(purchaseReturnService.getPurchaseReturn(400L)).thenReturn(purchaseReturn);

        Long id = apBillService.generateFromPurchaseReturn(400L);
        assertEquals(id, apBillService.generateFromPurchaseReturn(400L));

        ErpExtApBillDO bill = billMapper.selectById(id);
        assertEquals(ErpExtApBillSourceTypeEnum.PURCHASE_RETURN.getType(), bill.getSourceType());
        assertEquals(400L, bill.getSourceId());
        assertEquals("CGTH001", bill.getSourceNo());
        assertEquals(LocalDate.of(2026, 12, 13), bill.getBizDate());
        assertEquals(new BigDecimal("-11.30"), bill.getTotalAmount());

        assertServiceException(() -> apBillService.generateFromPurchaseReturn(null), AP_BILL_SOURCE_NOT_EXISTS);
        assertServiceException(() -> apBillService.generateFromPurchaseReturn(401L), AP_BILL_SOURCE_NOT_EXISTS);
        when(purchaseReturnService.getPurchaseReturn(402L)).thenReturn(ErpPurchaseReturnDO.builder().id(402L)
                .status(ErpAuditStatus.PROCESS.getStatus()).totalPrice(BigDecimal.TEN).build());
        assertServiceException(() -> apBillService.generateFromPurchaseReturn(402L), AP_BILL_SOURCE_STATUS_INVALID);
        when(purchaseReturnService.getPurchaseReturn(403L)).thenReturn(ErpPurchaseReturnDO.builder().id(403L)
                .status(ErpAuditStatus.APPROVE.getStatus()).totalPrice(null).build());
        assertServiceException(() -> apBillService.generateFromPurchaseReturn(403L), AP_BILL_SOURCE_AMOUNT_INVALID);
    }

    // ========== 采购发票差异调整 ==========

    @Test
    public void testCreatePurchaseInvoiceAdjustmentBill_positiveNegativeZeroAndIdempotent() {
        ErpExtInvoiceDO invoice = invoice(77L, "INV-P1", SUPPLIER_ID, new BigDecimal("130.00"),
                LocalDate.of(2026, 12, 12));

        ErpExtApBillDO bill = apBillService.createPurchaseInvoiceAdjustmentBill(invoice, new BigDecimal("100.00"));
        assertNotNull(bill);
        assertEquals("AP1", bill.getBillNo());
        assertEquals(SUPPLIER_ID, bill.getSupplierId());
        assertEquals(ErpExtApBillSourceTypeEnum.PURCHASE_INVOICE_ADJ.getType(), bill.getSourceType());
        assertEquals(77L, bill.getSourceId());
        assertEquals("INV-P1", bill.getSourceNo());
        assertEquals(LocalDate.of(2026, 12, 12), bill.getBizDate());
        assertEquals(new BigDecimal("30.00"), bill.getTotalAmount());
        assertEquals(0, BigDecimal.ZERO.compareTo(bill.getSettledAmount()));
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), bill.getStatus());
        assertEquals("采购发票[INV-P1]与入库单差异调整", bill.getRemark());
        // 幂等：已存在则返回原单
        assertEquals(bill.getId(), apBillService.createPurchaseInvoiceAdjustmentBill(invoice,
                new BigDecimal("100.00")).getId());

        // 负数差异（发票少于入库）
        ErpExtApBillDO negative = apBillService.createPurchaseInvoiceAdjustmentBill(
                invoice(78L, "INV-P2", SUPPLIER_ID, new BigDecimal("80.00"), LocalDate.of(2026, 12, 12)),
                new BigDecimal("100.00"));
        assertEquals(new BigDecimal("-20.00"), negative.getTotalAmount());

        // 差异为 0：不生成
        assertNull(apBillService.createPurchaseInvoiceAdjustmentBill(
                invoice(79L, "INV-P3", SUPPLIER_ID, new BigDecimal("100.00"), LocalDate.of(2026, 12, 12)),
                new BigDecimal("100.00")));
        assertEquals(2, billMapper.selectList().size());
    }

    @Test
    public void testCreatePurchaseInvoiceAdjustmentBill_invalid() {
        assertServiceException(() -> apBillService.createPurchaseInvoiceAdjustmentBill(null, BigDecimal.TEN),
                FINANCE_PARAM_REQUIRED);
        assertServiceException(() -> apBillService.createPurchaseInvoiceAdjustmentBill(
                ErpExtInvoiceDO.builder().invoiceNo("INV-X").amount(BigDecimal.TEN).build(), BigDecimal.TEN),
                FINANCE_PARAM_REQUIRED);
        ErpExtInvoiceDO invoice = invoice(80L, "INV-P4", SUPPLIER_ID, BigDecimal.TEN, LocalDate.of(2026, 12, 12));
        assertServiceException(() -> apBillService.createPurchaseInvoiceAdjustmentBill(invoice, null),
                AP_BILL_SOURCE_AMOUNT_INVALID);
        ErpExtInvoiceDO noAmount = invoice(81L, "INV-P5", SUPPLIER_ID, null, LocalDate.of(2026, 12, 12));
        assertServiceException(() -> apBillService.createPurchaseInvoiceAdjustmentBill(noAmount, BigDecimal.TEN),
                AP_BILL_SOURCE_AMOUNT_INVALID);
    }

    // ========== 查询与账龄 ==========

    @Test
    public void testGetBill_validationAndPage() {
        assertServiceException(() -> apBillService.getBill(null), AP_BILL_NOT_EXISTS);
        assertServiceException(() -> apBillService.getBill(999L), AP_BILL_NOT_EXISTS);

        insertBill("AP-A", SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 1), new BigDecimal("10.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AP-B", SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 2), new BigDecimal("20.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AP-C", OTHER_SUPPLIER_ID, ErpExtApBillSourceTypeEnum.PURCHASE_IN.getType(), 66L,
                LocalDate.of(2026, 12, 3), new BigDecimal("30.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);

        ErpExtApBillPageReqVO reqVO = new ErpExtApBillPageReqVO();
        PageResult<ErpExtApBillDO> all = apBillService.getBillPage(reqVO);
        assertEquals(3L, all.getTotal());

        reqVO.setSupplierId(SUPPLIER_ID);
        assertEquals(2L, apBillService.getBillPage(reqVO).getTotal());

        reqVO.setSupplierId(null);
        reqVO.setSourceType(ErpExtApBillSourceTypeEnum.PURCHASE_IN.getType());
        assertEquals(1L, apBillService.getBillPage(reqVO).getTotal());

        reqVO.setSourceType(null);
        reqVO.setBillNo("AP-B");
        PageResult<ErpExtApBillDO> byNo = apBillService.getBillPage(reqVO);
        assertEquals(1L, byNo.getTotal());
        assertEquals("AP-B", byNo.getList().get(0).getBillNo());
    }

    @Test
    public void testGetAging_bucketsAndNames() {
        LocalDate asOf = LocalDate.of(2026, 12, 15);
        insertBill("AP-1", SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 10), new BigDecimal("100.00"), new BigDecimal("20.00"),
                ErpExtBillStatusEnum.PARTIAL);
        insertBill("AP-2", SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 10, 1), new BigDecimal("50.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AP-3", SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 1), new BigDecimal("30.00"), new BigDecimal("30.00"),
                ErpExtBillStatusEnum.SETTLED);
        insertBill("AP-4", SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 1), new BigDecimal("10.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.VOID);
        insertBill("AP-5", OTHER_SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 6, 1), new BigDecimal("200.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AP-6", OTHER_SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 8, 1), new BigDecimal("40.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AP-7", OTHER_SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 11, 1), new BigDecimal("25.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AP-8", OTHER_SUPPLIER_ID, ErpExtApBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 20), new BigDecimal("15.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        when(supplierService.getSupplierList(anyList())).thenReturn(Arrays.asList(
                supplier(SUPPLIER_ID, "供应商A"), supplier(OTHER_SUPPLIER_ID, "供应商B")));

        ErpExtAgingRespVO aging = apBillService.getAging(asOf, null);

        assertEquals(asOf, aging.getAsOfDate());
        assertEquals(2, aging.getRows().size());
        ErpExtAgingRespVO.Row row1 = aging.getRows().get(0);
        assertEquals(SUPPLIER_ID, row1.getPartyId());
        assertEquals("供应商A", row1.getPartyName());
        assertEquals(2L, row1.getBillCount());
        assertEquals(new BigDecimal("130.00"), row1.getTotalRemaining());
        assertEquals(new BigDecimal("80.00"), row1.getWithin30());
        assertEquals(0, BigDecimal.ZERO.compareTo(row1.getDays31To60()));
        assertEquals(new BigDecimal("50.00"), row1.getDays61To90());
        assertEquals(0, BigDecimal.ZERO.compareTo(row1.getDays91To180()));
        assertEquals(0, BigDecimal.ZERO.compareTo(row1.getOver180()));

        ErpExtAgingRespVO.Row row2 = aging.getRows().get(1);
        assertEquals(OTHER_SUPPLIER_ID, row2.getPartyId());
        assertEquals("供应商B", row2.getPartyName());
        assertEquals(4L, row2.getBillCount());
        assertEquals(new BigDecimal("280.00"), row2.getTotalRemaining());
        assertEquals(new BigDecimal("15.00"), row2.getWithin30());
        assertEquals(new BigDecimal("25.00"), row2.getDays31To60());
        assertEquals(0, BigDecimal.ZERO.compareTo(row2.getDays61To90()));
        assertEquals(new BigDecimal("40.00"), row2.getDays91To180());
        assertEquals(new BigDecimal("200.00"), row2.getOver180());

        ErpExtAgingRespVO filtered = apBillService.getAging(asOf, OTHER_SUPPLIER_ID);
        assertEquals(1, filtered.getRows().size());
        assertEquals(OTHER_SUPPLIER_ID, filtered.getRows().get(0).getPartyId());
    }

    @Test
    public void testGetAging_emptyAndDefaultDate() {
        ErpExtAgingRespVO aging = apBillService.getAging(null, null);
        assertEquals(LocalDate.now(), aging.getAsOfDate());
        assertTrue(aging.getRows().isEmpty());
    }

    // ========== 测试数据 ==========

    private ErpExtApBillDO insertBill(String billNo, Long supplierId, Integer sourceType, Long sourceId,
                                      LocalDate bizDate, BigDecimal total, BigDecimal settled,
                                      ErpExtBillStatusEnum status) {
        ErpExtApBillDO bill = ErpExtApBillDO.builder()
                .billNo(billNo)
                .supplierId(supplierId)
                .sourceType(sourceType)
                .sourceId(sourceId)
                .bizDate(bizDate)
                .totalAmount(total)
                .settledAmount(settled)
                .status(status.getStatus())
                .build();
        billMapper.insert(bill);
        return bill;
    }

    private static ErpExtInvoiceDO invoice(Long id, String invoiceNo, Long supplierId, BigDecimal amount,
                                           LocalDate date) {
        return ErpExtInvoiceDO.builder().id(id).invoiceNo(invoiceNo).direction(2)
                .invoiceDate(date).partyId(supplierId).amount(amount).taxAmount(BigDecimal.ZERO)
                .linkType(0).build();
    }

    private static ErpSupplierDO supplier(Long id, String name) {
        ErpSupplierDO supplier = new ErpSupplierDO();
        supplier.setId(id);
        supplier.setName(name);
        return supplier;
    }

}
