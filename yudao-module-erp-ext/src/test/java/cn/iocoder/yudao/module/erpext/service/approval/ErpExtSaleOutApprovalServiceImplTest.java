package cn.iocoder.yudao.module.erpext.service.approval;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOutItemDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOutService;
import cn.iocoder.yudao.module.erpext.enums.ErpExtSaleOrderBizStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.service.common.ErpExtSaleOutRepairService;
import cn.iocoder.yudao.module.erpext.service.finance.ErpExtArBillService;
import cn.iocoder.yudao.module.erpext.service.sale.ErpExtSaleOrderExtService;
import cn.iocoder.yudao.module.erpext.service.stock.ErpExtStockReserveService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_OUT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_OUT_SELF_APPROVE_FORBIDDEN;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_OUT_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_OUT_UNAPPROVE_RECEIPT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CLOSED_OR_CANCELLED;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtSaleOutApprovalServiceImpl} 的单元测试类
 */
@Import(ErpExtSaleOutApprovalServiceImpl.class)
public class ErpExtSaleOutApprovalServiceImplTest extends BaseDbUnitTest {

    private static final Long OUT_ID = 10L;
    private static final Long CREATOR_ID = 1L;
    private static final Long APPROVER_ID = 2L;
    private static final Long ORDER_ID = 20L;

    @Resource
    private ErpExtSaleOutApprovalService saleOutApprovalService;

    @MockitoBean
    private ErpSaleOutService saleOutService;

    @MockitoBean
    private ErpExtStockReserveService stockReserveService;

    @MockitoBean
    private ErpExtSaleOrderExtService saleOrderExtService;

    @MockitoBean
    private ErpExtSaleOutRepairService saleOutRepairService;

    @MockitoBean
    private ErpExtArBillService arBillService;

    @org.junit.jupiter.api.BeforeEach
    public void setUp() {
        when(saleOrderExtService.getBizStatus(anyLong()))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());
    }

    @Test
    public void testApproveSaleOut_consumeReserveThenApprove() {
        mockSaleOut("1", ErpAuditStatus.PROCESS.getStatus());
        when(saleOutService.getSaleOutItemListByOutId(OUT_ID)).thenReturn(Arrays.asList(
                ErpSaleOutItemDO.builder().id(1L).outId(OUT_ID).orderItemId(100L)
                        .warehouseId(1L).count(new BigDecimal("5")).build(),
                // 无订单行关联/数量非正：跳过核销
                ErpSaleOutItemDO.builder().id(2L).outId(OUT_ID).orderItemId(null)
                        .warehouseId(1L).count(BigDecimal.ONE).build()));

        saleOutApprovalService.approveSaleOut(OUT_ID, APPROVER_ID);

        verify(stockReserveService).consumeUpTo(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(),
                100L, 1L, new BigDecimal("5"));
        verify(saleOutService).updateSaleOutStatus(OUT_ID, ErpAuditStatus.APPROVE.getStatus());
        verify(arBillService).createBillOnSaleOutApproved(OUT_ID);
    }

    @Test
    public void testApproveSaleOut_closedOrderRejected() {
        mockSaleOut("1", ErpAuditStatus.PROCESS.getStatus());
        when(saleOrderExtService.getBizStatus(ORDER_ID))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.CLOSED.getStatus());

        assertServiceException(() -> saleOutApprovalService.approveSaleOut(OUT_ID, APPROVER_ID),
                SALE_ORDER_EXT_CLOSED_OR_CANCELLED);
        verify(saleOutService, never()).updateSaleOutStatus(anyLong(), any());
        verifyNoInteractions(stockReserveService);
    }

    @Test
    public void testApproveSaleOut_selfForbidden() {
        mockSaleOut("1", ErpAuditStatus.PROCESS.getStatus());

        assertServiceException(() -> saleOutApprovalService.approveSaleOut(OUT_ID, CREATOR_ID),
                SALE_OUT_SELF_APPROVE_FORBIDDEN);
        verify(saleOutService, never()).updateSaleOutStatus(anyLong(), any());
        verifyNoInteractions(stockReserveService);
    }

    @Test
    public void testApproveSaleOut_creatorNullAllowed() {
        mockSaleOut(null, ErpAuditStatus.PROCESS.getStatus());
        when(saleOutService.getSaleOutItemListByOutId(OUT_ID)).thenReturn(Collections.emptyList());

        saleOutApprovalService.approveSaleOut(OUT_ID, APPROVER_ID);

        verify(saleOutService).updateSaleOutStatus(OUT_ID, ErpAuditStatus.APPROVE.getStatus());
        verify(arBillService).createBillOnSaleOutApproved(OUT_ID);
        verifyNoInteractions(stockReserveService);
    }

    @Test
    public void testApproveSaleOut_invalidInputs() {
        assertServiceException(() -> saleOutApprovalService.approveSaleOut(OUT_ID, null),
                APPROVAL_OPERATOR_REQUIRED);
        assertServiceException(() -> saleOutApprovalService.approveSaleOut(OUT_ID, APPROVER_ID),
                SALE_OUT_NOT_EXISTS);
        assertServiceException(() -> saleOutApprovalService.approveSaleOut(null, APPROVER_ID),
                SALE_OUT_NOT_EXISTS);

        // 已审核的出库单不能重复审核
        mockSaleOut("1", ErpAuditStatus.APPROVE.getStatus());
        assertServiceException(() -> saleOutApprovalService.approveSaleOut(OUT_ID, APPROVER_ID),
                SALE_OUT_STATUS_INVALID);
        verify(saleOutService, never()).updateSaleOutStatus(anyLong(), any());
        verifyNoInteractions(stockReserveService);
    }

    // ========== unapprove ==========

    @Test
    public void testUnapproveSaleOut_restoreStockAndReserve() {
        ErpSaleOutDO saleOut = mockSaleOut("1", ErpAuditStatus.APPROVE.getStatus());
        saleOut.setReceiptPrice(BigDecimal.ZERO);
        when(saleOutService.getSaleOutItemListByOutId(OUT_ID)).thenReturn(Collections.singletonList(
                ErpSaleOutItemDO.builder().id(1L).outId(OUT_ID).orderItemId(100L).productId(2L)
                        .warehouseId(1L).count(new BigDecimal("5")).build()));

        saleOutApprovalService.unapproveSaleOut(OUT_ID, APPROVER_ID);

        // 先作废未核销应收单，再修复上游可空收款金额并反审核（恢复现存量 + 反向流水），随后按出库明细重新占用
        verify(arBillService).handleSaleOutUnapprove(OUT_ID);
        verify(saleOutRepairService).repairSaleOutReceiptPrice(OUT_ID);
        verify(saleOutService).updateSaleOutStatus(OUT_ID, ErpAuditStatus.PROCESS.getStatus());
        verify(stockReserveService).reserve(2L, 1L, ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(),
                ORDER_ID, 100L, "XSDD001", new BigDecimal("5"));
    }

    @Test
    public void testUnapproveSaleOut_closedOrderSkipsReserve() {
        ErpSaleOutDO saleOut = mockSaleOut("1", ErpAuditStatus.APPROVE.getStatus());
        saleOut.setReceiptPrice(BigDecimal.ZERO);
        when(saleOrderExtService.getBizStatus(ORDER_ID))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.CLOSED.getStatus());

        saleOutApprovalService.unapproveSaleOut(OUT_ID, APPROVER_ID);

        verify(arBillService).handleSaleOutUnapprove(OUT_ID);
        verify(saleOutService).updateSaleOutStatus(OUT_ID, ErpAuditStatus.PROCESS.getStatus());
        verifyNoInteractions(stockReserveService);
    }

    @Test
    public void testUnapproveSaleOut_invalidInputs() {
        assertServiceException(() -> saleOutApprovalService.unapproveSaleOut(OUT_ID, null),
                APPROVAL_OPERATOR_REQUIRED);
        assertServiceException(() -> saleOutApprovalService.unapproveSaleOut(OUT_ID, APPROVER_ID),
                SALE_OUT_NOT_EXISTS);

        // 未审核的出库单不能反审核
        mockSaleOut("1", ErpAuditStatus.PROCESS.getStatus());
        assertServiceException(() -> saleOutApprovalService.unapproveSaleOut(OUT_ID, APPROVER_ID),
                SALE_OUT_STATUS_INVALID);

        // 已收款（已核销）的出库单不能反审核
        ErpSaleOutDO approved = mockSaleOut("1", ErpAuditStatus.APPROVE.getStatus());
        approved.setReceiptPrice(BigDecimal.ONE);
        assertServiceException(() -> saleOutApprovalService.unapproveSaleOut(OUT_ID, APPROVER_ID),
                SALE_OUT_UNAPPROVE_RECEIPT_EXISTS);
        verifyNoInteractions(arBillService);
        verify(saleOutService, never()).updateSaleOutStatus(anyLong(), any());
        verifyNoInteractions(stockReserveService);
    }

    private ErpSaleOutDO mockSaleOut(String creator, Integer status) {
        ErpSaleOutDO saleOut = ErpSaleOutDO.builder().id(OUT_ID).no("XSCK001").status(status)
                .orderId(ORDER_ID).orderNo("XSDD001").build();
        saleOut.setCreator(creator);
        when(saleOutService.getSaleOut(OUT_ID)).thenReturn(saleOut);
        return saleOut;
    }

}
