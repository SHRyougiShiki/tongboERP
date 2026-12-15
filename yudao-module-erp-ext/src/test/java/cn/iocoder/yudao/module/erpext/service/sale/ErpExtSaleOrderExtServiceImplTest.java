package cn.iocoder.yudao.module.erpext.service.sale;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderItemDO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import cn.iocoder.yudao.module.erp.service.stock.ErpWarehouseService;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderExtRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderExtSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderTrackingRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderExtDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderItemExtDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockReserveDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.sale.ErpExtSaleOrderExtMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.sale.ErpExtSaleOrderItemExtMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtSaleOrderBizStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.service.bom.ErpExtBomService;
import cn.iocoder.yudao.module.erpext.service.product.ErpExtProductService;
import cn.iocoder.yudao.module.erpext.service.stock.ErpExtStockReserveService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_BOM_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CANCEL_HAS_EXECUTION;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ITEM_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ITEM_NOT_IN_ORDER;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_PROJECT_NO_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_REASON_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_WAREHOUSE_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtSaleOrderExtServiceImpl} 的单元测试类
 */
@Import(ErpExtSaleOrderExtServiceImpl.class)
public class ErpExtSaleOrderExtServiceImplTest extends BaseDbUnitTest {

    private static final Long ORDER_ID = 10L;
    private static final Long ITEM_1 = 100L;
    private static final Long ITEM_2 = 101L;
    private static final Long WAREHOUSE_ID = 5L;
    private static final Long BOM_ID = 7L;

    @Resource
    private ErpExtSaleOrderExtService saleOrderExtService;

    @Resource
    private ErpExtSaleOrderExtMapper orderExtMapper;

    @Resource
    private ErpExtSaleOrderItemExtMapper itemExtMapper;

    @MockitoBean
    private ErpSaleOrderService saleOrderService;

    @MockitoBean
    private ErpWarehouseService warehouseService;

    @MockitoBean
    private ErpExtBomService bomService;

    @MockitoBean
    private ErpExtProductService productExtService;

    @MockitoBean
    private ErpExtStockReserveService stockReserveService;

    @BeforeEach
    public void setUp() {
        mockOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus());
        mockOrderItems(ErpSaleOrderItemDO.builder().id(ITEM_1).productId(1001L).build(),
                ErpSaleOrderItemDO.builder().id(ITEM_2).productId(1002L).build());
        when(warehouseService.getWarehouse(WAREHOUSE_ID)).thenReturn(mock(cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpWarehouseDO.class));
        when(bomService.getBom(BOM_ID)).thenReturn(mock(cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomDO.class));
    }

    // ========== save / get ==========

    @Test
    public void testSaveSaleOrderExt_createAndGet() {
        ErpExtSaleOrderExtSaveReqVO req = buildReq();
        ErpExtSaleOrderExtSaveReqVO.Item item = new ErpExtSaleOrderExtSaveReqVO.Item();
        item.setOrderItemId(ITEM_1);
        item.setPromisedDate(LocalDate.of(2026, 12, 20));
        item.setWarehouseId(WAREHOUSE_ID);
        item.setIsEto(true);
        item.setBomId(BOM_ID);
        req.setItems(Collections.singletonList(item));

        saleOrderExtService.saveSaleOrderExt(req);

        ErpExtSaleOrderExtDO ext = orderExtMapper.selectByOrderId(ORDER_ID);
        assertNotNull(ext);
        assertEquals(LocalDate.of(2026, 12, 31), ext.getRequiredDate());
        assertEquals("PRJ-1", ext.getProjectNo());
        assertTrue(ext.getIsEto());
        assertEquals(BOM_ID, ext.getBomId());
        assertEquals("备注", ext.getRemark());
        assertEquals(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus(), ext.getBizStatus());

        ErpExtSaleOrderExtRespVO resp = saleOrderExtService.getSaleOrderExt(ORDER_ID);
        assertEquals(ORDER_ID, resp.getOrderId());
        assertEquals("PRJ-1", resp.getProjectNo());
        assertEquals(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus(), resp.getBizStatus());
        assertEquals(1, resp.getItems().size());
        assertEquals(WAREHOUSE_ID, resp.getItems().get(0).getWarehouseId());
        assertEquals(BOM_ID, resp.getItems().get(0).getBomId());
        assertTrue(resp.getItems().get(0).getIsEto());
    }

    @Test
    public void testGetSaleOrderExt_defaultsWhenNoExt() {
        ErpExtSaleOrderExtRespVO resp = saleOrderExtService.getSaleOrderExt(ORDER_ID);

        assertEquals(ORDER_ID, resp.getOrderId());
        assertEquals(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus(), resp.getBizStatus());
        assertEquals(false, resp.getIsEto());
        assertTrue(resp.getItems().isEmpty());
        assertEquals(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus(), saleOrderExtService.getBizStatus(ORDER_ID));
    }

    @Test
    public void testGetSaleOrderExt_orderNotExists() {
        assertServiceException(() -> saleOrderExtService.getSaleOrderExt(999L),
                SALE_ORDER_EXT_ORDER_NOT_EXISTS);
        assertServiceException(() -> saleOrderExtService.getSaleOrderExt(null),
                SALE_ORDER_EXT_ORDER_NOT_EXISTS);
    }

    @Test
    public void testSaveSaleOrderExt_fullReplaceClearsFieldsAndItems() {
        // 第一次：订单头 + 两行扩展
        ErpExtSaleOrderExtSaveReqVO first = buildReq();
        ErpExtSaleOrderExtSaveReqVO.Item item1 = new ErpExtSaleOrderExtSaveReqVO.Item();
        item1.setOrderItemId(ITEM_1);
        item1.setPromisedDate(LocalDate.of(2026, 12, 20));
        item1.setWarehouseId(WAREHOUSE_ID);
        item1.setIsEto(true);
        item1.setBomId(BOM_ID);
        ErpExtSaleOrderExtSaveReqVO.Item item2 = new ErpExtSaleOrderExtSaveReqVO.Item();
        item2.setOrderItemId(ITEM_2);
        item2.setWarehouseId(WAREHOUSE_ID);
        first.setItems(Arrays.asList(item1, item2));
        saleOrderExtService.saveSaleOrderExt(first);
        assertEquals(2, itemExtMapper.selectListByOrderId(ORDER_ID).size());

        // 第二次：订单头可空字段全部清空，仅保留 ITEM_2 且其扩展字段清空
        ErpExtSaleOrderExtSaveReqVO second = new ErpExtSaleOrderExtSaveReqVO();
        second.setOrderId(ORDER_ID);
        second.setIsEto(false);
        ErpExtSaleOrderExtSaveReqVO.Item kept = new ErpExtSaleOrderExtSaveReqVO.Item();
        kept.setOrderItemId(ITEM_2);
        second.setItems(Collections.singletonList(kept));
        saleOrderExtService.saveSaleOrderExt(second);

        ErpExtSaleOrderExtDO ext = orderExtMapper.selectByOrderId(ORDER_ID);
        assertNull(ext.getRequiredDate());
        assertNull(ext.getProjectNo());
        assertNull(ext.getBomId());
        assertNull(ext.getRemark());
        assertEquals(false, ext.getIsEto());
        // 扩展业务状态字段不被 save 覆盖
        assertEquals(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus(), ext.getBizStatus());

        List<ErpExtSaleOrderItemExtDO> itemExts = itemExtMapper.selectListByOrderId(ORDER_ID);
        assertEquals(1, itemExts.size());
        assertEquals(ITEM_2, itemExts.get(0).getOrderItemId());
        assertNull(itemExts.get(0).getPromisedDate());
        assertNull(itemExts.get(0).getWarehouseId());
        assertNull(itemExts.get(0).getBomId());
        assertEquals(false, itemExts.get(0).getIsEto());
    }

    @Test
    public void testSaveSaleOrderExt_validationErrors() {
        // 订单不存在
        ErpExtSaleOrderExtSaveReqVO notExists = buildReq();
        notExists.setOrderId(999L);
        assertServiceException(() -> saleOrderExtService.saveSaleOrderExt(notExists), SALE_ORDER_EXT_ORDER_NOT_EXISTS);

        // 项目号超长
        ErpExtSaleOrderExtSaveReqVO longProjectNo = buildReq();
        longProjectNo.setProjectNo("P".repeat(65));
        assertServiceException(() -> saleOrderExtService.saveSaleOrderExt(longProjectNo), SALE_ORDER_EXT_PROJECT_NO_TOO_LONG);

        // 备注超长
        ErpExtSaleOrderExtSaveReqVO longRemark = buildReq();
        longRemark.setRemark("R".repeat(501));
        assertServiceException(() -> saleOrderExtService.saveSaleOrderExt(longRemark), SALE_ORDER_EXT_REMARK_TOO_LONG);

        // 头 BOM 不存在
        ErpExtSaleOrderExtSaveReqVO badHeaderBom = buildReq();
        badHeaderBom.setBomId(999L);
        assertServiceException(() -> saleOrderExtService.saveSaleOrderExt(badHeaderBom), SALE_ORDER_EXT_BOM_NOT_EXISTS, 999L);

        // 订单项不属于该订单
        ErpExtSaleOrderExtSaveReqVO notInOrderReq = buildReq();
        ErpExtSaleOrderExtSaveReqVO.Item notInOrder = new ErpExtSaleOrderExtSaveReqVO.Item();
        notInOrder.setOrderItemId(999L);
        notInOrderReq.setItems(Collections.singletonList(notInOrder));
        assertServiceException(() -> saleOrderExtService.saveSaleOrderExt(notInOrderReq),
                SALE_ORDER_EXT_ITEM_NOT_IN_ORDER, 999L);

        // 订单项重复
        ErpExtSaleOrderExtSaveReqVO duplicateReq = buildReq();
        ErpExtSaleOrderExtSaveReqVO.Item dup1 = new ErpExtSaleOrderExtSaveReqVO.Item();
        dup1.setOrderItemId(ITEM_1);
        ErpExtSaleOrderExtSaveReqVO.Item dup2 = new ErpExtSaleOrderExtSaveReqVO.Item();
        dup2.setOrderItemId(ITEM_1);
        duplicateReq.setItems(Arrays.asList(dup1, dup2));
        assertServiceException(() -> saleOrderExtService.saveSaleOrderExt(duplicateReq),
                SALE_ORDER_EXT_ITEM_DUPLICATE, ITEM_1);

        // 仓库不存在
        ErpExtSaleOrderExtSaveReqVO badWarehouseReq = buildReq();
        ErpExtSaleOrderExtSaveReqVO.Item badWarehouse = new ErpExtSaleOrderExtSaveReqVO.Item();
        badWarehouse.setOrderItemId(ITEM_1);
        badWarehouse.setWarehouseId(999L);
        badWarehouseReq.setItems(Collections.singletonList(badWarehouse));
        assertServiceException(() -> saleOrderExtService.saveSaleOrderExt(badWarehouseReq),
                SALE_ORDER_EXT_WAREHOUSE_NOT_EXISTS, 999L);

        // 行 BOM 不存在
        ErpExtSaleOrderExtSaveReqVO badBomReq = buildReq();
        ErpExtSaleOrderExtSaveReqVO.Item badBom = new ErpExtSaleOrderExtSaveReqVO.Item();
        badBom.setOrderItemId(ITEM_1);
        badBom.setBomId(999L);
        badBomReq.setItems(Collections.singletonList(badBom));
        assertServiceException(() -> saleOrderExtService.saveSaleOrderExt(badBomReq),
                SALE_ORDER_EXT_BOM_NOT_EXISTS, 999L);

        // 校验失败不产生任何写入
        assertNull(orderExtMapper.selectByOrderId(ORDER_ID));
        assertTrue(itemExtMapper.selectListByOrderId(ORDER_ID).isEmpty());
    }

    // ========== close / cancel ==========

    @Test
    public void testCloseSaleOrder_successAndRules() {
        mockOrder(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        insertExt(ORDER_ID, ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());

        // 操作人缺失
        assertServiceException(() -> saleOrderExtService.closeSaleOrder(ORDER_ID, null, "x"),
                APPROVAL_OPERATOR_REQUIRED);
        // 原因超长
        assertServiceException(() -> saleOrderExtService.closeSaleOrder(ORDER_ID, 1L, "x".repeat(501)),
                SALE_ORDER_EXT_REASON_TOO_LONG);

        saleOrderExtService.closeSaleOrder(ORDER_ID, 1L, "  客户取消剩余部分  ");

        ErpExtSaleOrderExtDO ext = orderExtMapper.selectByOrderId(ORDER_ID);
        assertEquals(ErpExtSaleOrderBizStatusEnum.CLOSED.getStatus(), ext.getBizStatus());
        assertEquals("客户取消剩余部分", ext.getStatusChangeReason());
        assertNotNull(ext.getStatusChangeTime());
        verify(stockReserveService).release(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), ORDER_ID);

        // 重复关闭非法
        assertServiceException(() -> saleOrderExtService.closeSaleOrder(ORDER_ID, 1L, "again"),
                SALE_ORDER_EXT_STATUS_INVALID);
    }

    @Test
    public void testCloseSaleOrder_requiresApprovedAndCreatesExtWhenAbsent() {
        // 未审核订单不允许关闭
        mockOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus());
        assertServiceException(() -> saleOrderExtService.closeSaleOrder(ORDER_ID, 1L, "x"),
                SALE_ORDER_EXT_STATUS_INVALID);
        assertNull(orderExtMapper.selectByOrderId(ORDER_ID));

        // 无扩展记录时先创建再置为已关闭
        mockOrder(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        saleOrderExtService.closeSaleOrder(ORDER_ID, 1L, null);
        ErpExtSaleOrderExtDO ext = orderExtMapper.selectByOrderId(ORDER_ID);
        assertEquals(ErpExtSaleOrderBizStatusEnum.CLOSED.getStatus(), ext.getBizStatus());
        assertNull(ext.getStatusChangeReason());
        verify(stockReserveService).release(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), ORDER_ID);
    }

    @Test
    public void testCancelSaleOrder_successAndRules() {
        mockOrder(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        insertExt(ORDER_ID, ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());

        assertServiceException(() -> saleOrderExtService.cancelSaleOrder(ORDER_ID, null, null),
                APPROVAL_OPERATOR_REQUIRED);

        saleOrderExtService.cancelSaleOrder(ORDER_ID, 1L, "客户撤单");

        ErpExtSaleOrderExtDO ext = orderExtMapper.selectByOrderId(ORDER_ID);
        assertEquals(ErpExtSaleOrderBizStatusEnum.CANCELLED.getStatus(), ext.getBizStatus());
        assertEquals("客户撤单", ext.getStatusChangeReason());
        verify(stockReserveService).release(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), ORDER_ID);

        // 已取消后不可重复操作
        assertServiceException(() -> saleOrderExtService.cancelSaleOrder(ORDER_ID, 1L, "again"),
                SALE_ORDER_EXT_STATUS_INVALID);
        assertServiceException(() -> saleOrderExtService.closeSaleOrder(ORDER_ID, 1L, "close"),
                SALE_ORDER_EXT_STATUS_INVALID);
    }

    @Test
    public void testCancelSaleOrder_rejectedWhenHasExecution() {
        insertExt(ORDER_ID, ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());
        // 订单头有出库数量
        mockOrder(ORDER_ID, ErpAuditStatus.APPROVE.getStatus(), new BigDecimal("2"), BigDecimal.ZERO);
        assertServiceException(() -> saleOrderExtService.cancelSaleOrder(ORDER_ID, 1L, "x"),
                SALE_ORDER_EXT_CANCEL_HAS_EXECUTION);

        // 订单头为 0 但行上有出库数量
        mockOrder(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        mockOrderItems(ErpSaleOrderItemDO.builder().id(ITEM_1).productId(1001L)
                .outCount(new BigDecimal("1")).build());
        assertServiceException(() -> saleOrderExtService.cancelSaleOrder(ORDER_ID, 1L, "x"),
                SALE_ORDER_EXT_CANCEL_HAS_EXECUTION);

        // 行上有退货数量同样拒绝
        mockOrderItems(ErpSaleOrderItemDO.builder().id(ITEM_1).productId(1001L)
                .returnCount(new BigDecimal("1")).build());
        assertServiceException(() -> saleOrderExtService.cancelSaleOrder(ORDER_ID, 1L, "x"),
                SALE_ORDER_EXT_CANCEL_HAS_EXECUTION);

        verify(stockReserveService, never()).release(any(), anyLong());
        assertEquals(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus(),
                orderExtMapper.selectByOrderId(ORDER_ID).getBizStatus());
    }

    @Test
    public void testCancelSaleOrder_unapprovedWithoutExecutionAllowed() {
        mockOrder(ORDER_ID, ErpAuditStatus.PROCESS.getStatus());

        saleOrderExtService.cancelSaleOrder(ORDER_ID, 1L, "未审核撤单");

        assertEquals(ErpExtSaleOrderBizStatusEnum.CANCELLED.getStatus(),
                orderExtMapper.selectByOrderId(ORDER_ID).getBizStatus());
        verify(stockReserveService).release(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), ORDER_ID);
    }

    // ========== tracking ==========

    @Test
    public void testGetTracking_countsOverdueAndFallbacks() {
        LocalDate today = LocalDate.now();
        mockOrder(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        mockOrderItems(
                ErpSaleOrderItemDO.builder().id(ITEM_1).productId(1001L)
                        .count(new BigDecimal("10")).outCount(new BigDecimal("4"))
                        .returnCount(BigDecimal.ONE).build(),
                ErpSaleOrderItemDO.builder().id(ITEM_2).productId(1002L)
                        .count(new BigDecimal("5")).build());

        ErpExtSaleOrderExtDO ext = ErpExtSaleOrderExtDO.builder()
                .orderId(ORDER_ID).requiredDate(today.minusDays(5))
                .projectNo("PRJ-9").isEto(true).bomId(BOM_ID)
                .bizStatus(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus()).build();
        orderExtMapper.insert(ext);
        itemExtMapper.insert(ErpExtSaleOrderItemExtDO.builder()
                .orderId(ORDER_ID).orderItemId(ITEM_1)
                .promisedDate(today.minusDays(3)).warehouseId(WAREHOUSE_ID)
                .isEto(false).build());
        when(productExtService.getProductExt(1002L)).thenReturn(ErpExtProductDO.builder()
                .productId(1002L).materialType(2).defaultWarehouseId(8L).build());
        when(stockReserveService.getActiveReserveList(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType(), ORDER_ID))
                .thenReturn(Arrays.asList(reserve(ITEM_1, new BigDecimal("3")),
                        reserve(ITEM_1, new BigDecimal("2")), reserve(ITEM_2, BigDecimal.ONE)));

        ErpExtSaleOrderTrackingRespVO resp = saleOrderExtService.getTracking(ORDER_ID);

        assertEquals(ORDER_ID, resp.getOrderId());
        assertEquals("XSDD001", resp.getOrderNo());
        assertEquals(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus(), resp.getBizStatus());
        assertEquals(today.minusDays(5), resp.getRequiredDate());
        assertTrue(resp.getIsEto());
        assertEquals(2, resp.getItems().size());

        ErpExtSaleOrderTrackingRespVO.Item first = resp.getItems().get(0);
        assertEquals(ITEM_1, first.getOrderItemId());
        assertEquals(0, new BigDecimal("10").compareTo(first.getCount()));
        assertEquals(0, new BigDecimal("4").compareTo(first.getOutCount()));
        assertEquals(0, BigDecimal.ONE.compareTo(first.getReturnCount()));
        // 未发 = 10 - 4 + 1 = 7
        assertEquals(0, new BigDecimal("7").compareTo(first.getUnshippedCount()));
        // 有效占用按订单行汇总：3 + 2 = 5
        assertEquals(0, new BigDecimal("5").compareTo(first.getReservedCount()));
        assertEquals(today.minusDays(3), first.getPromisedDate());
        assertEquals(WAREHOUSE_ID, first.getWarehouseId());
        assertEquals(Long.valueOf(3), first.getOverdueDays());
        assertTrue(first.getIsEto()); // 继承订单头 ETO 标记
        assertEquals(BOM_ID, first.getBomId()); // 行未配 BOM 时回退订单头

        ErpExtSaleOrderTrackingRespVO.Item second = resp.getItems().get(1);
        assertEquals(ITEM_2, second.getOrderItemId());
        assertEquals(0, new BigDecimal("5").compareTo(second.getUnshippedCount()));
        assertEquals(0, new BigDecimal("1").compareTo(second.getReservedCount()));
        // 行未配承诺交期 → 回退订单要求交期；未配仓库 → 回退物料默认仓库
        assertEquals(today.minusDays(5), second.getPromisedDate());
        assertEquals(8L, second.getWarehouseId());
        assertEquals(Long.valueOf(5), second.getOverdueDays());
        assertTrue(second.getIsEto());
        assertEquals(BOM_ID, second.getBomId());
    }

    @Test
    public void testGetTracking_closedOrderNoOverdueAndReserveDefaults() {
        LocalDate today = LocalDate.now();
        ErpSaleOrderDO order = mockOrder(ORDER_ID, ErpAuditStatus.APPROVE.getStatus());
        order.setTotalCount(new BigDecimal("5"));
        order.setTotalPrice(new BigDecimal("50"));
        mockOrderItems(ErpSaleOrderItemDO.builder().id(ITEM_1).productId(1001L)
                .count(new BigDecimal("5")).outCount(new BigDecimal("6")).build());
        orderExtMapper.insert(ErpExtSaleOrderExtDO.builder()
                .orderId(ORDER_ID).requiredDate(today.minusDays(5))
                .isEto(false).bizStatus(ErpExtSaleOrderBizStatusEnum.CLOSED.getStatus()).build());
        when(stockReserveService.getActiveReserveList(any(), anyLong())).thenReturn(null);

        ErpExtSaleOrderTrackingRespVO resp = saleOrderExtService.getTracking(ORDER_ID);

        assertEquals(ErpExtSaleOrderBizStatusEnum.CLOSED.getStatus(), resp.getBizStatus());
        assertEquals(0, new BigDecimal("5").compareTo(resp.getTotalCount()));
        assertEquals(0, new BigDecimal("50").compareTo(resp.getTotalPrice()));
        ErpExtSaleOrderTrackingRespVO.Item item = resp.getItems().get(0);
        // 超发：未发数量截断为 0
        assertEquals(0, BigDecimal.ZERO.compareTo(item.getUnshippedCount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(item.getReservedCount()));
        // 已关闭订单不计算逾期
        assertEquals(Long.valueOf(0), item.getOverdueDays());
    }

    @Test
    public void testGetTracking_orderNotExists() {
        assertServiceException(() -> saleOrderExtService.getTracking(999L),
                SALE_ORDER_EXT_ORDER_NOT_EXISTS);
        verifyNoInteractions(stockReserveService);
    }

    // ========== 辅助方法 ==========

    private ErpExtSaleOrderExtSaveReqVO buildReq() {
        ErpExtSaleOrderExtSaveReqVO req = new ErpExtSaleOrderExtSaveReqVO();
        req.setOrderId(ORDER_ID);
        req.setRequiredDate(LocalDate.of(2026, 12, 31));
        req.setProjectNo("  PRJ-1  ");
        req.setIsEto(true);
        req.setBomId(BOM_ID);
        req.setRemark("备注");
        return req;
    }

    private void insertExt(Long orderId, Integer bizStatus) {
        orderExtMapper.insert(ErpExtSaleOrderExtDO.builder()
                .orderId(orderId).isEto(false).bizStatus(bizStatus).build());
    }

    private ErpSaleOrderDO mockOrder(Long orderId, Integer status) {
        return mockOrder(orderId, status, null, null);
    }

    private ErpSaleOrderDO mockOrder(Long orderId, Integer status,
                                     BigDecimal outCount, BigDecimal returnCount) {
        ErpSaleOrderDO order = ErpSaleOrderDO.builder().id(orderId).no("XSDD001")
                .customerId(1L).status(status).outCount(outCount).returnCount(returnCount).build();
        when(saleOrderService.getSaleOrder(orderId)).thenReturn(order);
        return order;
    }

    private void mockOrderItems(ErpSaleOrderItemDO... items) {
        when(saleOrderService.getSaleOrderItemListByOrderId(ORDER_ID)).thenReturn(Arrays.asList(items));
    }

    private static ErpExtStockReserveDO reserve(Long bizItemId, BigDecimal count) {
        return ErpExtStockReserveDO.builder()
                .bizType(ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType())
                .bizId(ORDER_ID).bizItemId(bizItemId).count(count).build();
    }

}
