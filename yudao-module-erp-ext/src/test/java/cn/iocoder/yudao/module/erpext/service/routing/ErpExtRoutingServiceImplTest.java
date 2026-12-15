package cn.iocoder.yudao.module.erpext.service.routing;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erpext.controller.admin.routing.vo.ErpExtRoutingSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingStepDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.workcenter.ErpExtWorkCenterDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.routing.ErpExtRoutingMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.workcenter.ErpExtWorkCenterMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtLifecycleStatusEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_EFFECTIVE_DATE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_EXPIRE_DATE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_PRODUCT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_PRODUCT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STANDARD_HOURS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_EMPTY;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_NAME_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_NAME_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_NO_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_NO_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_VERSION_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_VERSION_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_VERSION_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_WORK_CENTER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_WORK_CENTER_REQUIRED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtRoutingServiceImpl} 的单元测试类
 */
@Import(ErpExtRoutingServiceImpl.class)
public class ErpExtRoutingServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ErpExtRoutingService routingService;

    @Resource
    private ErpExtRoutingMapper routingMapper;

    @Resource
    private ErpExtWorkCenterMapper workCenterMapper;

    @MockitoBean
    private ErpProductService erpProductService;

    private Long wcId;

    @BeforeEach
    public void setUp() {
        when(erpProductService.getProduct(anyLong())).thenReturn(new ErpProductDO());
        wcId = createWorkCenter("WC01", CommonStatusEnum.ENABLE.getStatus());
    }

    @Test
    public void testSaveRouting_createAndGet() {
        ErpExtRoutingSaveReqVO reqVO = buildReq(1001L, " V1.0 ", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        reqVO.setRemark("标准路线");
        // 故意乱序传入，保存后按工序号升序返回
        reqVO.setSteps(Arrays.asList(
                step(20, "检验", wcId, "0.25", false, true),
                step(10, "粗加工", wcId, null, true, false)));

        Long id = routingService.saveRouting(reqVO);

        ErpExtRoutingDO routing = routingService.getRouting(id);
        assertEquals(1001L, routing.getProductId());
        assertEquals("V1.0", routing.getVersion());
        assertEquals(ErpExtLifecycleStatusEnum.DRAFT.getStatus(), routing.getStatus());
        assertFalse(routing.getDefaultFlag());
        assertEquals(LocalDate.of(2026, 1, 1), routing.getEffectiveDate());
        assertEquals(LocalDate.of(2026, 12, 31), routing.getExpireDate());
        assertEquals("标准路线", routing.getRemark());

        List<ErpExtRoutingStepDO> steps = routingService.getRoutingSteps(id);
        assertEquals(2, steps.size());
        ErpExtRoutingStepDO first = steps.get(0);
        assertEquals(10, first.getStepNo());
        assertEquals("粗加工", first.getStepName());
        assertTrue(first.getSubcontractFlag());
        assertFalse(first.getInspectionFlag());
        assertEquals(0, BigDecimal.ZERO.compareTo(first.getStandardHours()));
        ErpExtRoutingStepDO second = steps.get(1);
        assertEquals(20, second.getStepNo());
        assertEquals("检验", second.getStepName());
        assertTrue(second.getInspectionFlag());
        assertEquals(0, new BigDecimal("0.25").compareTo(second.getStandardHours()));
    }

    @Test
    public void testSaveRouting_updateDraftFullReplace() {
        ErpExtRoutingSaveReqVO createReq = buildReq(1001L, "V1.0", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        createReq.setSteps(new ArrayList<>(Arrays.asList(step(10, "粗加工", wcId, "1", false, false),
                step(20, "精加工", wcId, "1", false, false))));
        Long id = routingService.saveRouting(createReq);

        // 修改草稿：整单覆盖（失效日期清空、工序整体替换）
        ErpExtRoutingSaveReqVO updateReq = buildReq(1001L, "V2.0", LocalDate.of(2026, 2, 1), null);
        updateReq.setId(id);
        updateReq.setRemark("调整");
        updateReq.setSteps(new ArrayList<>(Arrays.asList(step(30, "装配", wcId, "2", false, false))));
        routingService.saveRouting(updateReq);

        ErpExtRoutingDO routing = routingService.getRouting(id);
        assertEquals("V2.0", routing.getVersion());
        assertEquals(LocalDate.of(2026, 2, 1), routing.getEffectiveDate());
        assertNull(routing.getExpireDate());
        assertEquals("调整", routing.getRemark());
        List<ErpExtRoutingStepDO> steps = routingService.getRoutingSteps(id);
        assertEquals(1, steps.size());
        assertEquals(30, steps.get(0).getStepNo());

        // 版本号与其他记录重复
        Long otherId = routingService.saveRouting(withSteps(
                buildReq(1001L, "V1.0", LocalDate.of(2026, 1, 1), null),
                step(10, "粗加工", wcId, "1", false, false)));
        assertNotNull(otherId);
        updateReq.setVersion("V1.0");
        assertServiceException(() -> routingService.saveRouting(updateReq), ROUTING_VERSION_DUPLICATE);
    }

    @Test
    public void testSaveRouting_invalid() {
        // 产品为空
        assertServiceException(() -> routingService.saveRouting(buildReq(null, "V1", LocalDate.of(2026, 1, 1), null)),
                ROUTING_PRODUCT_REQUIRED);
        // 产品不存在
        when(erpProductService.getProduct(9999L)).thenReturn(null);
        assertServiceException(() -> routingService.saveRouting(buildReq(9999L, "V1", LocalDate.of(2026, 1, 1), null)),
                ROUTING_PRODUCT_NOT_EXISTS);
        // 版本为空
        assertServiceException(() -> routingService.saveRouting(buildReq(1001L, " ", LocalDate.of(2026, 1, 1), null)),
                ROUTING_VERSION_REQUIRED);
        // 生效日期为空
        assertServiceException(() -> routingService.saveRouting(buildReq(1001L, "V1", null, null)),
                ROUTING_EFFECTIVE_DATE_REQUIRED);
        // 失效日期不晚于生效日期
        assertServiceException(() -> routingService.saveRouting(buildReq(1001L, "V1",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1))), ROUTING_EXPIRE_DATE_INVALID);
        // 工序为空
        assertServiceException(() -> routingService.saveRouting(buildReq(1001L, "V1", LocalDate.of(2026, 1, 1), null)),
                ROUTING_STEP_EMPTY);
        // 工序号 <= 0
        ErpExtRoutingSaveReqVO badNo = withSteps(step(0, "工序", wcId, null, false, false));
        assertServiceException(() -> routingService.saveRouting(badNo), ROUTING_STEP_NO_INVALID);
        // 工序号重复
        ErpExtRoutingSaveReqVO dupNo = withSteps(step(10, "A", wcId, null, false, false),
                step(10, "B", wcId, null, false, false));
        assertServiceException(() -> routingService.saveRouting(dupNo), ROUTING_STEP_NO_DUPLICATE, 10);
        // 工序名称为空
        assertServiceException(() -> routingService.saveRouting(withSteps(step(10, " ", wcId, null, false, false))),
                ROUTING_STEP_NAME_REQUIRED);
        // 工作中心为空
        assertServiceException(() -> routingService.saveRouting(withSteps(step(10, "A", null, null, false, false))),
                ROUTING_WORK_CENTER_REQUIRED);
        // 工作中心不存在
        assertServiceException(() -> routingService.saveRouting(withSteps(step(10, "A", 9999L, null, false, false))),
                ROUTING_WORK_CENTER_NOT_EXISTS, 9999L);
        // 工作中心已停用
        Long disabledWcId = createWorkCenter("WC99", CommonStatusEnum.DISABLE.getStatus());
        assertServiceException(() -> routingService.saveRouting(withSteps(step(10, "A", disabledWcId, null, false, false))),
                ROUTING_WORK_CENTER_NOT_EXISTS, disabledWcId);
        // 标准工时为负
        assertServiceException(() -> routingService.saveRouting(withSteps(step(10, "A", wcId, "-1", false, false))),
                ROUTING_STANDARD_HOURS_INVALID);
        // 版本号 / 工序名称 / 备注长度超限（绕过 Controller Bean Validation 时由服务层兜底）
        assertServiceException(() -> routingService.saveRouting(withSteps(
                buildReq(1001L, "V".repeat(33), LocalDate.of(2026, 1, 1), null),
                step(10, "A", wcId, null, false, false))), ROUTING_VERSION_TOO_LONG);
        assertServiceException(() -> routingService.saveRouting(withSteps(
                step(10, "名".repeat(101), wcId, null, false, false))), ROUTING_STEP_NAME_TOO_LONG);
        ErpExtRoutingSaveReqVO longRemark = withSteps(step(10, "A", wcId, null, false, false));
        longRemark.setRemark("备".repeat(501));
        assertServiceException(() -> routingService.saveRouting(longRemark), ROUTING_REMARK_TOO_LONG);
        // 非法请求不落库
        assertEquals(0, routingMapper.selectList().size());
    }

    @Test
    public void testLifecycle_defaultEffectiveDisableDelete() {
        // V1：2026-01-01 ~ 2026-05-31
        Long v1 = routingService.saveRouting(withSteps(
                buildReq(1001L, "V1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 5, 31)),
                step(10, "粗加工", wcId, "1", false, false)));
        // 草稿不能设默认
        assertServiceException(() -> routingService.setDefaultRouting(v1), ROUTING_STATUS_INVALID);
        // 草稿可删
        Long draft = routingService.saveRouting(withSteps(
                buildReq(1001L, "V0", LocalDate.of(2026, 1, 1), null),
                step(10, "粗加工", wcId, "1", false, false)));
        routingService.deleteRouting(draft);
        assertNull(routingService.getRouting(draft));
        assertTrue(routingService.getRoutingSteps(draft).isEmpty());
        assertServiceException(() -> routingService.deleteRouting(draft), ROUTING_NOT_EXISTS);

        // V2：2026-06-01 起
        Long v2 = routingService.saveRouting(withSteps(
                buildReq(1001L, "V2", LocalDate.of(2026, 6, 1), null),
                step(10, "精加工", wcId, "1", false, false)));
        // 草稿不会被选中
        assertNull(routingService.getEffectiveRouting(1001L, LocalDate.of(2026, 7, 1)));

        routingService.activateRouting(v1);
        routingService.activateRouting(v2);
        // 状态流转不得覆盖 expireDate/remark（DO 的 ALWAYS 更新策略陷阱）
        assertEquals(LocalDate.of(2026, 5, 31), routingService.getRouting(v1).getExpireDate());
        // 重复生效/修改已生效/删除已生效均拒绝
        assertServiceException(() -> routingService.activateRouting(v1), ROUTING_STATUS_INVALID);
        ErpExtRoutingSaveReqVO modifyActive = withSteps(
                buildReq(1001L, "V1", LocalDate.of(2026, 1, 1), null),
                step(10, "改", wcId, "1", false, false));
        modifyActive.setId(v1);
        assertServiceException(() -> routingService.saveRouting(modifyActive), ROUTING_STATUS_INVALID);
        assertServiceException(() -> routingService.deleteRouting(v1), ROUTING_STATUS_INVALID);

        // 生效日期边界：含当天
        assertEquals(v1, routingService.getEffectiveRouting(1001L, LocalDate.of(2026, 1, 1)).getId());
        assertEquals(v1, routingService.getEffectiveRouting(1001L, LocalDate.of(2026, 5, 31)).getId());
        assertEquals(v2, routingService.getEffectiveRouting(1001L, LocalDate.of(2026, 6, 1)).getId());
        assertNull(routingService.getEffectiveRouting(1001L, LocalDate.of(2025, 12, 31)));

        // 重叠有效期 + 默认优先
        Long v3 = routingService.saveRouting(withSteps(
                buildReq(1001L, "V3", LocalDate.of(2026, 1, 1), null),
                step(10, "通用", wcId, "1", false, false)));
        routingService.activateRouting(v3);
        routingService.setDefaultRouting(v1);
        assertTrue(routingService.getRouting(v1).getDefaultFlag());
        assertFalse(routingService.getRouting(v3).getDefaultFlag());
        routingService.setDefaultRouting(v3);
        assertEquals(v3, routingService.getEffectiveRouting(1001L, LocalDate.of(2026, 3, 1)).getId());
        assertFalse(routingService.getRouting(v1).getDefaultFlag());
        assertTrue(routingService.getRouting(v3).getDefaultFlag());

        // 停用：清默认标记；之后回到按有效期选择（2026-03 选 V1，2026-07 选 V2）
        routingService.disableRouting(v3);
        ErpExtRoutingDO disabled = routingService.getRouting(v3);
        assertEquals(ErpExtLifecycleStatusEnum.DISABLED.getStatus(), disabled.getStatus());
        assertFalse(disabled.getDefaultFlag());
        assertEquals(v1, routingService.getEffectiveRouting(1001L, LocalDate.of(2026, 3, 1)).getId());
        assertEquals(v2, routingService.getEffectiveRouting(1001L, LocalDate.of(2026, 7, 1)).getId());
        assertServiceException(() -> routingService.disableRouting(v3), ROUTING_STATUS_INVALID);
        // 空参数/不存在
        assertNull(routingService.getEffectiveRouting(null, null));
        assertNull(routingService.getEffectiveRouting(9999L, null));
        assertServiceException(() -> routingService.activateRouting(9999L), ROUTING_NOT_EXISTS);
    }

    @Test
    public void testActivate_revalidatesWorkCenter() {
        Long id = routingService.saveRouting(withSteps(
                buildReq(1001L, "V1", LocalDate.of(2026, 1, 1), null),
                step(10, "粗加工", wcId, "1", false, false)));
        // 保存后工作中心被停用 → 生效时拒绝
        ErpExtWorkCenterDO update = new ErpExtWorkCenterDO();
        update.setId(wcId);
        update.setStatus(CommonStatusEnum.DISABLE.getStatus());
        workCenterMapper.updateById(update);
        assertServiceException(() -> routingService.activateRouting(id), ROUTING_WORK_CENTER_NOT_EXISTS, wcId);
    }

    // ========== 辅助方法 ==========

    private Long createWorkCenter(String code, Integer status) {
        ErpExtWorkCenterDO wc = ErpExtWorkCenterDO.builder().code(code).name(code + " 工作中心").status(status).build();
        workCenterMapper.insert(wc);
        return wc.getId();
    }

    private static ErpExtRoutingSaveReqVO buildReq(Long productId, String version, LocalDate effective, LocalDate expire) {
        ErpExtRoutingSaveReqVO reqVO = new ErpExtRoutingSaveReqVO();
        reqVO.setProductId(productId);
        reqVO.setVersion(version);
        reqVO.setEffectiveDate(effective);
        reqVO.setExpireDate(expire);
        return reqVO;
    }

    private static ErpExtRoutingSaveReqVO withSteps(ErpExtRoutingSaveReqVO reqVO, ErpExtRoutingSaveReqVO.Step... steps) {
        reqVO.setSteps(new ArrayList<>(Arrays.asList(steps)));
        return reqVO;
    }

    private static ErpExtRoutingSaveReqVO withSteps(ErpExtRoutingSaveReqVO.Step... steps) {
        return withSteps(buildReq(1001L, "V1", LocalDate.of(2026, 1, 1), null), steps);
    }

    private static ErpExtRoutingSaveReqVO.Step step(int no, String name, Long workCenterId, String hours,
                                                    Boolean subcontract, Boolean inspection) {
        ErpExtRoutingSaveReqVO.Step step = new ErpExtRoutingSaveReqVO.Step();
        step.setStepNo(no);
        step.setStepName(name);
        step.setWorkCenterId(workCenterId);
        step.setStandardHours(hours != null ? new BigDecimal(hours) : null);
        step.setSubcontractFlag(subcontract);
        step.setInspectionFlag(inspection);
        return step;
    }

}
