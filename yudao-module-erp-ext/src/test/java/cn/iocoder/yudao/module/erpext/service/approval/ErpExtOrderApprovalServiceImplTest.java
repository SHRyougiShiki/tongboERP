package cn.iocoder.yudao.module.erpext.service.approval;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderItemDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseOrderService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import cn.iocoder.yudao.module.erpext.controller.admin.approval.vo.ErpExtApprovalSubmitRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.approval.ErpExtApprovalDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderItemExtDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.approval.ErpExtApprovalMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtApprovalBizTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtApprovalStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtMaterialTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtSaleOrderBizStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtApprovalThresholdService;
import cn.iocoder.yudao.module.erpext.service.common.ErpExtOrderCounterRepairService;
import cn.iocoder.yudao.module.erpext.service.product.ErpExtProductService;
import cn.iocoder.yudao.module.erpext.service.sale.ErpExtSaleOrderExtService;
import cn.iocoder.yudao.module.erpext.service.stock.ErpExtStockReserveService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_BIZ_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_NOT_PENDING;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_NOT_SUBMITTER;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_ORDER_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_PENDING_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_PURCHASE_ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_REJECT_REASON_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_SALE_ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_SELF_FORBIDDEN;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CLOSED_OR_CANCELLED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtOrderApprovalServiceImpl} 的单元测试类
 */
@Import({ErpExtApprovalServiceImpl.class, ErpExtOrderApprovalServiceImpl.class})
public class ErpExtOrderApprovalServiceImplTest extends BaseDbUnitTest {

    private static final Long ORDER_ID = 10L;
    private static final Long PURCHASE_ORDER_ID = 20L;
    private static final Long ITEM_ID = 100L;
    private static final Long PRODUCT_ID = 1001L;
    private static final Long WAREHOUSE_ID = 1L;
    private static final Long SUBMITTER = 1L;
    private static final Long APPROVER = 2L;

    @Resource
    private ErpExtOrderApprovalService orderApprovalService;

    @Resource
    private ErpExtApprovalService approvalService;

    @Resource
    private ErpExtApprovalMapper approvalMapper;

    @MockitoBean
    private ErpExtApprovalThresholdService thresholdService;

    @MockitoBean
    private ErpExtProductService productExtService;

    @MockitoBean
    private ErpExtStockReserveService stockReserveService;

    @MockitoBean
    private ErpExtOrderCounterRepairService orderCounterRepairService;

    @MockitoBean
    private ErpExtSaleOrderExtService saleOrderExtService;

    @MockitoBean
    private ErpSaleOrderService saleOrderService;

    @MockitoBean
    private ErpPurchaseOrderService purchaseOrderService;

    @BeforeEach
    public void setUp() {
        when(thresholdService.isSaleOrderAmountNeedApproval(any())).thenReturn(false);
        when(thresholdService.isSaleDiscountNeedApproval(any())).thenReturn(false);
        when(thresholdService.isPurchaseOrderAmountNeedApproval(any())).thenReturn(false);
        when(stockReserveService.reserve(anyLong(), anyLong(), any(), anyLong(), anyLong(), any(), any()))
                .thenAnswer(invocation -> invocation.getArgument(6));
        when(saleOrderExtService.getBizStatus(anyLong()))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());
        when(saleOrderExtService.getItemExtList(anyLong())).thenReturn(Collections.emptyList());
    }

    // ========== 销售订单：自动通过 ==========

    @Test
    public void testSubmitSaleOrder_autoApprovedAndReserve() {
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), new BigDecimal("1000"), BigDecimal.ZERO);
        mockSaleOrderItems(ErpSaleOrderItemDO.builder().id(ITEM_ID).orderId(ORDER_ID)
                .productId(PRODUCT_ID).count(new BigDecimal("5")).build());
        mockProductExt(PRODUCT_ID, WAREHOUSE_ID, ErpExtMaterialTypeEnum.PURCHASE.getType());

        ErpExtApprovalSubmitRespVO resp = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        assertNotNull(resp.getApprovalId());
        assertFalse(resp.getNeedApproval());
        assertEquals(ErpExtApprovalStatusEnum.APPROVED.getStatus(), resp.getStatus());
        // 上游审核 + 占用默认仓库
        verify(orderCounterRepairService).repairSaleOrderCounters(ORDER_ID);
        verify(saleOrderService).updateSaleOrderStatus(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        verify(stockReserveService).reserve(PRODUCT_ID, WAREHOUSE_ID,
                ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), ORDER_ID, ITEM_ID, "XSDD001", new BigDecimal("5"));
        // 审批留痕：自动通过、无审批人
        ErpExtApprovalDO record = approvalMapper.selectById(resp.getApprovalId());
        assertEquals(ErpExtApprovalStatusEnum.APPROVED.getStatus(), record.getStatus());
        assertEquals(SUBMITTER, record.getSubmitterId());
        assertTrue(record.getAutoApproved());
        assertNull(record.getApproverId());
        assertNotNull(record.getSubmitTime());
        assertNotNull(record.getApproveTime());
        assertEquals(1, approvalService.getApprovalList(ErpExtApprovalBizTypeEnum.SALE_ORDER.getType(), ORDER_ID).size());
    }

    @Test
    public void testSubmitSaleOrder_skipVirtualAndNoWarehouse() {
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);
        mockSaleOrderItems(
                // 虚拟件：不占用
                ErpSaleOrderItemDO.builder().id(101L).productId(2001L).count(BigDecimal.ONE).build(),
                // 无扩展记录：不占用
                ErpSaleOrderItemDO.builder().id(102L).productId(2002L).count(BigDecimal.ONE).build(),
                // 有扩展但未设默认仓库：不占用
                ErpSaleOrderItemDO.builder().id(103L).productId(2003L).count(BigDecimal.ONE).build(),
                // 正常采购件：占用
                ErpSaleOrderItemDO.builder().id(104L).productId(2004L).count(new BigDecimal("2")).build());
        mockProductExt(2001L, WAREHOUSE_ID, ErpExtMaterialTypeEnum.VIRTUAL.getType());
        mockProductExt(2003L, null, ErpExtMaterialTypeEnum.PURCHASE.getType());
        mockProductExt(2004L, WAREHOUSE_ID, ErpExtMaterialTypeEnum.PURCHASE.getType());

        orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        verify(stockReserveService).reserve(2004L, WAREHOUSE_ID,
                ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), ORDER_ID, 104L, "XSDD001", new BigDecimal("2"));
        verify(stockReserveService, never()).reserve(eq(2001L), anyLong(), any(), anyLong(), anyLong(), any(), any());
        verify(stockReserveService, never()).reserve(eq(2002L), anyLong(), any(), anyLong(), anyLong(), any(), any());
        verify(stockReserveService, never()).reserve(eq(2003L), anyLong(), any(), anyLong(), anyLong(), any(), any());
    }

    @Test
    public void testSubmitSaleOrder_reserveReturnsZeroStillApproved() {
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);
        mockSaleOrderItems(ErpSaleOrderItemDO.builder().id(ITEM_ID).productId(PRODUCT_ID)
                .count(new BigDecimal("5")).build());
        mockProductExt(PRODUCT_ID, WAREHOUSE_ID, ErpExtMaterialTypeEnum.PURCHASE.getType());
        when(stockReserveService.reserve(anyLong(), anyLong(), any(), anyLong(), anyLong(), any(), any()))
                .thenReturn(BigDecimal.ZERO);

        ErpExtApprovalSubmitRespVO resp = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        assertFalse(resp.getNeedApproval());
        assertEquals(ErpExtApprovalStatusEnum.APPROVED.getStatus(), resp.getStatus());
        verify(saleOrderService).updateSaleOrderStatus(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
    }

    @Test
    public void testSubmitSaleOrder_itemExtWarehouseOverridesDefault() {
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);
        mockSaleOrderItems(ErpSaleOrderItemDO.builder().id(ITEM_ID).productId(PRODUCT_ID)
                .count(new BigDecimal("4")).build());
        mockProductExt(PRODUCT_ID, WAREHOUSE_ID, ErpExtMaterialTypeEnum.PURCHASE.getType());
        when(saleOrderExtService.getItemExtList(ORDER_ID)).thenReturn(Collections.singletonList(
                ErpExtSaleOrderItemExtDO.builder().id(1L).orderId(ORDER_ID).orderItemId(ITEM_ID)
                        .warehouseId(9L).isEto(false).build()));

        orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        // 订单行扩展仓库 9 优先于物料默认仓库 1
        verify(stockReserveService).reserve(PRODUCT_ID, 9L,
                ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), ORDER_ID, ITEM_ID, "XSDD001", new BigDecimal("4"));
    }

    @Test
    public void testSaleOrder_closedOrCancelledRejected() {
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);
        when(saleOrderExtService.getBizStatus(ORDER_ID))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.CANCELLED.getStatus());
        assertServiceException(() -> orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER),
                SALE_ORDER_EXT_CLOSED_OR_CANCELLED);

        // 待审批期间订单被取消：人工审批通过也应被拒绝
        when(saleOrderExtService.getBizStatus(ORDER_ID))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());
        when(thresholdService.isSaleOrderAmountNeedApproval(any())).thenReturn(true);
        orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);
        when(saleOrderExtService.getBizStatus(ORDER_ID))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.CLOSED.getStatus());
        assertServiceException(() -> orderApprovalService.approveSaleOrder(ORDER_ID, APPROVER),
                SALE_ORDER_EXT_CLOSED_OR_CANCELLED);
        verify(saleOrderService, never()).updateSaleOrderStatus(anyLong(), any());
    }

    // ========== 销售订单：超阈值待审批 ==========

    @Test
    public void testSubmitSaleOrder_aboveAmountThresholdPending() {
        when(thresholdService.isSaleOrderAmountNeedApproval(new BigDecimal("200000"))).thenReturn(true);
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), new BigDecimal("200000"), BigDecimal.ZERO);

        ErpExtApprovalSubmitRespVO resp = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        assertTrue(resp.getNeedApproval());
        assertEquals(ErpExtApprovalStatusEnum.PENDING.getStatus(), resp.getStatus());
        verify(saleOrderService, never()).updateSaleOrderStatus(anyLong(), any());
        verifyNoInteractions(stockReserveService);
        ErpExtApprovalDO record = approvalMapper.selectById(resp.getApprovalId());
        assertEquals(ErpExtApprovalStatusEnum.PENDING.getStatus(), record.getStatus());
        assertFalse(record.getAutoApproved());
        assertNull(record.getApproverId());
        assertNull(record.getApproveTime());
    }

    @Test
    public void testSubmitSaleOrder_discountAboveThresholdPending() {
        when(thresholdService.isSaleDiscountNeedApproval(new BigDecimal("20"))).thenReturn(true);
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, new BigDecimal("20"));

        ErpExtApprovalSubmitRespVO resp = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        assertTrue(resp.getNeedApproval());
        assertEquals(ErpExtApprovalStatusEnum.PENDING.getStatus(), resp.getStatus());
        verify(saleOrderService, never()).updateSaleOrderStatus(anyLong(), any());
        verifyNoInteractions(stockReserveService);
    }

    @Test
    public void testSubmitSaleOrder_duplicatePendingRejected() {
        when(thresholdService.isSaleOrderAmountNeedApproval(any())).thenReturn(true);
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);

        orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        assertServiceException(() -> orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER),
                APPROVAL_PENDING_EXISTS);
        assertEquals(1, approvalMapper.selectList().size());
    }

    @Test
    public void testSubmitSaleOrder_invalidStatusOrNotExistsOrOperatorRequired() {
        assertServiceException(() -> orderApprovalService.submitSaleOrder(ORDER_ID, null),
                APPROVAL_OPERATOR_REQUIRED);
        // 不存在
        assertServiceException(() -> orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER),
                APPROVAL_SALE_ORDER_NOT_EXISTS);
        // 已审核不能再提交
        mockSaleOrder(ORDER_ID, ErpAuditStatus.APPROVE.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);
        assertServiceException(() -> orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER),
                APPROVAL_ORDER_STATUS_INVALID);
        assertEquals(0, approvalMapper.selectList().size());
    }

    // ========== 销售订单：人工审批 ==========

    @Test
    public void testApproveSaleOrder_manualSuccess() {
        when(thresholdService.isSaleOrderAmountNeedApproval(any())).thenReturn(true);
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), new BigDecimal("200000"), BigDecimal.ZERO);
        mockSaleOrderItems(ErpSaleOrderItemDO.builder().id(ITEM_ID).productId(PRODUCT_ID)
                .count(new BigDecimal("3")).build());
        mockProductExt(PRODUCT_ID, WAREHOUSE_ID, ErpExtMaterialTypeEnum.PURCHASE.getType());
        ErpExtApprovalSubmitRespVO submitResp = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        orderApprovalService.approveSaleOrder(ORDER_ID, APPROVER);

        verify(saleOrderService).updateSaleOrderStatus(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        verify(stockReserveService).reserve(PRODUCT_ID, WAREHOUSE_ID,
                ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), ORDER_ID, ITEM_ID, "XSDD001", new BigDecimal("3"));
        ErpExtApprovalDO record = approvalMapper.selectById(submitResp.getApprovalId());
        assertEquals(ErpExtApprovalStatusEnum.APPROVED.getStatus(), record.getStatus());
        assertEquals(APPROVER, record.getApproverId());
        assertFalse(record.getAutoApproved());
        assertNotNull(record.getApproveTime());
    }

    @Test
    public void testApproveSaleOrder_selfForbidden() {
        when(thresholdService.isSaleOrderAmountNeedApproval(any())).thenReturn(true);
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);
        ErpExtApprovalSubmitRespVO submitResp = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        assertServiceException(() -> orderApprovalService.approveSaleOrder(ORDER_ID, SUBMITTER),
                APPROVAL_SELF_FORBIDDEN);
        verify(saleOrderService, never()).updateSaleOrderStatus(anyLong(), any());
        verifyNoInteractions(stockReserveService);
        assertEquals(ErpExtApprovalStatusEnum.PENDING.getStatus(),
                approvalMapper.selectById(submitResp.getApprovalId()).getStatus());
    }

    @Test
    public void testApproveSaleOrder_notPendingOrStatusInvalid() {
        // 没有待审批记录
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);
        assertServiceException(() -> orderApprovalService.approveSaleOrder(ORDER_ID, APPROVER),
                APPROVAL_NOT_PENDING);
        // 订单不存在
        assertServiceException(() -> orderApprovalService.approveSaleOrder(999L, APPROVER),
                APPROVAL_SALE_ORDER_NOT_EXISTS);
        // 操作人缺失
        assertServiceException(() -> orderApprovalService.approveSaleOrder(ORDER_ID, null),
                APPROVAL_OPERATOR_REQUIRED);
    }

    @Test
    public void testRejectSaleOrder_thenResubmitAndApprove() {
        when(thresholdService.isSaleOrderAmountNeedApproval(any())).thenReturn(true);
        ErpSaleOrderDO order = mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);
        ErpExtApprovalSubmitRespVO submitResp = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        // 驳回原因超长 → 拒绝，记录仍为审批中
        assertServiceException(() -> orderApprovalService.rejectSaleOrder(ORDER_ID, APPROVER, "错".repeat(501)),
                APPROVAL_REJECT_REASON_TOO_LONG);
        assertEquals(ErpExtApprovalStatusEnum.PENDING.getStatus(),
                approvalMapper.selectById(submitResp.getApprovalId()).getStatus());

        orderApprovalService.rejectSaleOrder(ORDER_ID, APPROVER, "  价格有误  ");
        ErpExtApprovalDO rejected = approvalMapper.selectById(submitResp.getApprovalId());
        assertEquals(ErpExtApprovalStatusEnum.REJECTED.getStatus(), rejected.getStatus());
        assertEquals("价格有误", rejected.getRejectReason());
        assertEquals(APPROVER, rejected.getApproverId());
        verify(saleOrderService, never()).updateSaleOrderStatus(anyLong(), any());

        // 驳回后可重新提交（生成新记录，旧记录保留）
        ErpExtApprovalSubmitRespVO resubmit = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);
        assertTrue(resubmit.getApprovalId() > submitResp.getApprovalId());
        assertEquals(2, approvalService.getApprovalList(
                ErpExtApprovalBizTypeEnum.SALE_ORDER.getType(), ORDER_ID).size());

        // 新记录审批通过
        orderApprovalService.approveSaleOrder(ORDER_ID, APPROVER);
        verify(saleOrderService).updateSaleOrderStatus(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        assertEquals(ErpExtApprovalStatusEnum.APPROVED.getStatus(),
                approvalMapper.selectById(resubmit.getApprovalId()).getStatus());
        assertNotNull(order);
    }

    @Test
    public void testWithdrawSaleOrder_onlySubmitter() {
        when(thresholdService.isSaleOrderAmountNeedApproval(any())).thenReturn(true);
        mockSaleOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), BigDecimal.TEN, BigDecimal.ZERO);
        ErpExtApprovalSubmitRespVO submitResp = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);

        // 非提交人不能撤回
        assertServiceException(() -> orderApprovalService.withdrawSaleOrder(ORDER_ID, APPROVER),
                APPROVAL_NOT_SUBMITTER);
        orderApprovalService.withdrawSaleOrder(ORDER_ID, SUBMITTER);
        assertEquals(ErpExtApprovalStatusEnum.WITHDRAWN.getStatus(),
                approvalMapper.selectById(submitResp.getApprovalId()).getStatus());
        // 已撤回后再撤回 → 无待审批记录
        assertServiceException(() -> orderApprovalService.withdrawSaleOrder(ORDER_ID, SUBMITTER),
                APPROVAL_NOT_PENDING);
        // 撤回后可重新提交
        ErpExtApprovalSubmitRespVO resubmit = orderApprovalService.submitSaleOrder(ORDER_ID, SUBMITTER);
        assertEquals(ErpExtApprovalStatusEnum.PENDING.getStatus(), resubmit.getStatus());
    }

    @Test
    public void testGetApprovalList_invalidBizType() {
        assertServiceException(() -> approvalService.getApprovalList(99, 1L), APPROVAL_BIZ_TYPE_INVALID);
        assertTrue(approvalService.getApprovalList(ErpExtApprovalBizTypeEnum.SALE_ORDER.getType(), null).isEmpty());
    }

    // ========== 采购订单 ==========

    @Test
    public void testSubmitPurchaseOrder_autoApprovedNoReserve() {
        mockPurchaseOrder(PURCHASE_ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), new BigDecimal("1000"));

        ErpExtApprovalSubmitRespVO resp = orderApprovalService.submitPurchaseOrder(PURCHASE_ORDER_ID, SUBMITTER);

        assertFalse(resp.getNeedApproval());
        assertEquals(ErpExtApprovalStatusEnum.APPROVED.getStatus(), resp.getStatus());
        verify(orderCounterRepairService).repairPurchaseOrderCounters(PURCHASE_ORDER_ID);
        verify(purchaseOrderService).updatePurchaseOrderStatus(PURCHASE_ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        verifyNoInteractions(stockReserveService, saleOrderService);
        ErpExtApprovalDO record = approvalMapper.selectById(resp.getApprovalId());
        assertEquals(ErpExtApprovalBizTypeEnum.PURCHASE_ORDER.getType(), record.getBizType());
        assertTrue(record.getAutoApproved());
    }

    @Test
    public void testPurchaseOrder_thresholdThenApproveSelfRejectWithdraw() {
        when(thresholdService.isPurchaseOrderAmountNeedApproval(new BigDecimal("60000"))).thenReturn(true);
        mockPurchaseOrder(PURCHASE_ORDER_ID, ErpAuditStatus.PROCESS.getStatus(), new BigDecimal("60000"));
        ErpExtApprovalSubmitRespVO submitResp = orderApprovalService.submitPurchaseOrder(PURCHASE_ORDER_ID, SUBMITTER);
        assertTrue(submitResp.getNeedApproval());
        assertEquals(ErpExtApprovalStatusEnum.PENDING.getStatus(), submitResp.getStatus());
        verify(purchaseOrderService, never()).updatePurchaseOrderStatus(anyLong(), any());

        // 自批禁止
        assertServiceException(() -> orderApprovalService.approvePurchaseOrder(PURCHASE_ORDER_ID, SUBMITTER),
                APPROVAL_SELF_FORBIDDEN);
        // 非提交人不能撤回
        assertServiceException(() -> orderApprovalService.withdrawPurchaseOrder(PURCHASE_ORDER_ID, APPROVER),
                APPROVAL_NOT_SUBMITTER);
        // 提交人撤回
        orderApprovalService.withdrawPurchaseOrder(PURCHASE_ORDER_ID, SUBMITTER);
        assertEquals(ErpExtApprovalStatusEnum.WITHDRAWN.getStatus(),
                approvalMapper.selectById(submitResp.getApprovalId()).getStatus());

        // 重新提交 → 驳回 → 重新提交 → 他人审批通过
        orderApprovalService.submitPurchaseOrder(PURCHASE_ORDER_ID, SUBMITTER);
        orderApprovalService.rejectPurchaseOrder(PURCHASE_ORDER_ID, APPROVER, "交期太晚");
        ErpExtApprovalSubmitRespVO lastSubmit = orderApprovalService.submitPurchaseOrder(PURCHASE_ORDER_ID, SUBMITTER);
        orderApprovalService.approvePurchaseOrder(PURCHASE_ORDER_ID, APPROVER);
        verify(purchaseOrderService).updatePurchaseOrderStatus(PURCHASE_ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        ErpExtApprovalDO approved = approvalMapper.selectById(lastSubmit.getApprovalId());
        assertEquals(ErpExtApprovalStatusEnum.APPROVED.getStatus(), approved.getStatus());
        assertEquals(APPROVER, approved.getApproverId());
        assertFalse(approved.getAutoApproved());
        verifyNoInteractions(stockReserveService);
    }

    @Test
    public void testPurchaseOrder_invalidInputs() {
        assertServiceException(() -> orderApprovalService.submitPurchaseOrder(PURCHASE_ORDER_ID, null),
                APPROVAL_OPERATOR_REQUIRED);
        assertServiceException(() -> orderApprovalService.submitPurchaseOrder(PURCHASE_ORDER_ID, SUBMITTER),
                APPROVAL_PURCHASE_ORDER_NOT_EXISTS);
        mockPurchaseOrder(PURCHASE_ORDER_ID, ErpAuditStatus.APPROVE.getStatus(), BigDecimal.TEN);
        assertServiceException(() -> orderApprovalService.submitPurchaseOrder(PURCHASE_ORDER_ID, SUBMITTER),
                APPROVAL_ORDER_STATUS_INVALID);
        assertServiceException(() -> orderApprovalService.approvePurchaseOrder(PURCHASE_ORDER_ID, APPROVER),
                APPROVAL_NOT_PENDING);
    }

    // ========== 测试数据 ==========

    private ErpSaleOrderDO mockSaleOrder(Long id, Integer status, BigDecimal totalPrice, BigDecimal discountPercent) {
        ErpSaleOrderDO order = ErpSaleOrderDO.builder().id(id).no("XSDD001").status(status)
                .totalPrice(totalPrice).discountPercent(discountPercent).build();
        when(saleOrderService.getSaleOrder(id)).thenReturn(order);
        return order;
    }

    private void mockSaleOrderItems(ErpSaleOrderItemDO... items) {
        List<ErpSaleOrderItemDO> list = items == null ? Collections.emptyList() : Arrays.asList(items);
        when(saleOrderService.getSaleOrderItemListByOrderId(ORDER_ID)).thenReturn(list);
    }

    private void mockProductExt(Long productId, Long defaultWarehouseId, Integer materialType) {
        ErpExtProductDO ext = ErpExtProductDO.builder().productId(productId)
                .defaultWarehouseId(defaultWarehouseId).materialType(materialType).build();
        when(productExtService.getProductExt(productId)).thenReturn(ext);
    }

    private ErpPurchaseOrderDO mockPurchaseOrder(Long id, Integer status, BigDecimal totalPrice) {
        ErpPurchaseOrderDO order = ErpPurchaseOrderDO.builder().id(id).no("CGDD001").status(status)
                .totalPrice(totalPrice).build();
        when(purchaseOrderService.getPurchaseOrder(id)).thenReturn(order);
        return order;
    }

}
