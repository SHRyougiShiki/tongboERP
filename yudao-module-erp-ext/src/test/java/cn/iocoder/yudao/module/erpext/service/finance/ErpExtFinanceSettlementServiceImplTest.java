package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentSaveReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinancePaymentDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinancePaymentItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceReceiptItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFinancePaymentMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFinanceReceiptMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.finance.ErpAccountService;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinancePaymentService;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinanceReceiptService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseInService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseReturnService;
import cn.iocoder.yudao.module.erp.service.purchase.ErpSupplierService;
import cn.iocoder.yudao.module.erp.service.sale.ErpCustomerService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOutService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleReturnService;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAdvancePaymentSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAdvanceReceiptSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.service.common.ErpExtFinanceSourceRepairService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ADVANCE_ACCOUNT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ADVANCE_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ADVANCE_PARTY_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ADVANCE_TIME_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_PARAM_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_ITEM_PARTY_MISMATCH;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_ITEM_SOURCE_NOT_APPROVED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_ITEM_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_SELF_APPROVE_FORBIDDEN;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.RECEIPT_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_RECEIPT_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtFinanceSettlementServiceImpl} 的单元测试类
 */
public class ErpExtFinanceSettlementServiceImplTest extends BaseMockitoUnitTest {

    private static final Long OPERATOR_ID = 2L;
    private static final Long CREATOR_ID = 1L;
    private static final LocalDate WRITE_OFF_DATE = LocalDate.of(2026, 12, 10);

    @InjectMocks
    private ErpExtFinanceSettlementServiceImpl settlementService;

    @Mock
    private ErpFinanceReceiptService financeReceiptService;
    @Mock
    private ErpFinancePaymentService financePaymentService;
    @Mock
    private ErpFinanceReceiptMapper financeReceiptMapper;
    @Mock
    private ErpFinancePaymentMapper financePaymentMapper;
    @Mock
    private ErpNoRedisDAO noRedisDAO;
    @Mock
    private ErpCustomerService customerService;
    @Mock
    private ErpSupplierService supplierService;
    @Mock
    private ErpAccountService accountService;
    @Mock
    private ErpSaleOutService saleOutService;
    @Mock
    private ErpSaleReturnService saleReturnService;
    @Mock
    private ErpPurchaseInService purchaseInService;
    @Mock
    private ErpPurchaseReturnService purchaseReturnService;
    @Mock
    private ErpExtArBillService arBillService;
    @Mock
    private ErpExtApBillService apBillService;
    @Mock
    private ErpExtWriteoffService writeoffService;
    @Mock
    private ErpExtFinanceSourceRepairService sourceRepairService;

    // ========== 收付款单创建/修改包装 ==========

    @Test
    public void testCreateReceipt_repairsSourcesThenDelegates() {
        ErpFinanceReceiptSaveReqVO reqVO = new ErpFinanceReceiptSaveReqVO();
        reqVO.setItems(Arrays.asList(receiptItem(21, 100L, "45.20"), null, receiptItem(22, 200L, "-5.00")));
        when(financeReceiptService.createFinanceReceipt(reqVO)).thenReturn(99L);

        Long id = settlementService.createReceipt(reqVO);

        assertEquals(99L, id);
        verify(sourceRepairService).repairReceiptSource(21, 100L);
        verify(sourceRepairService).repairReceiptSource(22, 200L);
        verify(financeReceiptService).createFinanceReceipt(reqVO);
        assertServiceException(() -> settlementService.createReceipt(null), FINANCE_PARAM_REQUIRED);
    }

    @Test
    public void testUpdateReceipt_repairsSourcesThenDelegates() {
        ErpFinanceReceiptSaveReqVO reqVO = new ErpFinanceReceiptSaveReqVO();
        reqVO.setId(11L);
        reqVO.setItems(Collections.singletonList(receiptItem(21, 100L, "45.20")));

        settlementService.updateReceipt(reqVO);

        verify(sourceRepairService).repairReceiptSource(21, 100L);
        verify(financeReceiptService).updateFinanceReceipt(reqVO);
        assertServiceException(() -> settlementService.updateReceipt(null), FINANCE_PARAM_REQUIRED);
    }

    @Test
    public void testCreateAndUpdatePayment_repairsSourcesThenDelegates() {
        ErpFinancePaymentSaveReqVO createReq = new ErpFinancePaymentSaveReqVO();
        createReq.setItems(Arrays.asList(paymentItem(11, 300L, "113.00"), null,
                paymentItem(12, 400L, "-11.30")));
        when(financePaymentService.createFinancePayment(createReq)).thenReturn(88L);

        assertEquals(88L, settlementService.createPayment(createReq));
        verify(sourceRepairService).repairPaymentSource(11, 300L);
        verify(sourceRepairService).repairPaymentSource(12, 400L);
        verify(financePaymentService).createFinancePayment(createReq);

        ErpFinancePaymentSaveReqVO updateReq = new ErpFinancePaymentSaveReqVO();
        updateReq.setId(22L);
        updateReq.setItems(Collections.singletonList(paymentItem(11, 300L, "113.00")));
        settlementService.updatePayment(updateReq);
        verify(financePaymentService).updateFinancePayment(updateReq);
        assertServiceException(() -> settlementService.createPayment(null), FINANCE_PARAM_REQUIRED);
        assertServiceException(() -> settlementService.updatePayment(null), FINANCE_PARAM_REQUIRED);
    }

    // ========== 预收款/预付款 ==========

    @Test
    public void testCreateAdvanceReceipt_success() {
        ErpExtAdvanceReceiptSaveReqVO reqVO = new ErpExtAdvanceReceiptSaveReqVO();
        reqVO.setReceiptTime(LocalDateTime.of(2026, 12, 10, 8, 0));
        reqVO.setFinanceUserId(3L);
        reqVO.setCustomerId(1L);
        reqVO.setAccountId(2L);
        reqVO.setAmount(new BigDecimal("100.005"));
        reqVO.setRemark("  预收定金  ");
        when(noRedisDAO.generate(ErpNoRedisDAO.FINANCE_RECEIPT_NO_PREFIX)).thenReturn("SKD001");
        doAnswer(invocation -> {
            ErpFinanceReceiptDO receipt = invocation.getArgument(0);
            receipt.setId(77L);
            return 1;
        }).when(financeReceiptMapper).insert(any(ErpFinanceReceiptDO.class));

        Long id = settlementService.createAdvanceReceipt(reqVO);

        assertEquals(77L, id);
        verify(customerService).validateCustomer(1L);
        verify(accountService).validateAccount(2L);
        ArgumentCaptor<ErpFinanceReceiptDO> captor = ArgumentCaptor.forClass(ErpFinanceReceiptDO.class);
        verify(financeReceiptMapper).insert(captor.capture());
        ErpFinanceReceiptDO receipt = captor.getValue();
        assertEquals("SKD001", receipt.getNo());
        assertEquals(ErpAuditStatus.PROCESS.getStatus(), receipt.getStatus());
        assertEquals(LocalDateTime.of(2026, 12, 10, 8, 0), receipt.getReceiptTime());
        assertEquals(3L, receipt.getFinanceUserId());
        assertEquals(1L, receipt.getCustomerId());
        assertEquals(2L, receipt.getAccountId());
        assertEquals(new BigDecimal("100.01"), receipt.getTotalPrice());
        assertEquals(0, BigDecimal.ZERO.compareTo(receipt.getDiscountPrice()));
        assertEquals(new BigDecimal("100.01"), receipt.getReceiptPrice());
        assertEquals("预收定金", receipt.getRemark());
    }

    @Test
    public void testCreateAdvanceReceipt_validationErrors() {
        assertServiceException(() -> settlementService.createAdvanceReceipt(null), FINANCE_PARAM_REQUIRED);

        ErpExtAdvanceReceiptSaveReqVO reqVO = new ErpExtAdvanceReceiptSaveReqVO();
        reqVO.setReceiptTime(LocalDateTime.of(2026, 12, 10, 8, 0));
        reqVO.setAccountId(2L);
        reqVO.setAmount(BigDecimal.TEN);
        assertServiceException(() -> settlementService.createAdvanceReceipt(reqVO), ADVANCE_PARTY_REQUIRED);

        reqVO.setCustomerId(1L);
        reqVO.setAccountId(null);
        assertServiceException(() -> settlementService.createAdvanceReceipt(reqVO), ADVANCE_ACCOUNT_REQUIRED);

        reqVO.setAccountId(2L);
        reqVO.setReceiptTime(null);
        assertServiceException(() -> settlementService.createAdvanceReceipt(reqVO), ADVANCE_TIME_REQUIRED);

        reqVO.setReceiptTime(LocalDateTime.of(2026, 12, 10, 8, 0));
        reqVO.setAmount(null);
        assertServiceException(() -> settlementService.createAdvanceReceipt(reqVO), ADVANCE_AMOUNT_INVALID);
        reqVO.setAmount(BigDecimal.ZERO);
        assertServiceException(() -> settlementService.createAdvanceReceipt(reqVO), ADVANCE_AMOUNT_INVALID);
        reqVO.setAmount(new BigDecimal("-1"));
        assertServiceException(() -> settlementService.createAdvanceReceipt(reqVO), ADVANCE_AMOUNT_INVALID);

        reqVO.setAmount(BigDecimal.TEN);
        reqVO.setRemark("错".repeat(501));
        assertServiceException(() -> settlementService.createAdvanceReceipt(reqVO), FINANCE_REMARK_TOO_LONG);
        verifyNoInteractions(financeReceiptMapper, customerService, accountService, noRedisDAO);
    }

    @Test
    public void testCreateAdvancePayment_successAndValidation() {
        ErpExtAdvancePaymentSaveReqVO reqVO = new ErpExtAdvancePaymentSaveReqVO();
        reqVO.setPaymentTime(LocalDateTime.of(2026, 12, 11, 9, 0));
        reqVO.setFinanceUserId(4L);
        reqVO.setSupplierId(5L);
        reqVO.setAccountId(6L);
        reqVO.setAmount(new BigDecimal("50.00"));
        when(noRedisDAO.generate(ErpNoRedisDAO.FINANCE_PAYMENT_NO_PREFIX)).thenReturn("FKD001");
        doAnswer(invocation -> {
            ErpFinancePaymentDO payment = invocation.getArgument(0);
            payment.setId(66L);
            return 1;
        }).when(financePaymentMapper).insert(any(ErpFinancePaymentDO.class));

        assertEquals(66L, settlementService.createAdvancePayment(reqVO));

        verify(supplierService).validateSupplier(5L);
        verify(accountService).validateAccount(6L);
        ArgumentCaptor<ErpFinancePaymentDO> captor = ArgumentCaptor.forClass(ErpFinancePaymentDO.class);
        verify(financePaymentMapper).insert(captor.capture());
        ErpFinancePaymentDO payment = captor.getValue();
        assertEquals("FKD001", payment.getNo());
        assertEquals(ErpAuditStatus.PROCESS.getStatus(), payment.getStatus());
        assertEquals(LocalDateTime.of(2026, 12, 11, 9, 0), payment.getPaymentTime());
        assertEquals(4L, payment.getFinanceUserId());
        assertEquals(5L, payment.getSupplierId());
        assertEquals(6L, payment.getAccountId());
        assertEquals(new BigDecimal("50.00"), payment.getTotalPrice());
        assertEquals(0, BigDecimal.ZERO.compareTo(payment.getDiscountPrice()));
        assertEquals(new BigDecimal("50.00"), payment.getPaymentPrice());

        assertServiceException(() -> settlementService.createAdvancePayment(null), FINANCE_PARAM_REQUIRED);
        ErpExtAdvancePaymentSaveReqVO bad = new ErpExtAdvancePaymentSaveReqVO();
        bad.setPaymentTime(LocalDateTime.of(2026, 12, 11, 9, 0));
        bad.setAccountId(6L);
        bad.setAmount(BigDecimal.TEN);
        assertServiceException(() -> settlementService.createAdvancePayment(bad), ADVANCE_PARTY_REQUIRED);
        bad.setSupplierId(5L);
        bad.setAccountId(null);
        assertServiceException(() -> settlementService.createAdvancePayment(bad), ADVANCE_ACCOUNT_REQUIRED);
        bad.setAccountId(6L);
        bad.setPaymentTime(null);
        assertServiceException(() -> settlementService.createAdvancePayment(bad), ADVANCE_TIME_REQUIRED);
        bad.setPaymentTime(LocalDateTime.of(2026, 12, 11, 9, 0));
        bad.setAmount(BigDecimal.ZERO);
        assertServiceException(() -> settlementService.createAdvancePayment(bad), ADVANCE_AMOUNT_INVALID);
        bad.setAmount(BigDecimal.TEN);
        bad.setRemark("错".repeat(501));
        assertServiceException(() -> settlementService.createAdvancePayment(bad), FINANCE_REMARK_TOO_LONG);
    }

    // ========== 收款单审核/反审核 ==========

    @Test
    public void testApproveReceipt_saleOutAndReturnAutoWriteoff() {
        ErpFinanceReceiptDO receipt = receipt(11L, "SKD001", 3L, 3L, LocalDateTime.of(2026, 12, 10, 8, 0),
                ErpAuditStatus.PROCESS, "1");
        when(financeReceiptService.getFinanceReceipt(11L)).thenReturn(receipt);
        when(financeReceiptService.getFinanceReceiptItemListByReceiptId(11L)).thenReturn(Arrays.asList(
                receiptItemDo(1L, 11L, 21, 100L, "45.20"),
                receiptItemDo(2L, 11L, 22, 200L, "-5.00"),
                // 本次收款为 0：校验来源但不核销
                receiptItemDo(3L, 11L, 21, 101L, "0.00")));
        when(saleOutService.getSaleOut(100L)).thenReturn(saleOut(100L, ErpAuditStatus.APPROVE, 3L));
        when(saleOutService.getSaleOut(101L)).thenReturn(saleOut(101L, ErpAuditStatus.APPROVE, 3L));
        when(saleReturnService.getSaleReturn(200L)).thenReturn(saleReturn(200L, ErpAuditStatus.APPROVE, 3L));
        when(arBillService.ensureBillForSaleOut(100L)).thenReturn(ErpExtArBillDO.builder().id(501L).build());
        when(arBillService.ensureBillForSaleOut(101L)).thenReturn(ErpExtArBillDO.builder().id(503L).build());
        when(arBillService.ensureBillForSaleReturn(200L)).thenReturn(ErpExtArBillDO.builder().id(502L).build());

        settlementService.approveReceipt(11L, OPERATOR_ID);

        verify(writeoffService).applyAuto(1, 11L, "SKD001", 1, 501L, new BigDecimal("45.20"),
                WRITE_OFF_DATE, "收款单[SKD001]审核自动核销");
        verify(writeoffService).applyAuto(1, 11L, "SKD001", 1, 502L, new BigDecimal("-5.00"),
                WRITE_OFF_DATE, "收款单[SKD001]审核自动核销");
        verify(writeoffService, never()).applyAuto(any(), any(), any(), any(), eq(503L), any(), any(), any());
        verify(financeReceiptService).updateFinanceReceiptStatus(11L, ErpAuditStatus.APPROVE.getStatus());
    }

    @Test
    public void testApproveReceipt_advanceWithoutItems() {
        ErpFinanceReceiptDO receipt = receipt(11L, "SKD001", 1L, 3L, null, ErpAuditStatus.PROCESS, "1");
        when(financeReceiptService.getFinanceReceipt(11L)).thenReturn(receipt);
        when(financeReceiptService.getFinanceReceiptItemListByReceiptId(11L)).thenReturn(Collections.emptyList());

        settlementService.approveReceipt(11L, OPERATOR_ID);

        verify(financeReceiptService).updateFinanceReceiptStatus(11L, ErpAuditStatus.APPROVE.getStatus());
        verifyNoInteractions(writeoffService);
    }

    @Test
    public void testApproveReceipt_creatorNullAllowed() {
        ErpFinanceReceiptDO receipt = receipt(11L, "SKD001", 1L, 3L, null, ErpAuditStatus.PROCESS, null);
        when(financeReceiptService.getFinanceReceipt(11L)).thenReturn(receipt);
        when(financeReceiptService.getFinanceReceiptItemListByReceiptId(11L)).thenReturn(null);

        settlementService.approveReceipt(11L, OPERATOR_ID);

        verify(financeReceiptService).updateFinanceReceiptStatus(11L, ErpAuditStatus.APPROVE.getStatus());
        verifyNoInteractions(writeoffService);
    }

    @Test
    public void testApproveReceipt_validationAndSelfForbidden() {
        assertServiceException(() -> settlementService.approveReceipt(11L, null), FINANCE_OPERATOR_REQUIRED);
        assertServiceException(() -> settlementService.approveReceipt(11L, OPERATOR_ID), WRITEOFF_RECEIPT_NOT_EXISTS);
        assertServiceException(() -> settlementService.approveReceipt(null, OPERATOR_ID), WRITEOFF_RECEIPT_NOT_EXISTS);

        when(financeReceiptService.getFinanceReceipt(11L)).thenReturn(receipt(11L, "SKD001", 1L, 3L, null,
                ErpAuditStatus.APPROVE, "1"));
        assertServiceException(() -> settlementService.approveReceipt(11L, OPERATOR_ID), RECEIPT_STATUS_INVALID);

        when(financeReceiptService.getFinanceReceipt(12L)).thenReturn(receipt(12L, "SKD002", 1L, 3L, null,
                ErpAuditStatus.PROCESS, String.valueOf(OPERATOR_ID)));
        assertServiceException(() -> settlementService.approveReceipt(12L, OPERATOR_ID),
                RECEIPT_SELF_APPROVE_FORBIDDEN);
        verify(financeReceiptService, never()).updateFinanceReceiptStatus(anyLong(), any());
        verifyNoInteractions(writeoffService);
    }

    @Test
    public void testApproveReceipt_itemValidationErrors() {
        // 来源单据不存在/未审核
        mockReceiptForApproval(11L, receiptItemDo(1L, 11L, 21, 100L, "10.00"));
        assertServiceException(() -> settlementService.approveReceipt(11L, OPERATOR_ID),
                RECEIPT_ITEM_SOURCE_NOT_APPROVED);
        mockReceiptForApproval(11L, receiptItemDo(1L, 11L, 21, 100L, "10.00"));
        when(saleOutService.getSaleOut(100L)).thenReturn(saleOut(100L, ErpAuditStatus.PROCESS, 3L));
        assertServiceException(() -> settlementService.approveReceipt(11L, OPERATOR_ID),
                RECEIPT_ITEM_SOURCE_NOT_APPROVED);
        // 往来单位不一致
        mockReceiptForApproval(11L, receiptItemDo(1L, 11L, 21, 100L, "10.00"));
        when(saleOutService.getSaleOut(100L)).thenReturn(saleOut(100L, ErpAuditStatus.APPROVE, 99L));
        assertServiceException(() -> settlementService.approveReceipt(11L, OPERATOR_ID),
                RECEIPT_ITEM_PARTY_MISMATCH);
        // 销售退货不存在 / 往来单位不一致
        mockReceiptForApproval(11L, receiptItemDo(1L, 11L, 22, 200L, "-10.00"));
        assertServiceException(() -> settlementService.approveReceipt(11L, OPERATOR_ID),
                RECEIPT_ITEM_SOURCE_NOT_APPROVED);
        mockReceiptForApproval(11L, receiptItemDo(1L, 11L, 22, 200L, "-10.00"));
        when(saleReturnService.getSaleReturn(200L)).thenReturn(saleReturn(200L, ErpAuditStatus.APPROVE, 99L));
        assertServiceException(() -> settlementService.approveReceipt(11L, OPERATOR_ID),
                RECEIPT_ITEM_PARTY_MISMATCH);
        // 业务类型不支持（采购入库不能出现在收款单）
        mockReceiptForApproval(11L, receiptItemDo(1L, 11L, 11, 300L, "10.00"));
        assertServiceException(() -> settlementService.approveReceipt(11L, OPERATOR_ID),
                RECEIPT_ITEM_TYPE_INVALID);
        // 本次收款金额为空
        mockReceiptForApproval(11L, receiptItemDo(1L, 11L, 21, 100L, null));
        assertServiceException(() -> settlementService.approveReceipt(11L, OPERATOR_ID),
                WRITEOFF_AMOUNT_INVALID);

        verify(financeReceiptService, never()).updateFinanceReceiptStatus(anyLong(), any());
        verifyNoInteractions(writeoffService);
    }

    @Test
    public void testUnapproveReceipt_successAndValidation() {
        assertServiceException(() -> settlementService.unapproveReceipt(11L, null), FINANCE_OPERATOR_REQUIRED);
        assertServiceException(() -> settlementService.unapproveReceipt(11L, OPERATOR_ID),
                WRITEOFF_RECEIPT_NOT_EXISTS);

        when(financeReceiptService.getFinanceReceipt(12L)).thenReturn(receipt(12L, "SKD002", 1L, 3L, null,
                ErpAuditStatus.PROCESS, "1"));
        assertServiceException(() -> settlementService.unapproveReceipt(12L, OPERATOR_ID), RECEIPT_STATUS_INVALID);

        ErpFinanceReceiptDO approved = receipt(11L, "SKD001", 1L, 3L, null, ErpAuditStatus.APPROVE, "1");
        when(financeReceiptService.getFinanceReceipt(11L)).thenReturn(approved);
        settlementService.unapproveReceipt(11L, OPERATOR_ID);
        verify(writeoffService).reverseByReceipt(1, 11L);
        verify(financeReceiptService).updateFinanceReceiptStatus(11L, ErpAuditStatus.PROCESS.getStatus());
    }

    // ========== 付款单审核/反审核 ==========

    @Test
    public void testApprovePayment_purchaseInAndReturnAutoWriteoff() {
        ErpFinancePaymentDO payment = payment(22L, "FKD001", 4L, 3L, LocalDateTime.of(2026, 12, 11, 9, 0),
                ErpAuditStatus.PROCESS, "1");
        when(financePaymentService.getFinancePayment(22L)).thenReturn(payment);
        when(financePaymentService.getFinancePaymentItemListByPaymentId(22L)).thenReturn(Arrays.asList(
                paymentItemDo(1L, 22L, 11, 300L, "113.00"),
                paymentItemDo(2L, 22L, 12, 400L, "-11.30")));
        when(purchaseInService.getPurchaseIn(300L)).thenReturn(purchaseIn(300L, ErpAuditStatus.APPROVE, 4L));
        when(purchaseReturnService.getPurchaseReturn(400L)).thenReturn(
                purchaseReturn(400L, ErpAuditStatus.APPROVE, 4L));
        when(apBillService.ensureBillForPurchaseIn(300L)).thenReturn(ErpExtApBillDO.builder().id(601L).build());
        when(apBillService.ensureBillForPurchaseReturn(400L)).thenReturn(ErpExtApBillDO.builder().id(602L).build());

        settlementService.approvePayment(22L, OPERATOR_ID);

        verify(writeoffService).applyAuto(2, 22L, "FKD001", 2, 601L, new BigDecimal("113.00"),
                LocalDate.of(2026, 12, 11), "付款单[FKD001]审核自动核销");
        verify(writeoffService).applyAuto(2, 22L, "FKD001", 2, 602L, new BigDecimal("-11.30"),
                LocalDate.of(2026, 12, 11), "付款单[FKD001]审核自动核销");
        verify(financePaymentService).updateFinancePaymentStatus(22L, ErpAuditStatus.APPROVE.getStatus());
    }

    @Test
    public void testApprovePayment_validationAndSelfForbidden() {
        assertServiceException(() -> settlementService.approvePayment(22L, null), FINANCE_OPERATOR_REQUIRED);
        assertServiceException(() -> settlementService.approvePayment(22L, OPERATOR_ID), WRITEOFF_RECEIPT_NOT_EXISTS);

        when(financePaymentService.getFinancePayment(22L)).thenReturn(payment(22L, "FKD001", 4L, 3L, null,
                ErpAuditStatus.APPROVE, "1"));
        assertServiceException(() -> settlementService.approvePayment(22L, OPERATOR_ID), RECEIPT_STATUS_INVALID);

        when(financePaymentService.getFinancePayment(23L)).thenReturn(payment(23L, "FKD002", 4L, 3L, null,
                ErpAuditStatus.PROCESS, String.valueOf(OPERATOR_ID)));
        assertServiceException(() -> settlementService.approvePayment(23L, OPERATOR_ID),
                RECEIPT_SELF_APPROVE_FORBIDDEN);
        verify(financePaymentService, never()).updateFinancePaymentStatus(anyLong(), any());
        verifyNoInteractions(writeoffService);
    }

    @Test
    public void testApprovePayment_itemValidationErrors() {
        // 采购入库未审核
        mockPaymentForApproval(22L, paymentItemDo(1L, 22L, 11, 300L, "10.00"));
        when(purchaseInService.getPurchaseIn(300L)).thenReturn(purchaseIn(300L, ErpAuditStatus.PROCESS, 4L));
        assertServiceException(() -> settlementService.approvePayment(22L, OPERATOR_ID),
                RECEIPT_ITEM_SOURCE_NOT_APPROVED);
        // 往来单位不一致
        mockPaymentForApproval(22L, paymentItemDo(1L, 22L, 11, 300L, "10.00"));
        when(purchaseInService.getPurchaseIn(300L)).thenReturn(purchaseIn(300L, ErpAuditStatus.APPROVE, 99L));
        assertServiceException(() -> settlementService.approvePayment(22L, OPERATOR_ID),
                RECEIPT_ITEM_PARTY_MISMATCH);
        // 采购退货不存在 / 往来单位不一致
        mockPaymentForApproval(22L, paymentItemDo(1L, 22L, 12, 400L, "-10.00"));
        assertServiceException(() -> settlementService.approvePayment(22L, OPERATOR_ID),
                RECEIPT_ITEM_SOURCE_NOT_APPROVED);
        mockPaymentForApproval(22L, paymentItemDo(1L, 22L, 12, 400L, "-10.00"));
        when(purchaseReturnService.getPurchaseReturn(400L)).thenReturn(
                purchaseReturn(400L, ErpAuditStatus.APPROVE, 99L));
        assertServiceException(() -> settlementService.approvePayment(22L, OPERATOR_ID),
                RECEIPT_ITEM_PARTY_MISMATCH);
        // 业务类型不支持（销售出库不能出现在付款单）
        mockPaymentForApproval(22L, paymentItemDo(1L, 22L, 21, 100L, "10.00"));
        assertServiceException(() -> settlementService.approvePayment(22L, OPERATOR_ID),
                RECEIPT_ITEM_TYPE_INVALID);
        // 本次付款金额为空
        mockPaymentForApproval(22L, paymentItemDo(1L, 22L, 11, 300L, null));
        assertServiceException(() -> settlementService.approvePayment(22L, OPERATOR_ID),
                WRITEOFF_AMOUNT_INVALID);

        verify(financePaymentService, never()).updateFinancePaymentStatus(anyLong(), any());
        verifyNoInteractions(writeoffService);
    }

    @Test
    public void testUnapprovePayment_successAndValidation() {
        assertServiceException(() -> settlementService.unapprovePayment(22L, null), FINANCE_OPERATOR_REQUIRED);
        assertServiceException(() -> settlementService.unapprovePayment(22L, OPERATOR_ID),
                WRITEOFF_RECEIPT_NOT_EXISTS);

        when(financePaymentService.getFinancePayment(23L)).thenReturn(payment(23L, "FKD002", 4L, 3L, null,
                ErpAuditStatus.PROCESS, "1"));
        assertServiceException(() -> settlementService.unapprovePayment(23L, OPERATOR_ID), RECEIPT_STATUS_INVALID);

        when(financePaymentService.getFinancePayment(22L)).thenReturn(payment(22L, "FKD001", 4L, 3L, null,
                ErpAuditStatus.APPROVE, "1"));
        settlementService.unapprovePayment(22L, OPERATOR_ID);
        verify(writeoffService).reverseByReceipt(2, 22L);
        verify(financePaymentService).updateFinancePaymentStatus(22L, ErpAuditStatus.PROCESS.getStatus());
    }

    // ========== 测试数据 ==========

    private void mockReceiptForApproval(Long id, ErpFinanceReceiptItemDO... items) {
        ErpFinanceReceiptDO receipt = receipt(id, "SKD001", 3L, 3L, LocalDateTime.of(2026, 12, 10, 8, 0),
                ErpAuditStatus.PROCESS, "1");
        when(financeReceiptService.getFinanceReceipt(id)).thenReturn(receipt);
        when(financeReceiptService.getFinanceReceiptItemListByReceiptId(id)).thenReturn(Arrays.asList(items));
    }

    private void mockPaymentForApproval(Long id, ErpFinancePaymentItemDO... items) {
        ErpFinancePaymentDO payment = payment(id, "FKD001", 4L, 3L, LocalDateTime.of(2026, 12, 11, 9, 0),
                ErpAuditStatus.PROCESS, "1");
        when(financePaymentService.getFinancePayment(id)).thenReturn(payment);
        when(financePaymentService.getFinancePaymentItemListByPaymentId(id)).thenReturn(Arrays.asList(items));
    }

    private static ErpFinanceReceiptSaveReqVO.Item receiptItem(Integer bizType, Long bizId, String price) {
        ErpFinanceReceiptSaveReqVO.Item item = new ErpFinanceReceiptSaveReqVO.Item();
        item.setBizType(bizType);
        item.setBizId(bizId);
        item.setReceiptPrice(new BigDecimal(price));
        return item;
    }

    private static ErpFinancePaymentSaveReqVO.Item paymentItem(Integer bizType, Long bizId, String price) {
        ErpFinancePaymentSaveReqVO.Item item = new ErpFinancePaymentSaveReqVO.Item();
        item.setBizType(bizType);
        item.setBizId(bizId);
        item.setPaymentPrice(new BigDecimal(price));
        return item;
    }

    private static ErpFinanceReceiptItemDO receiptItemDo(Long id, Long receiptId, Integer bizType, Long bizId,
                                                         String price) {
        return ErpFinanceReceiptItemDO.builder().id(id).receiptId(receiptId).bizType(bizType).bizId(bizId)
                .receiptPrice(price == null ? null : new BigDecimal(price)).build();
    }

    private static ErpFinancePaymentItemDO paymentItemDo(Long id, Long paymentId, Integer bizType, Long bizId,
                                                         String price) {
        return ErpFinancePaymentItemDO.builder().id(id).paymentId(paymentId).bizType(bizType).bizId(bizId)
                .paymentPrice(price == null ? null : new BigDecimal(price)).build();
    }

    private static ErpFinanceReceiptDO receipt(Long id, String no, Long customerId, Long accountId,
                                               LocalDateTime time, ErpAuditStatus status, String creator) {
        ErpFinanceReceiptDO receipt = ErpFinanceReceiptDO.builder().id(id).no(no).customerId(customerId)
                .accountId(accountId).receiptTime(time).status(status.getStatus()).build();
        receipt.setCreator(creator);
        return receipt;
    }

    private static ErpFinancePaymentDO payment(Long id, String no, Long supplierId, Long accountId,
                                               LocalDateTime time, ErpAuditStatus status, String creator) {
        ErpFinancePaymentDO payment = ErpFinancePaymentDO.builder().id(id).no(no).supplierId(supplierId)
                .accountId(accountId).paymentTime(time).status(status.getStatus()).build();
        payment.setCreator(creator);
        return payment;
    }

    private static ErpSaleOutDO saleOut(Long id, ErpAuditStatus status, Long customerId) {
        return ErpSaleOutDO.builder().id(id).no("XSCK" + id).status(status.getStatus())
                .customerId(customerId).totalPrice(BigDecimal.TEN).build();
    }

    private static ErpSaleReturnDO saleReturn(Long id, ErpAuditStatus status, Long customerId) {
        return ErpSaleReturnDO.builder().id(id).no("XSTH" + id).status(status.getStatus())
                .customerId(customerId).totalPrice(BigDecimal.TEN).build();
    }

    private static ErpPurchaseInDO purchaseIn(Long id, ErpAuditStatus status, Long supplierId) {
        return ErpPurchaseInDO.builder().id(id).no("CGRK" + id).status(status.getStatus())
                .supplierId(supplierId).totalPrice(BigDecimal.TEN).build();
    }

    private static ErpPurchaseReturnDO purchaseReturn(Long id, ErpAuditStatus status, Long supplierId) {
        return ErpPurchaseReturnDO.builder().id(id).no("CGTH" + id).status(status.getStatus())
                .supplierId(supplierId).totalPrice(BigDecimal.TEN).build();
    }

}
