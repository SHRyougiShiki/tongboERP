package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpCustomerDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.sale.ErpCustomerService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOutService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleReturnService;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAgingRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillManualReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtArBillMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtInvoiceMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtArBillSourceTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtInvoiceDirectionEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtInvoiceLinkTypeEnum;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtBizParamService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_BIZ_DATE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_CUSTOMER_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_MANUAL_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_SOURCE_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_SOURCE_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_SOURCE_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BILL_SOURCE_HAS_INVOICE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BILL_SOURCE_HAS_SETTLED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_PARAM_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_REMARK_TOO_LONG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtArBillServiceImpl} 的单元测试类
 */
@Import(ErpExtArBillServiceImpl.class)
public class ErpExtArBillServiceImplTest extends BaseDbUnitTest {

    private static final Long CUSTOMER_ID = 5L;
    private static final Long OTHER_CUSTOMER_ID = 6L;

    @Resource
    private ErpExtArBillService arBillService;

    @Resource
    private ErpExtArBillMapper billMapper;

    @Resource
    private ErpExtInvoiceMapper invoiceMapper;

    @MockitoBean
    private ErpNoRedisDAO noRedisDAO;

    @MockitoBean
    private ErpSaleOutService saleOutService;

    @MockitoBean
    private ErpSaleReturnService saleReturnService;

    @MockitoBean
    private ErpCustomerService customerService;

    @MockitoBean
    private ErpExtBizParamService bizParamService;

    private final AtomicInteger seq = new AtomicInteger();

    @BeforeEach
    public void setUp() {
        when(noRedisDAO.generate(ErpExtArBillServiceImpl.BILL_NO_PREFIX))
                .thenAnswer(invocation -> "AR" + seq.incrementAndGet());
        when(bizParamService.getString(ErpExtBizParamEnum.REVENUE_CONFIRM_TIMING.getKey())).thenReturn("OUT");
    }

    // ========== 手工应收单 ==========

    @Test
    public void testManualCreate_success() {
        ErpExtArBillManualReqVO reqVO = new ErpExtArBillManualReqVO();
        reqVO.setCustomerId(CUSTOMER_ID);
        reqVO.setBizDate(LocalDate.of(2026, 11, 1));
        reqVO.setTotalAmount(new BigDecimal("100.005"));
        reqVO.setRemark("  手工调整  ");

        Long id = arBillService.manualCreate(reqVO);

        assertNotNull(id);
        verify(customerService).validateCustomer(CUSTOMER_ID);
        ErpExtArBillDO bill = billMapper.selectById(id);
        assertEquals("AR1", bill.getBillNo());
        assertEquals(CUSTOMER_ID, bill.getCustomerId());
        assertEquals(ErpExtArBillSourceTypeEnum.MANUAL.getType(), bill.getSourceType());
        assertNull(bill.getSourceId());
        assertEquals(LocalDate.of(2026, 11, 1), bill.getBizDate());
        assertEquals(new BigDecimal("100.01"), bill.getTotalAmount());
        assertEquals(0, BigDecimal.ZERO.compareTo(bill.getSettledAmount()));
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), bill.getStatus());
        assertEquals("手工调整", bill.getRemark());
    }

    @Test
    public void testManualCreate_validationErrors() {
        assertServiceException(() -> arBillService.manualCreate(null), FINANCE_PARAM_REQUIRED);

        ErpExtArBillManualReqVO reqVO = new ErpExtArBillManualReqVO();
        reqVO.setBizDate(LocalDate.of(2026, 11, 1));
        reqVO.setTotalAmount(BigDecimal.TEN);
        assertServiceException(() -> arBillService.manualCreate(reqVO), AR_BILL_CUSTOMER_REQUIRED);

        reqVO.setCustomerId(CUSTOMER_ID);
        reqVO.setBizDate(null);
        assertServiceException(() -> arBillService.manualCreate(reqVO), AR_BILL_BIZ_DATE_REQUIRED);

        reqVO.setBizDate(LocalDate.of(2026, 11, 1));
        reqVO.setTotalAmount(null);
        assertServiceException(() -> arBillService.manualCreate(reqVO), AR_BILL_MANUAL_AMOUNT_INVALID);
        reqVO.setTotalAmount(BigDecimal.ZERO);
        assertServiceException(() -> arBillService.manualCreate(reqVO), AR_BILL_MANUAL_AMOUNT_INVALID);

        reqVO.setTotalAmount(BigDecimal.TEN);
        reqVO.setRemark("错".repeat(501));
        assertServiceException(() -> arBillService.manualCreate(reqVO), FINANCE_REMARK_TOO_LONG);
        assertEquals(0, billMapper.selectList().size());
        verify(customerService, never()).validateCustomer(any());
    }

    // ========== 由销售出库/退货生成 ==========

    @Test
    public void testGenerateFromSaleOut_successAndIdempotent() {
        ErpSaleOutDO saleOut = ErpSaleOutDO.builder().id(100L).no("XSCK001")
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID)
                .outTime(LocalDateTime.of(2026, 12, 15, 10, 0))
                .totalPrice(new BigDecimal("45.20")).build();
        when(saleOutService.getSaleOut(100L)).thenReturn(saleOut);

        Long id = arBillService.generateFromSaleOut(100L);
        Long secondId = arBillService.generateFromSaleOut(100L);

        assertEquals(id, secondId);
        ErpExtArBillDO bill = billMapper.selectById(id);
        assertEquals("AR1", bill.getBillNo());
        assertEquals(CUSTOMER_ID, bill.getCustomerId());
        assertEquals(ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), bill.getSourceType());
        assertEquals(100L, bill.getSourceId());
        assertEquals("XSCK001", bill.getSourceNo());
        assertEquals(LocalDate.of(2026, 12, 15), bill.getBizDate());
        assertEquals(new BigDecimal("45.20"), bill.getTotalAmount());
        assertEquals(0, BigDecimal.ZERO.compareTo(bill.getSettledAmount()));
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), bill.getStatus());
        verify(noRedisDAO).generate(ErpExtArBillServiceImpl.BILL_NO_PREFIX);
    }

    @Test
    public void testGenerateFromSaleOut_invalidSource() {
        assertServiceException(() -> arBillService.generateFromSaleOut(null), AR_BILL_SOURCE_NOT_EXISTS);
        assertServiceException(() -> arBillService.generateFromSaleOut(100L), AR_BILL_SOURCE_NOT_EXISTS);

        when(saleOutService.getSaleOut(100L)).thenReturn(ErpSaleOutDO.builder().id(100L)
                .status(ErpAuditStatus.PROCESS.getStatus()).totalPrice(BigDecimal.TEN).build());
        assertServiceException(() -> arBillService.generateFromSaleOut(100L), AR_BILL_SOURCE_STATUS_INVALID);

        when(saleOutService.getSaleOut(101L)).thenReturn(ErpSaleOutDO.builder().id(101L)
                .status(ErpAuditStatus.APPROVE.getStatus()).totalPrice(null).build());
        assertServiceException(() -> arBillService.generateFromSaleOut(101L), AR_BILL_SOURCE_AMOUNT_INVALID);

        when(saleOutService.getSaleOut(102L)).thenReturn(ErpSaleOutDO.builder().id(102L)
                .status(ErpAuditStatus.APPROVE.getStatus()).totalPrice(BigDecimal.ZERO).build());
        assertServiceException(() -> arBillService.generateFromSaleOut(102L), AR_BILL_SOURCE_AMOUNT_INVALID);
        assertEquals(0, billMapper.selectList().size());
    }

    @Test
    public void testGenerateFromSaleReturn_negativeAmountAndIdempotent() {
        ErpSaleReturnDO saleReturn = ErpSaleReturnDO.builder().id(200L).no("XSTH001")
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID)
                .returnTime(LocalDateTime.of(2026, 12, 14, 9, 30))
                .totalPrice(new BigDecimal("10.00")).build();
        when(saleReturnService.getSaleReturn(200L)).thenReturn(saleReturn);

        Long id = arBillService.generateFromSaleReturn(200L);
        assertEquals(id, arBillService.generateFromSaleReturn(200L));

        ErpExtArBillDO bill = billMapper.selectById(id);
        assertEquals(CUSTOMER_ID, bill.getCustomerId());
        assertEquals(ErpExtArBillSourceTypeEnum.SALE_RETURN.getType(), bill.getSourceType());
        assertEquals(200L, bill.getSourceId());
        assertEquals("XSTH001", bill.getSourceNo());
        assertEquals(LocalDate.of(2026, 12, 14), bill.getBizDate());
        assertEquals(new BigDecimal("-10.00"), bill.getTotalAmount());
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), bill.getStatus());

        assertServiceException(() -> arBillService.generateFromSaleReturn(null), AR_BILL_SOURCE_NOT_EXISTS);
        assertServiceException(() -> arBillService.generateFromSaleReturn(201L), AR_BILL_SOURCE_NOT_EXISTS);

        when(saleReturnService.getSaleReturn(202L)).thenReturn(ErpSaleReturnDO.builder().id(202L)
                .status(ErpAuditStatus.PROCESS.getStatus()).totalPrice(BigDecimal.TEN).build());
        assertServiceException(() -> arBillService.generateFromSaleReturn(202L), AR_BILL_SOURCE_STATUS_INVALID);

        when(saleReturnService.getSaleReturn(203L)).thenReturn(ErpSaleReturnDO.builder().id(203L)
                .status(ErpAuditStatus.APPROVE.getStatus()).totalPrice(BigDecimal.ZERO).build());
        assertServiceException(() -> arBillService.generateFromSaleReturn(203L), AR_BILL_SOURCE_AMOUNT_INVALID);
    }

    // ========== 销售出库审核/反审核联动 ==========

    @Test
    public void testCreateBillOnSaleOutApproved_timingBranches() {
        arBillService.createBillOnSaleOutApproved(null);
        verify(noRedisDAO, never()).generate(any());

        when(saleOutService.getSaleOut(100L)).thenReturn(ErpSaleOutDO.builder().id(100L).no("XSCK001")
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID)
                .totalPrice(new BigDecimal("20.00")).build());
        when(saleOutService.getSaleOut(101L)).thenReturn(ErpSaleOutDO.builder().id(101L).no("XSCK002")
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID)
                .totalPrice(new BigDecimal("30.00")).build());

        // OUT 模式：出库审核生成应收单
        arBillService.createBillOnSaleOutApproved(100L);
        assertNotNull(arBillService.getActiveBillBySource(
                ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 100L));

        // INVOICE 模式：出库审核不生成应收单
        when(bizParamService.getString(ErpExtBizParamEnum.REVENUE_CONFIRM_TIMING.getKey())).thenReturn("invoice");
        arBillService.createBillOnSaleOutApproved(101L);
        assertNull(arBillService.getActiveBillBySource(
                ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 101L));
        assertEquals(1, billMapper.selectList().size());
    }

    @Test
    public void testCreateBillForInvoice() {
        ErpExtInvoiceDO invoice = insertInvoice("INV001", ErpExtInvoiceDirectionEnum.SALES,
                CUSTOMER_ID, new BigDecimal("113.00"), LocalDateTime.of(2026, 12, 15, 11, 0).toLocalDate(),
                ErpExtInvoiceLinkTypeEnum.NONE, null);

        ErpExtArBillDO bill = arBillService.createBillForInvoice(invoice);
        ErpExtArBillDO again = arBillService.createBillForInvoice(invoice);

        assertEquals(bill.getId(), again.getId());
        assertEquals(ErpExtArBillSourceTypeEnum.SALE_INVOICE.getType(), bill.getSourceType());
        assertEquals(invoice.getId(), bill.getSourceId());
        assertEquals("INV001", bill.getSourceNo());
        assertEquals(CUSTOMER_ID, bill.getCustomerId());
        assertEquals(LocalDate.of(2026, 12, 15), bill.getBizDate());
        assertEquals(new BigDecimal("113.00"), bill.getTotalAmount());
        assertEquals("销项发票[INV001]确认应收", bill.getRemark());
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), bill.getStatus());

        assertServiceException(() -> arBillService.createBillForInvoice(null), FINANCE_PARAM_REQUIRED);
        assertServiceException(() -> arBillService.createBillForInvoice(
                ErpExtInvoiceDO.builder().invoiceNo("INV002").amount(BigDecimal.ZERO).build()), FINANCE_PARAM_REQUIRED);
        ErpExtInvoiceDO zero = insertInvoice("INV003", ErpExtInvoiceDirectionEnum.SALES,
                CUSTOMER_ID, BigDecimal.ZERO, LocalDate.of(2026, 12, 15), ErpExtInvoiceLinkTypeEnum.NONE, null);
        assertServiceException(() -> arBillService.createBillForInvoice(zero), AR_BILL_SOURCE_AMOUNT_INVALID);
    }

    @Test
    public void testGetActiveBillBySource() {
        assertNull(arBillService.getActiveBillBySource(null, 1L));
        assertNull(arBillService.getActiveBillBySource(1, null));
        assertNull(arBillService.getActiveBillBySource(ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 999L));

        ErpExtArBillDO bill = insertBill("AR-X", CUSTOMER_ID, ErpExtArBillSourceTypeEnum.SALE_OUT.getType(),
                100L, LocalDate.of(2026, 12, 1), new BigDecimal("10.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);
        assertEquals(bill.getId(), arBillService.getActiveBillBySource(
                ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 100L).getId());
    }

    @Test
    public void testHandleSaleOutUnapprove_voidsUnsettledBillThenRegenerate() {
        arBillService.handleSaleOutUnapprove(null);
        arBillService.handleSaleOutUnapprove(999L);
        assertEquals(0, billMapper.selectList().size());

        ErpExtArBillDO oldBill = insertBill("AR-OLD", CUSTOMER_ID, ErpExtArBillSourceTypeEnum.SALE_OUT.getType(),
                100L, LocalDate.of(2026, 12, 1), new BigDecimal("40.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);

        arBillService.handleSaleOutUnapprove(100L);

        assertEquals(ErpExtBillStatusEnum.VOID.getStatus(), billMapper.selectById(oldBill.getId()).getStatus());
        assertNull(arBillService.getActiveBillBySource(ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 100L));

        // 作废后重新生成新单，旧单保持作废
        when(saleOutService.getSaleOut(100L)).thenReturn(ErpSaleOutDO.builder().id(100L).no("XSCK001")
                .status(ErpAuditStatus.APPROVE.getStatus()).customerId(CUSTOMER_ID)
                .totalPrice(new BigDecimal("40.00")).build());
        Long newId = arBillService.generateFromSaleOut(100L);
        assertNotEquals(oldBill.getId(), newId);
        assertEquals(ErpExtBillStatusEnum.VOID.getStatus(), billMapper.selectById(oldBill.getId()).getStatus());
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), billMapper.selectById(newId).getStatus());
    }

    @Test
    public void testHandleSaleOutUnapprove_rejectsSettledOrInvoiced() {
        ErpExtArBillDO settledBill = insertBill("AR-S", CUSTOMER_ID,
                ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 100L, LocalDate.of(2026, 12, 1),
                new BigDecimal("40.00"), new BigDecimal("10.00"), ErpExtBillStatusEnum.PARTIAL);
        assertServiceException(() -> arBillService.handleSaleOutUnapprove(100L), BILL_SOURCE_HAS_SETTLED);
        assertEquals(ErpExtBillStatusEnum.PARTIAL.getStatus(), billMapper.selectById(settledBill.getId()).getStatus());

        // 有未核销金额但已登记关联发票 → 也拒绝
        ErpExtArBillDO invoiceBill = insertBill("AR-I", CUSTOMER_ID,
                ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 101L, LocalDate.of(2026, 12, 1),
                new BigDecimal("40.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertInvoice("INV-SALE", ErpExtInvoiceDirectionEnum.SALES, CUSTOMER_ID, new BigDecimal("40.00"),
                LocalDate.of(2026, 12, 2), ErpExtInvoiceLinkTypeEnum.SALE_OUT, 101L);
        assertServiceException(() -> arBillService.handleSaleOutUnapprove(101L), BILL_SOURCE_HAS_INVOICE);
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), billMapper.selectById(invoiceBill.getId()).getStatus());
    }

    // ========== 查询与账龄 ==========

    @Test
    public void testGetBill_validationAndPage() {
        assertServiceException(() -> arBillService.getBill(null), AR_BILL_NOT_EXISTS);
        assertServiceException(() -> arBillService.getBill(999L), AR_BILL_NOT_EXISTS);

        insertBill("AR-A", CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 1), new BigDecimal("10.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AR-B", CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 2), new BigDecimal("20.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AR-C", OTHER_CUSTOMER_ID, ErpExtArBillSourceTypeEnum.SALE_OUT.getType(), 55L,
                LocalDate.of(2026, 12, 3), new BigDecimal("30.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);

        ErpExtArBillPageReqVO reqVO = new ErpExtArBillPageReqVO();
        PageResult<ErpExtArBillDO> all = arBillService.getBillPage(reqVO);
        assertEquals(3L, all.getTotal());

        reqVO.setCustomerId(CUSTOMER_ID);
        PageResult<ErpExtArBillDO> byCustomer = arBillService.getBillPage(reqVO);
        assertEquals(2L, byCustomer.getTotal());

        reqVO.setCustomerId(null);
        reqVO.setSourceType(ErpExtArBillSourceTypeEnum.SALE_OUT.getType());
        assertEquals(1L, arBillService.getBillPage(reqVO).getTotal());

        reqVO.setSourceType(null);
        reqVO.setBillNo("AR-B");
        PageResult<ErpExtArBillDO> byNo = arBillService.getBillPage(reqVO);
        assertEquals(1L, byNo.getTotal());
        assertEquals("AR-B", byNo.getList().get(0).getBillNo());
    }

    @Test
    public void testGetAging_bucketsAndNames() {
        LocalDate asOf = LocalDate.of(2026, 12, 15);
        // 客户 1：未到期/30 天内 80 + 61-90 天 50；已结清与已作废不计
        insertBill("AR-1", CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 10), new BigDecimal("100.00"), new BigDecimal("20.00"),
                ErpExtBillStatusEnum.PARTIAL);
        insertBill("AR-2", CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 10, 1), new BigDecimal("50.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AR-3", CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 1), new BigDecimal("30.00"), new BigDecimal("30.00"),
                ErpExtBillStatusEnum.SETTLED);
        insertBill("AR-4", CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 1), new BigDecimal("10.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.VOID);
        // 客户 2：180 天以上 200 + 91-180 天 40 + 31-60 天 25 + 未来日期归入 30 天内 15
        insertBill("AR-5", OTHER_CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 6, 1), new BigDecimal("200.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AR-6", OTHER_CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 8, 1), new BigDecimal("40.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AR-7", OTHER_CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 11, 1), new BigDecimal("25.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        insertBill("AR-8", OTHER_CUSTOMER_ID, ErpExtArBillSourceTypeEnum.MANUAL.getType(), null,
                LocalDate.of(2026, 12, 20), new BigDecimal("15.00"), BigDecimal.ZERO, ErpExtBillStatusEnum.OPEN);
        when(customerService.getCustomerList(anyList())).thenReturn(Arrays.asList(
                customer(CUSTOMER_ID, "客户A"), customer(OTHER_CUSTOMER_ID, "客户B")));

        ErpExtAgingRespVO aging = arBillService.getAging(asOf, null);

        assertEquals(asOf, aging.getAsOfDate());
        assertEquals(2, aging.getRows().size());
        ErpExtAgingRespVO.Row row1 = aging.getRows().get(0);
        assertEquals(CUSTOMER_ID, row1.getPartyId());
        assertEquals("客户A", row1.getPartyName());
        assertEquals(2L, row1.getBillCount());
        assertEquals(new BigDecimal("130.00"), row1.getTotalRemaining());
        assertEquals(new BigDecimal("80.00"), row1.getWithin30());
        assertEquals(0, BigDecimal.ZERO.compareTo(row1.getDays31To60()));
        assertEquals(new BigDecimal("50.00"), row1.getDays61To90());
        assertEquals(0, BigDecimal.ZERO.compareTo(row1.getDays91To180()));
        assertEquals(0, BigDecimal.ZERO.compareTo(row1.getOver180()));

        ErpExtAgingRespVO.Row row2 = aging.getRows().get(1);
        assertEquals(OTHER_CUSTOMER_ID, row2.getPartyId());
        assertEquals("客户B", row2.getPartyName());
        assertEquals(4L, row2.getBillCount());
        assertEquals(new BigDecimal("280.00"), row2.getTotalRemaining());
        assertEquals(new BigDecimal("15.00"), row2.getWithin30());
        assertEquals(new BigDecimal("25.00"), row2.getDays31To60());
        assertEquals(0, BigDecimal.ZERO.compareTo(row2.getDays61To90()));
        assertEquals(new BigDecimal("40.00"), row2.getDays91To180());
        assertEquals(new BigDecimal("200.00"), row2.getOver180());

        // 指定客户只返回该客户；客户名缺失时不抛异常
        when(customerService.getCustomerList(anyList())).thenReturn(null);
        ErpExtAgingRespVO filtered = arBillService.getAging(asOf, CUSTOMER_ID);
        assertEquals(1, filtered.getRows().size());
        assertEquals(CUSTOMER_ID, filtered.getRows().get(0).getPartyId());
        assertNull(filtered.getRows().get(0).getPartyName());
    }

    @Test
    public void testGetAging_emptyAndDefaultDate() {
        when(customerService.getCustomerList(anyList())).thenReturn(null);
        ErpExtAgingRespVO aging = arBillService.getAging(null, null);
        assertEquals(LocalDate.now(), aging.getAsOfDate());
        assertTrue(aging.getRows().isEmpty());
    }

    // ========== 测试数据 ==========

    private ErpExtArBillDO insertBill(String billNo, Long customerId, Integer sourceType, Long sourceId,
                                      LocalDate bizDate, BigDecimal total, BigDecimal settled,
                                      ErpExtBillStatusEnum status) {
        ErpExtArBillDO bill = ErpExtArBillDO.builder()
                .billNo(billNo)
                .customerId(customerId)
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

    private ErpExtInvoiceDO insertInvoice(String invoiceNo, ErpExtInvoiceDirectionEnum direction, Long partyId,
                                      BigDecimal amount, LocalDate date, ErpExtInvoiceLinkTypeEnum linkType,
                                      Long linkId) {
        ErpExtInvoiceDO invoice = ErpExtInvoiceDO.builder()
                .invoiceNo(invoiceNo)
                .direction(direction.getType())
                .invoiceDate(date)
                .partyId(partyId)
                .amount(amount)
                .taxAmount(BigDecimal.ZERO)
                .linkType(linkType.getType())
                .linkId(linkId)
                .build();
        invoiceMapper.insert(invoice);
        return invoice;
    }

    private static ErpCustomerDO customer(Long id, String name) {
        ErpCustomerDO customer = new ErpCustomerDO();
        customer.setId(id);
        customer.setName(name);
        return customer;
    }

}
