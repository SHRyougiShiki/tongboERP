package cn.iocoder.yudao.module.erpext.service.sale;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpSaleOrderMapper;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderChangeReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderChangeDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderItemExtDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.sale.ErpExtSaleOrderChangeMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtMaterialTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtSaleOrderBizStatusEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveBizTypeEnum;
import cn.iocoder.yudao.module.erpext.service.product.ErpExtProductService;
import cn.iocoder.yudao.module.erpext.service.stock.ErpExtStockReserveService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_BELOW_SHIPPED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_ITEM_EMPTY;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_REASON_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_REASON_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_CHANGE_SHIPPED_ITEM_CHANGED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ITEM_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ITEM_NOT_IN_ORDER;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.SALE_ORDER_EXT_STATUS_INVALID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtSaleOrderChangeServiceImpl} 的单元测试类
 */
@Import(ErpExtSaleOrderChangeServiceImpl.class)
public class ErpExtSaleOrderChangeServiceImplTest extends BaseDbUnitTest {

    private static final Long ORDER_ID = 10L;
    private static final Long ITEM_1 = 100L;
    private static final Long ITEM_2 = 101L;
    private static final Long PRODUCT_1 = 1001L;
    private static final Long PRODUCT_2 = 1002L;
    private static final Integer SALE = ErpExtStockReserveBizTypeEnum.SALE_ORDER.getType();

    @Resource
    private ErpExtSaleOrderChangeService changeService;

    @Resource
    private ErpExtSaleOrderChangeMapper changeMapper;

    @MockitoBean
    private ErpSaleOrderService saleOrderService;

    @MockitoBean
    private ErpSaleOrderMapper saleOrderMapper;

    @MockitoBean
    private ErpExtSaleOrderExtService saleOrderExtService;

    @MockitoBean
    private ErpExtProductService productExtService;

    @MockitoBean
    private ErpExtStockReserveService stockReserveService;

    @BeforeEach
    public void setUp() {
        when(saleOrderExtService.getBizStatus(ORDER_ID))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());
    }

    // ========== 未审核（草稿）变更 ==========

    @Test
    public void testChangeDraft_successAndRecord() {
        mockOrder(ErpAuditStatus.PROCESS.getStatus());
        ErpSaleOrderItemDO oldItem = ErpSaleOrderItemDO.builder()
                .id(ITEM_1).productId(PRODUCT_1).productUnitId(1L)
                .productPrice(new BigDecimal("10")).count(new BigDecimal("5")).build();
        ErpSaleOrderItemDO updatedItem = ErpSaleOrderItemDO.builder()
                .id(ITEM_1).productId(PRODUCT_1).productUnitId(1L)
                .productPrice(new BigDecimal("10")).count(new BigDecimal("8")).build();
        when(saleOrderService.getSaleOrderItemListByOrderId(ORDER_ID))
                .thenReturn(Collections.singletonList(oldItem))
                .thenReturn(Collections.singletonList(updatedItem));

        ErpExtSaleOrderChangeReqVO req = buildReq("  追加数量  ");
        req.setItems(Collections.singletonList(newItem(ITEM_1, PRODUCT_1, new BigDecimal("8"))));

        changeService.changeSaleOrder(req, 1L);

        // 调用上游整单更新，不触碰状态表
        ArgumentCaptor<ErpSaleOrderSaveReqVO> saveCaptor = ArgumentCaptor.forClass(ErpSaleOrderSaveReqVO.class);
        verify(saleOrderService).updateSaleOrder(saveCaptor.capture());
        ErpSaleOrderSaveReqVO saveReq = saveCaptor.getValue();
        assertEquals(ORDER_ID, saveReq.getId());
        assertEquals(1L, saveReq.getCustomerId());
        assertEquals(1, saveReq.getItems().size());
        assertEquals(ITEM_1, saveReq.getItems().get(0).getId());
        assertEquals(0, new BigDecimal("8").compareTo(saveReq.getItems().get(0).getCount()));
        verify(saleOrderMapper, never()).updateById(any(ErpSaleOrderDO.class));
        // 草稿订单没有库存占用，不触发释放/占用
        verifyNoInteractions(stockReserveService);

        List<ErpExtSaleOrderChangeDO> changes = changeService.getChangeList(ORDER_ID);
        assertEquals(1, changes.size());
        ErpExtSaleOrderChangeDO change = changes.get(0);
        assertEquals(1, change.getVersionNo());
        assertEquals("追加数量", change.getChangeReason());
        assertNotNull(change.getBeforeSnapshot());
        assertNotNull(change.getAfterSnapshot());
        assertTrue(change.getBeforeSnapshot().contains("5"));
        assertTrue(change.getAfterSnapshot().contains("8"));
        assertTrue(changeService.getChangeList(null).isEmpty());
    }

    // ========== 已审核订单变更 ==========

    @Test
    public void testChangeApproved_reReserveRemaining() {
        mockOrder(ErpAuditStatus.APPROVE.getStatus());
        ErpSaleOrderItemDO oldItem1 = ErpSaleOrderItemDO.builder()
                .id(ITEM_1).productId(PRODUCT_1).productUnitId(1L).count(new BigDecimal("5"))
                .outCount(new BigDecimal("2")).returnCount(BigDecimal.ZERO).build();
        ErpSaleOrderItemDO oldItem2 = ErpSaleOrderItemDO.builder()
                .id(ITEM_2).productId(PRODUCT_2).productUnitId(1L).count(BigDecimal.ONE).build();
        ErpSaleOrderItemDO updatedItem1 = ErpSaleOrderItemDO.builder()
                .id(ITEM_1).productId(PRODUCT_1).productUnitId(1L).count(new BigDecimal("6"))
                .outCount(new BigDecimal("2")).returnCount(BigDecimal.ZERO).build();
        ErpSaleOrderItemDO updatedItem2 = ErpSaleOrderItemDO.builder()
                .id(ITEM_2).productId(PRODUCT_2).productUnitId(1L).count(BigDecimal.ONE).build();
        when(saleOrderService.getSaleOrderItemListByOrderId(ORDER_ID))
                .thenReturn(Arrays.asList(oldItem1, oldItem2))
                .thenReturn(Arrays.asList(updatedItem1, updatedItem2))
                .thenReturn(Arrays.asList(updatedItem1, updatedItem2));
        // 行扩展指定发货仓库 9，优先于物料默认仓库 1
        when(saleOrderExtService.getItemExtList(ORDER_ID)).thenReturn(Collections.singletonList(
                ErpExtSaleOrderItemExtDO.builder().id(1L).orderId(ORDER_ID).orderItemId(ITEM_1)
                        .warehouseId(9L).isEto(false).build()));
        when(productExtService.getProductExt(PRODUCT_1)).thenReturn(ErpExtProductDO.builder()
                .productId(PRODUCT_1).materialType(ErpExtMaterialTypeEnum.PURCHASE.getType())
                .defaultWarehouseId(1L).build());
        // PRODUCT_2 无物料扩展且行无仓库 → 跳过占用
        when(productExtService.getProductExt(PRODUCT_2)).thenReturn(null);

        ErpExtSaleOrderChangeReqVO req = buildReq("客户加量");
        req.setItems(Arrays.asList(
                newItem(ITEM_1, PRODUCT_1, new BigDecimal("6")),
                newItem(ITEM_2, PRODUCT_2, BigDecimal.ONE)));

        changeService.changeSaleOrder(req, 1L);

        // 已审核订单：临时置为未审核 → 上游更新 → 恢复已审核（同一事务）
        ArgumentCaptor<ErpSaleOrderDO> statusCaptor = ArgumentCaptor.forClass(ErpSaleOrderDO.class);
        verify(saleOrderMapper, times(2)).updateById(statusCaptor.capture());
        List<ErpSaleOrderDO> statusUpdates = statusCaptor.getAllValues();
        assertEquals(ORDER_ID, statusUpdates.get(0).getId());
        assertEquals(ErpAuditStatus.PROCESS.getStatus(), statusUpdates.get(0).getStatus());
        assertEquals(ORDER_ID, statusUpdates.get(1).getId());
        assertEquals(ErpAuditStatus.APPROVE.getStatus(), statusUpdates.get(1).getStatus());
        verify(saleOrderService).updateSaleOrder(any(ErpSaleOrderSaveReqVO.class));

        // 重算占用：先释放全部有效占用，再按未发数量（6 - 已出库 2 = 4）占用，行扩展仓库 9 生效
        verify(stockReserveService).release(SALE, ORDER_ID);
        ArgumentCaptor<BigDecimal> countCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        verify(stockReserveService).reserve(eq(PRODUCT_1), eq(9L), eq(SALE), eq(ORDER_ID),
                eq(ITEM_1), eq("XSDD001"), countCaptor.capture());
        assertEquals(0, new BigDecimal("4").compareTo(countCaptor.getValue()));
        verifyNoMoreInteractions(stockReserveService);

        List<ErpExtSaleOrderChangeDO> changes = changeService.getChangeList(ORDER_ID);
        assertEquals(1, changes.size());
        assertEquals(1, changes.get(0).getVersionNo());
    }

    // ========== 已出库净数量保护 ==========

    @Test
    public void testChange_shippedItemProtectionRules() {
        mockOrder(ErpAuditStatus.APPROVE.getStatus());
        ErpSaleOrderItemDO shippedItem = ErpSaleOrderItemDO.builder()
                .id(ITEM_1).productId(PRODUCT_1).productUnitId(1L).count(new BigDecimal("10"))
                .outCount(new BigDecimal("6")).returnCount(BigDecimal.ONE).build(); // 净出库 5
        when(saleOrderService.getSaleOrderItemListByOrderId(ORDER_ID))
                .thenReturn(Collections.singletonList(shippedItem));

        // 数量低于已出库净数量
        ErpExtSaleOrderChangeReqVO below = buildReq("减量");
        below.setItems(Collections.singletonList(newItem(ITEM_1, PRODUCT_1, new BigDecimal("4"))));
        assertServiceException(() -> changeService.changeSaleOrder(below, 1L),
                SALE_ORDER_EXT_CHANGE_BELOW_SHIPPED, ITEM_1, new BigDecimal("5"));

        // 已出库行不能更换产品
        ErpExtSaleOrderChangeReqVO changedProduct = buildReq("换料");
        changedProduct.setItems(Collections.singletonList(newItem(ITEM_1, PRODUCT_2, new BigDecimal("6"))));
        assertServiceException(() -> changeService.changeSaleOrder(changedProduct, 1L),
                SALE_ORDER_EXT_CHANGE_SHIPPED_ITEM_CHANGED, ITEM_1);

        // 已出库行不能删除
        ErpExtSaleOrderChangeReqVO removed = buildReq("删除已出库行");
        ErpExtSaleOrderChangeReqVO.Item added = newItem(null, PRODUCT_2, BigDecimal.ONE);
        removed.setItems(Collections.singletonList(added));
        assertServiceException(() -> changeService.changeSaleOrder(removed, 1L),
                SALE_ORDER_EXT_CHANGE_SHIPPED_ITEM_CHANGED, ITEM_1);

        // 未知订单项
        ErpExtSaleOrderChangeReqVO unknown = buildReq("未知行");
        unknown.setItems(Collections.singletonList(newItem(999L, PRODUCT_1, BigDecimal.ONE)));
        assertServiceException(() -> changeService.changeSaleOrder(unknown, 1L),
                SALE_ORDER_EXT_ITEM_NOT_IN_ORDER, 999L);

        // 重复订单项
        ErpExtSaleOrderChangeReqVO duplicate = buildReq("重复行");
        duplicate.setItems(Arrays.asList(
                newItem(ITEM_1, PRODUCT_1, new BigDecimal("6")),
                newItem(ITEM_1, PRODUCT_1, new BigDecimal("6"))));
        assertServiceException(() -> changeService.changeSaleOrder(duplicate, 1L),
                SALE_ORDER_EXT_ITEM_DUPLICATE, ITEM_1);

        verify(saleOrderService, never()).updateSaleOrder(any());
        verifyNoInteractions(stockReserveService);
        assertTrue(changeMapper.selectListByOrderId(ORDER_ID).isEmpty());
    }

    @Test
    public void testChange_countEqualsNetShippedAllowed() {
        mockOrder(ErpAuditStatus.PROCESS.getStatus());
        ErpSaleOrderItemDO shippedItem = ErpSaleOrderItemDO.builder()
                .id(ITEM_1).productId(PRODUCT_1).productUnitId(1L).count(new BigDecimal("10"))
                .outCount(new BigDecimal("6")).returnCount(BigDecimal.ONE).build(); // 净出库 5
        when(saleOrderService.getSaleOrderItemListByOrderId(ORDER_ID))
                .thenReturn(Collections.singletonList(shippedItem))
                .thenReturn(Collections.singletonList(shippedItem));

        ErpExtSaleOrderChangeReqVO req = buildReq("缩至已发数量");
        req.setItems(Collections.singletonList(newItem(ITEM_1, PRODUCT_1, new BigDecimal("5"))));

        changeService.changeSaleOrder(req, 1L);

        verify(saleOrderService).updateSaleOrder(any(ErpSaleOrderSaveReqVO.class));
        assertEquals(1, changeService.getChangeList(ORDER_ID).size());
    }

    // ========== 参数与状态校验 ==========

    @Test
    public void testChange_invalidInputs() {
        // 操作人缺失
        assertServiceException(() -> changeService.changeSaleOrder(buildReq("原因"), null),
                APPROVAL_OPERATOR_REQUIRED);

        // 订单不存在
        assertServiceException(() -> changeService.changeSaleOrder(buildReq("原因"), 1L),
                SALE_ORDER_EXT_ORDER_NOT_EXISTS);

        mockOrder(ErpAuditStatus.PROCESS.getStatus());

        // 已取消/已关闭订单不能变更
        when(saleOrderExtService.getBizStatus(ORDER_ID))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.CANCELLED.getStatus());
        assertServiceException(() -> changeService.changeSaleOrder(buildReq("原因"), 1L),
                SALE_ORDER_EXT_STATUS_INVALID);
        when(saleOrderExtService.getBizStatus(ORDER_ID))
                .thenReturn(ErpExtSaleOrderBizStatusEnum.NORMAL.getStatus());

        // 变更原因为空
        assertServiceException(() -> changeService.changeSaleOrder(buildReq("   "), 1L),
                SALE_ORDER_EXT_CHANGE_REASON_REQUIRED);
        // 变更原因超长
        assertServiceException(() -> changeService.changeSaleOrder(buildReq("x".repeat(501)), 1L),
                SALE_ORDER_EXT_CHANGE_REASON_TOO_LONG);
        // 明细为空
        ErpExtSaleOrderChangeReqVO emptyItems = buildReq("原因");
        emptyItems.setItems(Collections.emptyList());
        assertServiceException(() -> changeService.changeSaleOrder(emptyItems, 1L),
                SALE_ORDER_EXT_CHANGE_ITEM_EMPTY);
        ErpExtSaleOrderChangeReqVO nullItems = buildReq("原因");
        nullItems.setItems(null);
        assertServiceException(() -> changeService.changeSaleOrder(nullItems, 1L),
                SALE_ORDER_EXT_CHANGE_ITEM_EMPTY);

        // 订单状态既非未审核也非已审核
        ErpSaleOrderDO unknownStatus = ErpSaleOrderDO.builder()
                .id(ORDER_ID).no("XSDD001").status(0).build();
        when(saleOrderService.getSaleOrder(ORDER_ID)).thenReturn(unknownStatus);
        ErpExtSaleOrderChangeReqVO req = buildReq("原因");
        req.setItems(Collections.singletonList(newItem(ITEM_1, PRODUCT_1, BigDecimal.ONE)));
        assertServiceException(() -> changeService.changeSaleOrder(req, 1L),
                SALE_ORDER_EXT_STATUS_INVALID);

        verify(saleOrderService, never()).updateSaleOrder(any());
        verifyNoInteractions(stockReserveService);
    }

    // ========== 辅助方法 ==========

    private void mockOrder(Integer status) {
        ErpSaleOrderDO order = ErpSaleOrderDO.builder()
                .id(ORDER_ID).no("XSDD001").customerId(1L).status(status).build();
        when(saleOrderService.getSaleOrder(ORDER_ID)).thenReturn(order);
    }

    private ErpExtSaleOrderChangeReqVO buildReq(String reason) {
        ErpExtSaleOrderChangeReqVO req = new ErpExtSaleOrderChangeReqVO();
        req.setId(ORDER_ID);
        req.setCustomerId(1L);
        req.setOrderTime(LocalDateTime.of(2026, 12, 15, 10, 0));
        req.setDiscountPercent(BigDecimal.ZERO);
        req.setChangeReason(reason);
        return req;
    }

    private static ErpExtSaleOrderChangeReqVO.Item newItem(Long id, Long productId, BigDecimal count) {
        ErpExtSaleOrderChangeReqVO.Item item = new ErpExtSaleOrderChangeReqVO.Item();
        item.setId(id);
        item.setProductId(productId);
        item.setProductUnitId(1L);
        item.setProductPrice(new BigDecimal("10"));
        item.setCount(count);
        item.setTaxPercent(new BigDecimal("13"));
        return item;
    }

}
