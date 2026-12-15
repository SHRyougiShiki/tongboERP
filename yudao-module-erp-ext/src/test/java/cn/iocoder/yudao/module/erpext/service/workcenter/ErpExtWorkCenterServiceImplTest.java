package cn.iocoder.yudao.module.erpext.service.workcenter;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingStepDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.workcenter.ErpExtWorkCenterDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.routing.ErpExtRoutingStepMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.workcenter.ErpExtWorkCenterMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_CODE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_CODE_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_IN_USE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_NAME_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_NAME_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_STATUS_INVALID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * {@link ErpExtWorkCenterServiceImpl} 的单元测试类
 */
@Import(ErpExtWorkCenterServiceImpl.class)
public class ErpExtWorkCenterServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ErpExtWorkCenterService workCenterService;

    @Resource
    private ErpExtWorkCenterMapper workCenterMapper;

    @Resource
    private ErpExtRoutingStepMapper routingStepMapper;

    @Test
    public void testCreateAndGet() {
        ErpExtWorkCenterSaveReqVO reqVO = buildSaveReq(null, " WC01 ", " 机加工中心 ", null, "3 台数控车床");
        Long id = workCenterService.createWorkCenter(reqVO);
        assertNotNull(id);

        ErpExtWorkCenterDO wc = workCenterService.getWorkCenter(id);
        assertEquals("WC01", wc.getCode());
        assertEquals("机加工中心", wc.getName());
        assertEquals(CommonStatusEnum.ENABLE.getStatus(), wc.getStatus());
        assertEquals("3 台数控车床", wc.getRemark());
        assertNull(workCenterService.getWorkCenter(null));
        assertNull(workCenterService.getWorkCenter(9999L));
    }

    @Test
    public void testCreate_invalid() {
        // 编码为空
        assertServiceException(() -> workCenterService.createWorkCenter(buildSaveReq(null, "  ", "名称", null, null)),
                WORK_CENTER_CODE_REQUIRED);
        // 名称为空
        assertServiceException(() -> workCenterService.createWorkCenter(buildSaveReq(null, "WC01", " ", null, null)),
                WORK_CENTER_NAME_REQUIRED);
        // 状态非法
        assertServiceException(() -> workCenterService.createWorkCenter(buildSaveReq(null, "WC01", "名称", 9, null)),
                WORK_CENTER_STATUS_INVALID);
        // 长度超限（防止绕过 Controller 校验落库报 500）
        assertServiceException(() -> workCenterService.createWorkCenter(
                buildSaveReq(null, "C".repeat(65), "名称", null, null)), WORK_CENTER_CODE_TOO_LONG);
        assertServiceException(() -> workCenterService.createWorkCenter(
                buildSaveReq(null, "WC01", "名".repeat(101), null, null)), WORK_CENTER_NAME_TOO_LONG);
        assertServiceException(() -> workCenterService.createWorkCenter(
                buildSaveReq(null, "WC01", "名称", null, "备".repeat(501))), WORK_CENTER_REMARK_TOO_LONG);
        assertEquals(0, workCenterMapper.selectList().size());

        // 编码重复
        workCenterService.createWorkCenter(buildSaveReq(null, "WC01", "名称", null, null));
        assertServiceException(() -> workCenterService.createWorkCenter(buildSaveReq(null, "WC01", "另一名称", null, null)),
                WORK_CENTER_CODE_DUPLICATE, "WC01");
    }

    @Test
    public void testUpdate() {
        Long id = workCenterService.createWorkCenter(buildSaveReq(null, "WC01", "机加工中心", null, "备注"));
        Long otherId = workCenterService.createWorkCenter(buildSaveReq(null, "WC02", "装配中心", null, null));

        // 修改并清空备注（未传 remark → null）
        workCenterService.updateWorkCenter(buildSaveReq(id, "WC01-A", "机加工一中心", 1, null));
        ErpExtWorkCenterDO updated = workCenterService.getWorkCenter(id);
        assertEquals("WC01-A", updated.getCode());
        assertEquals("机加工一中心", updated.getName());
        assertEquals(CommonStatusEnum.DISABLE.getStatus(), updated.getStatus());
        assertNull(updated.getRemark());

        // 编码与其他工作中心重复
        assertServiceException(() -> workCenterService.updateWorkCenter(buildSaveReq(id, "WC02", "名称", 0, null)),
                WORK_CENTER_CODE_DUPLICATE, "WC02");
        assertNotNull(otherId);
        // 不存在 / 未传 id
        assertServiceException(() -> workCenterService.updateWorkCenter(buildSaveReq(9999L, "WC99", "名称", 0, null)),
                WORK_CENTER_NOT_EXISTS);
        assertServiceException(() -> workCenterService.updateWorkCenter(buildSaveReq(null, "WC99", "名称", 0, null)),
                WORK_CENTER_NOT_EXISTS);
    }

    @Test
    public void testDelete() {
        Long id = workCenterService.createWorkCenter(buildSaveReq(null, "WC01", "机加工中心", null, null));
        workCenterService.deleteWorkCenter(id);
        assertNull(workCenterService.getWorkCenter(id));
        assertServiceException(() -> workCenterService.deleteWorkCenter(id), WORK_CENTER_NOT_EXISTS);

        // 被工艺路线引用时拒绝删除
        Long inUseId = workCenterService.createWorkCenter(buildSaveReq(null, "WC02", "装配中心", null, null));
        routingStepMapper.insert(ErpExtRoutingStepDO.builder()
                .routingId(1L).stepNo(10).stepName("装配").workCenterId(inUseId)
                .standardHours(BigDecimal.ZERO).subcontractFlag(false).inspectionFlag(false).build());
        assertServiceException(() -> workCenterService.deleteWorkCenter(inUseId), WORK_CENTER_IN_USE);
        assertNotNull(workCenterService.getWorkCenter(inUseId));
    }

    @Test
    public void testPage() {
        workCenterService.createWorkCenter(buildSaveReq(null, "WC01", "机加工中心", 0, null));
        workCenterService.createWorkCenter(buildSaveReq(null, "WC02", "装配中心", 1, null));

        ErpExtWorkCenterPageReqVO reqVO = new ErpExtWorkCenterPageReqVO();
        PageResult<ErpExtWorkCenterDO> all = workCenterService.getWorkCenterPage(reqVO);
        assertEquals(2L, all.getTotal());

        reqVO.setName("机加工");
        assertEquals(1L, workCenterService.getWorkCenterPage(reqVO).getTotal());
        reqVO.setName(null);
        reqVO.setStatus(CommonStatusEnum.DISABLE.getStatus());
        assertEquals(1L, workCenterService.getWorkCenterPage(reqVO).getTotal());
    }

    private static ErpExtWorkCenterSaveReqVO buildSaveReq(Long id, String code, String name, Integer status, String remark) {
        ErpExtWorkCenterSaveReqVO reqVO = new ErpExtWorkCenterSaveReqVO();
        reqVO.setId(id);
        reqVO.setCode(code);
        reqVO.setName(name);
        reqVO.setStatus(status);
        reqVO.setRemark(remark);
        return reqVO;
    }

}
