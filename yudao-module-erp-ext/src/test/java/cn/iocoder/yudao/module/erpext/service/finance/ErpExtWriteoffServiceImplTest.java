package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinancePaymentDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinancePaymentService;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinanceReceiptService;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtWriteoffApplyReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtWriteoffItemDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtApBillMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtArBillMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.finance.ErpExtWriteoffItemMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffBillTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffReceiptTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffStatusEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_PARAM_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.FINANCE_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_AMOUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_BILL_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_BILL_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_BILL_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_OVER_BILL;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_OVER_RECEIPT;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_PARTY_MISMATCH;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_RECEIPT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_RECEIPT_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_RECEIPT_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WRITEOFF_SIGN_MISMATCH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtWriteoffServiceImpl} 的单元测试类
 */
@Import(ErpExtWriteoffServiceImpl.class)
public class ErpExtWriteoffServiceImplTest extends BaseDbUnitTest {

    private static final Integer RECEIPT = ErpExtWriteoffReceiptTypeEnum.RECEIPT.getType();
    private static final Integer PAYMENT = ErpExtWriteoffReceiptTypeEnum.PAYMENT.getType();
    private static final Integer AR = ErpExtWriteoffBillTypeEnum.AR.getType();
    private static final Integer AP = ErpExtWriteoffBillTypeEnum.AP.getType();
    private static final LocalDate WRITE_OFF_DATE = LocalDate.of(2026, 12, 10);

    @Resource
    private ErpExtWriteoffService writeoffService;

    @Resource
    private ErpExtWriteoffItemMapper writeoffMapper;

    @Resource
    private ErpExtArBillMapper arBillMapper;

    @Resource
    private ErpExtApBillMapper apBillMapper;

    @MockitoBean
    private ErpFinanceReceiptService financeReceiptService;

    @MockitoBean
    private ErpFinancePaymentService financePaymentService;

    // ========== 自动核销 ==========

    @Test
    public void testApplyAuto_arPartialThenSettle() {
        ErpExtArBillDO bill = insertArBill("AR001", 1L, new BigDecimal("100.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);

        Long firstId = writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, bill.getId(),
                new BigDecimal("40.00"), WRITE_OFF_DATE, "自动核销");
        assertNotNull(firstId);
        ErpExtArBillDO afterFirst = arBillMapper.selectById(bill.getId());
        assertAmount("40.00", afterFirst.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.PARTIAL.getStatus(), afterFirst.getStatus());
        ErpExtWriteoffItemDO first = writeoffMapper.selectById(firstId);
        assertEquals(RECEIPT, first.getReceiptType());
        assertEquals(11L, first.getReceiptId());
        assertEquals("SKD001", first.getReceiptNo());
        assertEquals(AR, first.getBillType());
        assertEquals(bill.getId(), first.getBillId());
        assertEquals("AR001", first.getBillNo());
        assertAmount("40.00", first.getAmount());
        assertEquals(ErpExtWriteoffStatusEnum.ACTIVE.getStatus(), first.getStatus());
        assertEquals(WRITE_OFF_DATE, first.getWriteoffDate());
        assertNull(first.getReverseTime());
        assertEquals("自动核销", first.getRemark());

        writeoffService.applyAuto(RECEIPT, 12L, "SKD002", AR, bill.getId(),
                new BigDecimal("60.00"), null, null);
        ErpExtArBillDO afterSecond = arBillMapper.selectById(bill.getId());
        assertAmount("100.00", afterSecond.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.SETTLED.getStatus(), afterSecond.getStatus());
        assertEquals(LocalDate.now(), writeoffMapper.selectList(
                RECEIPT, 12L, AR, bill.getId()).get(0).getWriteoffDate());

        // 已结清后再核销拒绝
        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 13L, "SKD003", AR, bill.getId(),
                new BigDecimal("0.01"), WRITE_OFF_DATE, null), WRITEOFF_BILL_STATUS_INVALID);
        assertEquals(1L, writeoffMapper.selectList(RECEIPT, 12L, AR, bill.getId()).size());
    }

    @Test
    public void testApplyAuto_negativeBillAndSignMismatch() {
        ErpExtArBillDO bill = insertArBill("AR-NEG", 1L, new BigDecimal("-50.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);

        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, bill.getId(),
                new BigDecimal("20.00"), WRITE_OFF_DATE, null), WRITEOFF_SIGN_MISMATCH);
        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, bill.getId(),
                new BigDecimal("-60.00"), WRITE_OFF_DATE, null), WRITEOFF_OVER_BILL);

        writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, bill.getId(),
                new BigDecimal("-20.00"), WRITE_OFF_DATE, null);
        ErpExtArBillDO partial = arBillMapper.selectById(bill.getId());
        assertAmount("-20.00", partial.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.PARTIAL.getStatus(), partial.getStatus());

        writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, bill.getId(),
                new BigDecimal("-30.00"), WRITE_OFF_DATE, null);
        ErpExtArBillDO settled = arBillMapper.selectById(bill.getId());
        assertAmount("-50.00", settled.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.SETTLED.getStatus(), settled.getStatus());
    }

    @Test
    public void testApplyAuto_invalidArgumentsAndBillStatus() {
        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, 1L,
                null, WRITE_OFF_DATE, null), WRITEOFF_AMOUNT_INVALID);
        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, 1L,
                BigDecimal.ZERO, WRITE_OFF_DATE, null), WRITEOFF_AMOUNT_INVALID);
        assertServiceException(() -> writeoffService.applyAuto(9, 11L, "SKD001", AR, 1L,
                BigDecimal.ONE, WRITE_OFF_DATE, null), WRITEOFF_RECEIPT_TYPE_INVALID);
        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 11L, "SKD001", 9, 1L,
                BigDecimal.ONE, WRITE_OFF_DATE, null), WRITEOFF_BILL_TYPE_INVALID);
        // 收款单只能核销应收单，付款单只能核销应付单
        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AP, 1L,
                BigDecimal.ONE, WRITE_OFF_DATE, null), WRITEOFF_BILL_TYPE_INVALID);
        assertServiceException(() -> writeoffService.applyAuto(PAYMENT, 22L, "FKD001", AR, 1L,
                BigDecimal.ONE, WRITE_OFF_DATE, null), WRITEOFF_BILL_TYPE_INVALID);
        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, 999L,
                BigDecimal.ONE, WRITE_OFF_DATE, null), WRITEOFF_BILL_NOT_EXISTS);
        assertServiceException(() -> writeoffService.applyAuto(PAYMENT, 22L, "FKD001", AP, 999L,
                BigDecimal.ONE, WRITE_OFF_DATE, null), WRITEOFF_BILL_NOT_EXISTS);

        ErpExtArBillDO voidBill = insertArBill("AR-VOID", 1L, new BigDecimal("10.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.VOID);
        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, voidBill.getId(),
                BigDecimal.ONE, WRITE_OFF_DATE, null), WRITEOFF_BILL_STATUS_INVALID);
        ErpExtArBillDO settledBill = insertArBill("AR-SETTLED", 1L, new BigDecimal("10.00"),
                new BigDecimal("10.00"), ErpExtBillStatusEnum.SETTLED);
        assertServiceException(() -> writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, settledBill.getId(),
                BigDecimal.ONE, WRITE_OFF_DATE, null), WRITEOFF_BILL_STATUS_INVALID);
        assertEquals(0, writeoffMapper.selectList().size());
    }

    @Test
    public void testApplyAuto_apBill() {
        ErpExtApBillDO bill = insertApBill("AP001", 2L, new BigDecimal("80.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);

        writeoffService.applyAuto(PAYMENT, 22L, "FKD001", AP, bill.getId(),
                new BigDecimal("80.00"), WRITE_OFF_DATE, "付款核销");

        ErpExtApBillDO after = apBillMapper.selectById(bill.getId());
        assertAmount("80.00", after.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.SETTLED.getStatus(), after.getStatus());
        List<ErpExtWriteoffItemDO> list = writeoffMapper.selectList(PAYMENT, 22L, AP, bill.getId());
        assertEquals(1, list.size());
        assertEquals("AP001", list.get(0).getBillNo());
        assertEquals(ErpExtWriteoffStatusEnum.ACTIVE.getStatus(), list.get(0).getStatus());
    }

    // ========== 手工核销 ==========

    @Test
    public void testApplyManual_receiptSuccessAndQuota() {
        mockReceipt(11L, "SKD001", 1L, new BigDecimal("100.00"), LocalDateTime.of(2026, 12, 10, 10, 0));
        ErpExtArBillDO bill1 = insertArBill("AR001", 1L, new BigDecimal("60.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);
        ErpExtArBillDO bill2 = insertArBill("AR002", 1L, new BigDecimal("60.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);

        Long id = writeoffService.applyManual(buildApply(RECEIPT, 11L, bill1.getId(),
                new BigDecimal("60.00"), "  预收核销  "));
        assertNotNull(id);
        ErpExtArBillDO after1 = arBillMapper.selectById(bill1.getId());
        assertAmount("60.00", after1.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.SETTLED.getStatus(), after1.getStatus());
        ErpExtWriteoffItemDO item = writeoffMapper.selectById(id);
        assertEquals("SKD001", item.getReceiptNo());
        assertEquals(WRITE_OFF_DATE, item.getWriteoffDate());
        assertEquals("预收核销", item.getRemark());

        // 可核销总额 100 已用 60：本次 50 → 累计 110 超额拒绝；本次 40 → 累计 100 允许
        assertServiceException(() -> writeoffService.applyManual(buildApply(RECEIPT, 11L, bill2.getId(),
                new BigDecimal("50.00"), null)), WRITEOFF_OVER_RECEIPT);
        writeoffService.applyManual(buildApply(RECEIPT, 11L, bill2.getId(), new BigDecimal("40.00"), null));
        assertEquals(ErpExtBillStatusEnum.PARTIAL.getStatus(), arBillMapper.selectById(bill2.getId()).getStatus());

        // 额度已用完，再核销任意金额均超额
        ErpExtArBillDO bill3 = insertArBill("AR003", 1L, new BigDecimal("10.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);
        assertServiceException(() -> writeoffService.applyManual(buildApply(RECEIPT, 11L, bill3.getId(),
                BigDecimal.ONE, null)), WRITEOFF_OVER_RECEIPT);
    }

    @Test
    public void testApplyManual_advanceReceiptAndNegativeCapacity() {
        // 预收单：无关联来源单据，可核销任意未结清应收
        mockReceipt(11L, "SKD001", 1L, new BigDecimal("100.00"), LocalDateTime.of(2026, 12, 10, 10, 0));
        ErpExtArBillDO bill = insertArBill("AR001", 1L, new BigDecimal("100.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);
        writeoffService.applyManual(buildApply(RECEIPT, 11L, bill.getId(), new BigDecimal("100.00"), null));
        assertEquals(ErpExtBillStatusEnum.SETTLED.getStatus(), arBillMapper.selectById(bill.getId()).getStatus());

        // 负数收款单（退款）只能占用负额度
        mockReceipt(12L, "SKD002", 1L, new BigDecimal("-30.00"), LocalDateTime.of(2026, 12, 11, 10, 0));
        ErpExtArBillDO negBill = insertArBill("AR-NEG", 1L, new BigDecimal("-30.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);
        assertServiceException(() -> writeoffService.applyManual(buildApply(RECEIPT, 12L, negBill.getId(),
                new BigDecimal("10.00"), null)), WRITEOFF_OVER_RECEIPT);
        assertServiceException(() -> writeoffService.applyManual(buildApply(RECEIPT, 12L, negBill.getId(),
                new BigDecimal("-40.00"), null)), WRITEOFF_OVER_RECEIPT);
        writeoffService.applyManual(buildApply(RECEIPT, 12L, negBill.getId(), new BigDecimal("-30.00"), null));
        ErpExtArBillDO after = arBillMapper.selectById(negBill.getId());
        assertAmount("-30.00", after.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.SETTLED.getStatus(), after.getStatus());
    }

    @Test
    public void testApplyManual_paymentSuccessAndPartyMismatch() {
        mockPayment(22L, "FKD001", 2L, new BigDecimal("50.00"), LocalDateTime.of(2026, 12, 11, 9, 0));
        ErpExtApBillDO bill = insertApBill("AP001", 2L, new BigDecimal("50.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);

        // 收付款单往来单位与单据不一致拒绝
        ErpExtApBillDO otherSupplierBill = insertApBill("AP002", 3L, new BigDecimal("10.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);
        assertServiceException(() -> writeoffService.applyManual(buildApply(PAYMENT, 22L,
                otherSupplierBill.getId(), BigDecimal.ONE, null)), WRITEOFF_PARTY_MISMATCH);
        assertEquals(0, writeoffMapper.selectList().size());

        Long id = writeoffService.applyManual(buildApply(PAYMENT, 22L, bill.getId(),
                new BigDecimal("50.00"), "付款核销"));
        ErpExtApBillDO after = apBillMapper.selectById(bill.getId());
        assertAmount("50.00", after.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.SETTLED.getStatus(), after.getStatus());
        ErpExtWriteoffItemDO item = writeoffMapper.selectById(id);
        assertEquals(PAYMENT, item.getReceiptType());
        assertEquals(AP, item.getBillType());
        assertEquals("FKD001", item.getReceiptNo());
        assertEquals(LocalDate.of(2026, 12, 11), item.getWriteoffDate());
    }

    @Test
    public void testApplyManual_validationErrors() {
        assertServiceException(() -> writeoffService.applyManual(null), FINANCE_PARAM_REQUIRED);

        ErpExtWriteoffApplyReqVO reqVO = new ErpExtWriteoffApplyReqVO();
        reqVO.setReceiptType(9);
        reqVO.setReceiptId(11L);
        reqVO.setBillId(1L);
        reqVO.setAmount(BigDecimal.TEN);
        assertServiceException(() -> writeoffService.applyManual(reqVO), WRITEOFF_RECEIPT_TYPE_INVALID);

        reqVO.setReceiptType(null);
        assertServiceException(() -> writeoffService.applyManual(reqVO), WRITEOFF_RECEIPT_TYPE_INVALID);

        reqVO.setReceiptType(RECEIPT);
        reqVO.setReceiptId(null);
        assertServiceException(() -> writeoffService.applyManual(reqVO), FINANCE_PARAM_REQUIRED);
        reqVO.setReceiptId(11L);
        reqVO.setBillId(null);
        assertServiceException(() -> writeoffService.applyManual(reqVO), FINANCE_PARAM_REQUIRED);

        reqVO.setBillId(1L);
        reqVO.setAmount(null);
        assertServiceException(() -> writeoffService.applyManual(reqVO), WRITEOFF_AMOUNT_INVALID);
        reqVO.setAmount(BigDecimal.ZERO);
        assertServiceException(() -> writeoffService.applyManual(reqVO), WRITEOFF_AMOUNT_INVALID);

        reqVO.setAmount(BigDecimal.TEN);
        reqVO.setRemark("错".repeat(501));
        assertServiceException(() -> writeoffService.applyManual(reqVO), FINANCE_REMARK_TOO_LONG);

        reqVO.setRemark(null);
        assertServiceException(() -> writeoffService.applyManual(reqVO), WRITEOFF_RECEIPT_NOT_EXISTS);

        // 未审核收款单不能核销
        mockReceipt(11L, "SKD001", 1L, new BigDecimal("100.00"), null);
        when(financeReceiptService.getFinanceReceipt(11L)).thenReturn(ErpFinanceReceiptDO.builder()
                .id(11L).no("SKD001").status(ErpAuditStatus.PROCESS.getStatus()).customerId(1L)
                .totalPrice(new BigDecimal("100.00")).build());
        assertServiceException(() -> writeoffService.applyManual(reqVO), WRITEOFF_RECEIPT_STATUS_INVALID);

        // 付款单不存在 / 未审核
        reqVO.setReceiptType(PAYMENT);
        reqVO.setReceiptId(22L);
        assertServiceException(() -> writeoffService.applyManual(reqVO), WRITEOFF_RECEIPT_NOT_EXISTS);
        when(financePaymentService.getFinancePayment(22L)).thenReturn(ErpFinancePaymentDO.builder()
                .id(22L).no("FKD001").status(ErpAuditStatus.PROCESS.getStatus()).supplierId(2L)
                .totalPrice(new BigDecimal("100.00")).build());
        assertServiceException(() -> writeoffService.applyManual(reqVO), WRITEOFF_RECEIPT_STATUS_INVALID);
        assertEquals(0, writeoffMapper.selectList().size());
    }

    // ========== 冲销 ==========

    @Test
    public void testReverseByReceipt_arBill() {
        ErpExtArBillDO bill = insertArBill("AR001", 1L, new BigDecimal("100.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);
        Long w1 = writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, bill.getId(),
                new BigDecimal("40.00"), WRITE_OFF_DATE, null);
        Long w2 = writeoffService.applyAuto(RECEIPT, 12L, "SKD002", AR, bill.getId(),
                new BigDecimal("20.00"), WRITE_OFF_DATE, null);

        writeoffService.reverseByReceipt(RECEIPT, 11L);

        ErpExtArBillDO after = arBillMapper.selectById(bill.getId());
        assertAmount("20.00", after.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.PARTIAL.getStatus(), after.getStatus());
        ErpExtWriteoffItemDO reversed = writeoffMapper.selectById(w1);
        assertEquals(ErpExtWriteoffStatusEnum.REVERSED.getStatus(), reversed.getStatus());
        assertNotNull(reversed.getReverseTime());
        assertEquals(ErpExtWriteoffStatusEnum.ACTIVE.getStatus(), writeoffMapper.selectById(w2).getStatus());

        // 重复冲销同一收款单：无有效记录，幂等
        writeoffService.reverseByReceipt(RECEIPT, 11L);
        assertAmount("20.00", arBillMapper.selectById(bill.getId()).getSettledAmount());

        writeoffService.reverseByReceipt(RECEIPT, 12L);
        ErpExtArBillDO reset = arBillMapper.selectById(bill.getId());
        assertAmount("0.00", reset.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), reset.getStatus());
        assertEquals(ErpExtWriteoffStatusEnum.REVERSED.getStatus(), writeoffMapper.selectById(w2).getStatus());
        // 无有效记录的单据：no-op
        writeoffService.reverseByReceipt(RECEIPT, 999L);
        writeoffService.reverseByReceipt(RECEIPT, null);
    }

    @Test
    public void testReverseByReceipt_apBillAndVoidAndInvalid() {
        ErpExtApBillDO apBill = insertApBill("AP001", 2L, new BigDecimal("80.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);
        writeoffService.applyAuto(PAYMENT, 22L, "FKD001", AP, apBill.getId(),
                new BigDecimal("30.00"), WRITE_OFF_DATE, null);
        writeoffService.reverseByReceipt(PAYMENT, 22L);
        ErpExtApBillDO afterAp = apBillMapper.selectById(apBill.getId());
        assertAmount("0.00", afterAp.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.OPEN.getStatus(), afterAp.getStatus());

        // 已作废账单上的历史核销冲销后保持作废状态
        ErpExtArBillDO voidBill = insertArBill("AR-VOID", 1L, new BigDecimal("40.00"), new BigDecimal("40.00"),
                ErpExtBillStatusEnum.VOID);
        ErpExtWriteoffItemDO manualWriteoff = ErpExtWriteoffItemDO.builder()
                .receiptType(RECEIPT).receiptId(13L).receiptNo("SKD003").billType(AR).billId(voidBill.getId())
                .billNo("AR-VOID").amount(new BigDecimal("40.00"))
                .status(ErpExtWriteoffStatusEnum.ACTIVE.getStatus())
                .writeoffDate(WRITE_OFF_DATE).build();
        writeoffMapper.insert(manualWriteoff);
        writeoffService.reverseByReceipt(RECEIPT, 13L);
        ErpExtArBillDO voidAfter = arBillMapper.selectById(voidBill.getId());
        assertAmount("0.00", voidAfter.getSettledAmount());
        assertEquals(ErpExtBillStatusEnum.VOID.getStatus(), voidAfter.getStatus());

        // 账单不存在 → 拒绝
        ErpExtWriteoffItemDO orphan = ErpExtWriteoffItemDO.builder()
                .receiptType(PAYMENT).receiptId(23L).receiptNo("FKD002").billType(AP).billId(999L)
                .billNo("AP-X").amount(BigDecimal.ONE)
                .status(ErpExtWriteoffStatusEnum.ACTIVE.getStatus())
                .writeoffDate(WRITE_OFF_DATE).build();
        writeoffMapper.insert(orphan);
        assertServiceException(() -> writeoffService.reverseByReceipt(PAYMENT, 23L), WRITEOFF_BILL_NOT_EXISTS);

        assertServiceException(() -> writeoffService.reverseByReceipt(9, 1L), WRITEOFF_RECEIPT_TYPE_INVALID);
    }

    // ========== 查询 ==========

    @Test
    public void testGetWriteoffListAndActiveList() {
        ErpExtArBillDO bill = insertArBill("AR001", 1L, new BigDecimal("100.00"), BigDecimal.ZERO,
                ErpExtBillStatusEnum.OPEN);
        writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, bill.getId(),
                new BigDecimal("30.00"), WRITE_OFF_DATE, null);
        writeoffService.applyAuto(RECEIPT, 11L, "SKD001", AR, bill.getId(),
                new BigDecimal("20.00"), WRITE_OFF_DATE, null);
        writeoffService.applyAuto(PAYMENT, 22L, "FKD001", AP,
                insertApBill("AP001", 2L, new BigDecimal("50.00"), BigDecimal.ZERO,
                        ErpExtBillStatusEnum.OPEN).getId(),
                new BigDecimal("10.00"), WRITE_OFF_DATE, null);

        assertEquals(2, writeoffService.getWriteoffList(RECEIPT, 11L, null, null).size());
        assertEquals(2, writeoffService.getWriteoffList(RECEIPT, 11L, AR, bill.getId()).size());
        assertEquals(1, writeoffService.getWriteoffList(null, null, AP, null).size());
        assertEquals(3, writeoffService.getWriteoffList(null, null, null, null).size());
        // 最新记录排在前面
        List<ErpExtWriteoffItemDO> byReceipt = writeoffService.getWriteoffList(RECEIPT, 11L, null, null);
        assertEquals(new BigDecimal("20.00"), byReceipt.get(0).getAmount());

        assertEquals(2, writeoffService.getActiveListByReceipt(RECEIPT, 11L).size());
        writeoffService.reverseByReceipt(RECEIPT, 11L);
        assertEquals(2, writeoffService.getWriteoffList(RECEIPT, 11L, null, null).size());
        assertTrue(writeoffService.getActiveListByReceipt(RECEIPT, 11L).isEmpty());
        // 非法参数返回空列表
        assertTrue(writeoffService.getActiveListByReceipt(9, 11L).isEmpty());
        assertTrue(writeoffService.getActiveListByReceipt(RECEIPT, null).isEmpty());
    }

    // ========== 测试数据 ==========

    private ErpExtArBillDO insertArBill(String billNo, Long customerId, BigDecimal total, BigDecimal settled,
                                        ErpExtBillStatusEnum status) {
        ErpExtArBillDO bill = ErpExtArBillDO.builder()
                .billNo(billNo).customerId(customerId).sourceType(3).bizDate(LocalDate.of(2026, 11, 1))
                .totalAmount(total).settledAmount(settled).status(status.getStatus()).build();
        arBillMapper.insert(bill);
        return bill;
    }

    private ErpExtApBillDO insertApBill(String billNo, Long supplierId, BigDecimal total, BigDecimal settled,
                                        ErpExtBillStatusEnum status) {
        ErpExtApBillDO bill = ErpExtApBillDO.builder()
                .billNo(billNo).supplierId(supplierId).sourceType(3).bizDate(LocalDate.of(2026, 11, 1))
                .totalAmount(total).settledAmount(settled).status(status.getStatus()).build();
        apBillMapper.insert(bill);
        return bill;
    }

    private void mockReceipt(Long id, String no, Long customerId, BigDecimal total, LocalDateTime time) {
        when(financeReceiptService.getFinanceReceipt(id)).thenReturn(ErpFinanceReceiptDO.builder()
                .id(id).no(no).status(ErpAuditStatus.APPROVE.getStatus()).customerId(customerId)
                .totalPrice(total).receiptTime(time).build());
    }

    private void mockPayment(Long id, String no, Long supplierId, BigDecimal total, LocalDateTime time) {
        when(financePaymentService.getFinancePayment(id)).thenReturn(ErpFinancePaymentDO.builder()
                .id(id).no(no).status(ErpAuditStatus.APPROVE.getStatus()).supplierId(supplierId)
                .totalPrice(total).paymentTime(time).build());
    }

    private static ErpExtWriteoffApplyReqVO buildApply(Integer receiptType, Long receiptId, Long billId,
                                                       BigDecimal amount, String remark) {
        ErpExtWriteoffApplyReqVO reqVO = new ErpExtWriteoffApplyReqVO();
        reqVO.setReceiptType(receiptType);
        reqVO.setReceiptId(receiptId);
        reqVO.setBillId(billId);
        reqVO.setAmount(amount);
        reqVO.setRemark(remark);
        return reqVO;
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "expected " + expected + " but was " + actual);
    }

}
