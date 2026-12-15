package cn.iocoder.yudao.module.erpext.service.stock;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockDO;
import cn.iocoder.yudao.module.erp.service.stock.ErpStockService;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockAvailableRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockReserveDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.stock.ErpExtStockReserveMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtStockReserveStatusEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_BIZ_NO_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_BIZ_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_COUNT_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_NOT_ENOUGH;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.STOCK_RESERVE_PARAM_REQUIRED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtStockReserveServiceImpl} 的单元测试类
 *
 * <p>数据库用真实 Mapper（H2），现存量来源 ErpStockService 用 Mock。
 */
@Import(ErpExtStockReserveServiceImpl.class)
public class ErpExtStockReserveServiceImplTest extends BaseDbUnitTest {

    private static final Long PRODUCT_ID = 1001L;
    private static final Long WAREHOUSE_ID = 1L;
    private static final Integer SALE = 1;
    private static final Integer PROD = 2;

    @Resource
    private ErpExtStockReserveService reserveService;

    @Resource
    private ErpExtStockReserveMapper reserveMapper;

    @MockitoBean
    private ErpStockService erpStockService;

    // ========== reserve ==========

    @Test
    public void testReserve_new() {
        mockStock("10");

        BigDecimal actual = reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 500L, 501L, "SO001", new BigDecimal("3"));

        assertEquals(0, new BigDecimal("3").compareTo(actual));
        List<ErpExtStockReserveDO> actives = reserveMapper.selectActiveList(SALE, 501L, WAREHOUSE_ID);
        assertEquals(1, actives.size());
        ErpExtStockReserveDO r = actives.get(0);
        assertEquals(0, new BigDecimal("3").compareTo(r.getCount()));
        assertEquals(ErpExtStockReserveStatusEnum.ACTIVE.getStatus(), r.getStatus());
        assertEquals(500L, r.getBizId());
        assertEquals("SO001", r.getBizNo());
    }

    @Test
    public void testReserve_capToAvailable() {
        mockStock("5");

        // 请求 8，但可用量只有 5 → 实际占 5
        BigDecimal actual = reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 1L, 2L, null, new BigDecimal("8"));
        assertEquals(0, new BigDecimal("5").compareTo(actual));

        // 可用量已为 0 → 再占用返回 0，不新增记录
        BigDecimal second = reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 1L, 3L, null, new BigDecimal("1"));
        assertEquals(0, BigDecimal.ZERO.compareTo(second));
        assertEquals(0, BigDecimal.ZERO.compareTo(reserveService.getAvailability(PRODUCT_ID, WAREHOUSE_ID).getAvailableCount()));
    }

    @Test
    public void testReserve_accumulateSameBizItem() {
        mockStock("10");

        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 500L, 501L, "SO001", new BigDecimal("2"));
        BigDecimal actual = reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 500L, 501L, "SO001", new BigDecimal("3"));

        assertEquals(0, new BigDecimal("3").compareTo(actual));
        // 同一（业务类型 + 单据行 + 仓库）只保留一条有效记录，数量累加为 5
        List<ErpExtStockReserveDO> actives = reserveMapper.selectActiveList(SALE, 501L, WAREHOUSE_ID);
        assertEquals(1, actives.size());
        assertEquals(0, new BigDecimal("5").compareTo(actives.get(0).getCount()));
    }

    @Test
    public void testReserve_noStock_returnsZero() {
        // 没有 erp_stock 记录：现存量按 0 处理
        when(erpStockService.getStock(PRODUCT_ID, WAREHOUSE_ID)).thenReturn(null);

        BigDecimal actual = reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 1L, 2L, null, new BigDecimal("1"));

        assertEquals(0, BigDecimal.ZERO.compareTo(actual));
        assertEquals(0, reserveMapper.selectList().size());
    }

    @Test
    public void testReserve_invalidParams() {
        // 数量必须 > 0
        assertServiceException(() -> reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 1L, 2L, null, BigDecimal.ZERO),
                STOCK_RESERVE_COUNT_INVALID);
        // 业务类型非法
        assertServiceException(() -> reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, 9, 1L, 2L, null, BigDecimal.ONE),
                STOCK_RESERVE_BIZ_TYPE_INVALID);
        // 必填参数缺失
        assertServiceException(() -> reserveService.reserve(null, WAREHOUSE_ID, SALE, 1L, 2L, null, BigDecimal.ONE),
                STOCK_RESERVE_PARAM_REQUIRED);
        // 单据编号超长（biz_no varchar(64)）
        assertServiceException(() -> reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 1L, 2L,
                "N".repeat(65), BigDecimal.ONE), STOCK_RESERVE_BIZ_NO_TOO_LONG);
    }

    // ========== release ==========

    @Test
    public void testRelease() {
        mockStock("100");
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 101L, "SO100", new BigDecimal("3"));
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 102L, "SO100", new BigDecimal("2"));
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 200L, 201L, "SO200", new BigDecimal("1"));
        List<ErpExtStockReserveDO> before = reserveMapper.selectActiveListByBiz(SALE, 100L);
        assertEquals(2, before.size());

        // 释放单据 100 的全部占用
        BigDecimal released = reserveService.release(SALE, 100L);
        assertEquals(0, new BigDecimal("5").compareTo(released));

        // 幂等：再释放一次返回 0
        BigDecimal again = reserveService.release(SALE, 100L);
        assertEquals(0, BigDecimal.ZERO.compareTo(again));

        // 单据 200 的占用不受影响
        assertEquals(0, new BigDecimal("1").compareTo(reserveService.getReservedCount(PRODUCT_ID, WAREHOUSE_ID, SALE)));
        List<ErpExtStockReserveDO> releasedList = reserveMapper.selectActiveListByBiz(SALE, 100L);
        assertEquals(0, releasedList.size());
        ErpExtStockReserveDO first = reserveMapper.selectById(before.get(0).getId());
        assertNotNull(first);
        assertEquals(ErpExtStockReserveStatusEnum.RELEASED.getStatus(), first.getStatus());
        assertNotNull(first.getReleaseTime());
    }

    // ========== consume ==========

    @Test
    public void testConsume_partialThenFull() {
        mockStock("10");
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 101L, "SO100", new BigDecimal("5"));

        // 部分核销 2 → 剩 3，仍为 ACTIVE
        BigDecimal remain = reserveService.consume(SALE, 101L, WAREHOUSE_ID, new BigDecimal("2"));
        assertEquals(0, new BigDecimal("3").compareTo(remain));
        ErpExtStockReserveDO active = reserveMapper.selectActiveList(SALE, 101L, WAREHOUSE_ID).get(0);
        assertEquals(ErpExtStockReserveStatusEnum.ACTIVE.getStatus(), active.getStatus());
        assertEquals(0, new BigDecimal("3").compareTo(active.getCount()));

        // 核销剩余 3 → 置为 CONSUMED，不再计入占用
        BigDecimal remain2 = reserveService.consume(SALE, 101L, WAREHOUSE_ID, new BigDecimal("3"));
        assertEquals(0, BigDecimal.ZERO.compareTo(remain2));
        assertNull(reserveMapper.selectActiveList(SALE, 101L, WAREHOUSE_ID).stream().findFirst().orElse(null));
        assertEquals(0, BigDecimal.ZERO.compareTo(reserveService.getReservedCount(PRODUCT_ID, WAREHOUSE_ID, SALE)));
    }

    @Test
    public void testConsume_overReserve() {
        mockStock("10");
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 101L, "SO100", new BigDecimal("5"));

        // 核销 6 > 当前占用 5 → 拒绝，数据不变
        assertServiceException(() -> reserveService.consume(SALE, 101L, WAREHOUSE_ID, new BigDecimal("6")),
                STOCK_RESERVE_NOT_ENOUGH);
        assertEquals(0, new BigDecimal("5").compareTo(reserveService.getReservedCount(PRODUCT_ID, WAREHOUSE_ID, SALE)));

        // 没有占用记录时核销 → 拒绝
        assertServiceException(() -> reserveService.consume(SALE, 999L, WAREHOUSE_ID, BigDecimal.ONE),
                STOCK_RESERVE_NOT_ENOUGH);
    }

    @Test
    public void testConsumeUpTo_partialFullAndNoReserve() {
        mockStock("10");
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 101L, "SO100", new BigDecimal("4"));

        // 请求 3 ≤ 占用 4 → 实际核销 3，剩余 1 仍为 ACTIVE
        BigDecimal consumed = reserveService.consumeUpTo(SALE, 101L, WAREHOUSE_ID, new BigDecimal("3"));
        assertEquals(0, new BigDecimal("3").compareTo(consumed));
        ErpExtStockReserveDO active = reserveMapper.selectActiveList(SALE, 101L, WAREHOUSE_ID).get(0);
        assertEquals(ErpExtStockReserveStatusEnum.ACTIVE.getStatus(), active.getStatus());
        assertEquals(0, BigDecimal.ONE.compareTo(active.getCount()));

        // 请求 5 > 剩余 1 → 只核销 1，记录置为 CONSUMED
        BigDecimal consumed2 = reserveService.consumeUpTo(SALE, 101L, WAREHOUSE_ID, new BigDecimal("5"));
        assertEquals(0, BigDecimal.ONE.compareTo(consumed2));
        assertEquals(0, reserveMapper.selectActiveList(SALE, 101L, WAREHOUSE_ID).size());
        assertEquals(0, BigDecimal.ZERO.compareTo(reserveService.getReservedCount(PRODUCT_ID, WAREHOUSE_ID, SALE)));

        // 没有有效占用 → 返回 0 不报错
        assertEquals(0, BigDecimal.ZERO.compareTo(
                reserveService.consumeUpTo(SALE, 999L, WAREHOUSE_ID, BigDecimal.ONE)));
        // 参数校验沿用 consume
        assertServiceException(() -> reserveService.consumeUpTo(SALE, 101L, WAREHOUSE_ID, BigDecimal.ZERO),
                STOCK_RESERVE_COUNT_INVALID);
        assertServiceException(() -> reserveService.consumeUpTo(9, 101L, WAREHOUSE_ID, BigDecimal.ONE),
                STOCK_RESERVE_BIZ_TYPE_INVALID);
        assertServiceException(() -> reserveService.consumeUpTo(SALE, null, WAREHOUSE_ID, BigDecimal.ONE),
                STOCK_RESERVE_PARAM_REQUIRED);
    }

    @Test
    public void testReserve_accumulateUpdatesBizNoAndReleaseReserveAgain() {
        mockStock("10");
        // 首次 bizNo 为空，累加时补充 bizNo 应同步更新
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 101L, null, new BigDecimal("2"));
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 101L, "SO100", new BigDecimal("3"));
        ErpExtStockReserveDO active = reserveMapper.selectActiveList(SALE, 101L, WAREHOUSE_ID).get(0);
        assertEquals("SO100", active.getBizNo());
        assertEquals(0, new BigDecimal("5").compareTo(active.getCount()));

        // 释放后同一单据行再次占用：生成新的有效记录（旧记录保持已释放）
        reserveService.release(SALE, 100L);
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 101L, "SO100", new BigDecimal("1"));
        List<ErpExtStockReserveDO> actives = reserveMapper.selectActiveList(SALE, 101L, WAREHOUSE_ID);
        assertEquals(1, actives.size());
        assertEquals(0, BigDecimal.ONE.compareTo(actives.get(0).getCount()));
        assertEquals(0, new BigDecimal("1").compareTo(reserveService.getReservedCount(PRODUCT_ID, WAREHOUSE_ID, SALE)));
    }

    // ========== getReservedCount / getAvailability ==========

    @Test
    public void testAvailability() {
        mockStock("10");
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 101L, "SO100", new BigDecimal("4"));
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, PROD, 200L, 201L, "WO200", new BigDecimal("2"));

        ErpExtStockAvailableRespVO available = reserveService.getAvailability(PRODUCT_ID, WAREHOUSE_ID);

        assertEquals(PRODUCT_ID, available.getProductId());
        assertEquals(WAREHOUSE_ID, available.getWarehouseId());
        assertEquals(0, new BigDecimal("10").compareTo(available.getStockCount()));
        assertEquals(0, new BigDecimal("4").compareTo(available.getSaleOccupiedCount()));
        assertEquals(0, new BigDecimal("2").compareTo(available.getProdReservedCount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(available.getOtherReservedCount()));
        // 可用量 = 10 - 4 - 2 = 4
        assertEquals(0, new BigDecimal("4").compareTo(available.getAvailableCount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(available.getShortageCount()));
        // 按类型汇总
        assertEquals(0, new BigDecimal("4").compareTo(reserveService.getReservedCount(PRODUCT_ID, WAREHOUSE_ID, SALE)));
        assertEquals(0, new BigDecimal("6").compareTo(reserveService.getReservedCount(PRODUCT_ID, WAREHOUSE_ID, null)));
    }

    @Test
    public void testAvailability_noStockRecord() {
        // 没有 erp_stock 记录：现存量按 0，可用量 0，超占 0
        when(erpStockService.getStock(PRODUCT_ID, WAREHOUSE_ID)).thenReturn(null);

        ErpExtStockAvailableRespVO available = reserveService.getAvailability(PRODUCT_ID, WAREHOUSE_ID);

        assertEquals(0, BigDecimal.ZERO.compareTo(available.getStockCount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(available.getAvailableCount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(available.getShortageCount()));
    }

    @Test
    public void testAvailability_shortageClampedToZero() {
        // 先按现存量 5 占用 5
        mockStock("5");
        reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 101L, "SO100", new BigDecimal("5"));
        // 之后现存量降为 3（如盘亏调整）→ 有效占用 5 > 现存量 3
        mockStock("3");

        ErpExtStockAvailableRespVO available = reserveService.getAvailability(PRODUCT_ID, WAREHOUSE_ID);

        // FR-INV-01：可用量不得为负 → 截断为 0；用 shortageCount 暴露超占 2
        assertEquals(0, new BigDecimal("3").compareTo(available.getStockCount()));
        assertEquals(0, new BigDecimal("5").compareTo(available.getSaleOccupiedCount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(available.getAvailableCount()));
        assertEquals(0, new BigDecimal("2").compareTo(available.getShortageCount()));
        // 超占时不再允许新的占用
        assertEquals(0, BigDecimal.ZERO.compareTo(reserveService.reserve(PRODUCT_ID, WAREHOUSE_ID, SALE, 100L, 102L, "SO100", BigDecimal.ONE)));
    }

    @Test
    public void testAvailability_invalidParams() {
        assertServiceException(() -> reserveService.getAvailability(null, WAREHOUSE_ID), STOCK_RESERVE_PARAM_REQUIRED);
        assertServiceException(() -> reserveService.getAvailability(PRODUCT_ID, null), STOCK_RESERVE_PARAM_REQUIRED);
    }

    @Test
    public void testConsume_invalidParams() {
        // 数量必须 > 0
        assertServiceException(() -> reserveService.consume(SALE, 101L, WAREHOUSE_ID, BigDecimal.ZERO),
                STOCK_RESERVE_COUNT_INVALID);
        // 业务类型非法
        assertServiceException(() -> reserveService.consume(9, 101L, WAREHOUSE_ID, BigDecimal.ONE),
                STOCK_RESERVE_BIZ_TYPE_INVALID);
        // 必填参数缺失
        assertServiceException(() -> reserveService.consume(SALE, null, WAREHOUSE_ID, BigDecimal.ONE),
                STOCK_RESERVE_PARAM_REQUIRED);
    }

    @Test
    public void testRelease_invalidParams() {
        assertServiceException(() -> reserveService.release(9, 100L), STOCK_RESERVE_BIZ_TYPE_INVALID);
        assertServiceException(() -> reserveService.release(SALE, null), STOCK_RESERVE_PARAM_REQUIRED);
    }

    private void mockStock(String count) {
        ErpStockDO stock = new ErpStockDO();
        stock.setProductId(PRODUCT_ID);
        stock.setWarehouseId(WAREHOUSE_ID);
        stock.setCount(new BigDecimal(count));
        when(erpStockService.getStock(PRODUCT_ID, WAREHOUSE_ID)).thenReturn(stock);
    }

}
