package cn.iocoder.yudao.module.erpext.service.bom;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomCopyReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomExpandReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomExpandRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomWhereUsedRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomLineDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.bom.ErpExtBomLineMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.bom.ErpExtBomMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtLifecycleStatusEnum;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtApprovalThresholdService;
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
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_APPROVAL_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_COMPONENT_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_COMPONENT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_COMPONENT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_COMPONENT_SELF;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_CYCLE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_EFFECTIVE_DATE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_EXPAND_QUANTITY_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_EXPIRE_DATE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_LINE_EMPTY;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_LOSS_RATE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_NOT_ACTIVE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_PROCESS_NO_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_PRODUCT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_PRODUCT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_QUANTITY_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_QUANTITY_OUT_OF_RANGE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_SUPPLY_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_VERSION_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_VERSION_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_VERSION_TOO_LONG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtBomServiceImpl} 与 {@link ErpExtBomExpandServiceImpl} 的单元测试类
 */
@Import({ErpExtBomServiceImpl.class, ErpExtBomExpandServiceImpl.class})
public class ErpExtBomServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ErpExtBomService bomService;

    @Resource
    private ErpExtBomExpandService bomExpandService;

    @Resource
    private ErpExtBomMapper bomMapper;

    @Resource
    private ErpExtBomLineMapper bomLineMapper;

    @MockitoBean
    private ErpProductService erpProductService;

    @MockitoBean
    private ErpExtApprovalThresholdService approvalThresholdService;

    @BeforeEach
    public void setUp() {
        when(erpProductService.getProduct(anyLong())).thenReturn(new ErpProductDO());
    }

    // ========== 保存 / 校验 ==========

    @Test
    public void testSaveBom_create() {
        ErpExtBomSaveReqVO reqVO = buildReq(1001L, " V1.0 ", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        reqVO.setRemark("标准 BOM");
        reqVO.setLines(new ArrayList<>(Arrays.asList(
                line(2001L, "2.5", "5", 1, 10),
                line(2002L, "3", null, 2, null))));

        Long id = bomService.saveBom(reqVO);

        ErpExtBomDO bom = bomService.getBom(id);
        assertEquals(1001L, bom.getProductId());
        assertEquals("V1.0", bom.getVersion());
        assertEquals(ErpExtLifecycleStatusEnum.DRAFT.getStatus(), bom.getStatus());
        assertFalse(bom.getDefaultFlag());
        assertEquals(LocalDate.of(2026, 1, 1), bom.getEffectiveDate());
        assertEquals(LocalDate.of(2026, 12, 31), bom.getExpireDate());
        assertEquals("标准 BOM", bom.getRemark());

        List<ErpExtBomLineDO> lines = bomService.getBomLines(id);
        assertEquals(2, lines.size());
        ErpExtBomLineDO first = lines.get(0);
        assertEquals(1, first.getLineNo());
        assertEquals(2001L, first.getComponentProductId());
        assertEquals(0, new BigDecimal("2.5").compareTo(first.getQuantity()));
        assertEquals(0, new BigDecimal("5").compareTo(first.getLossRate()));
        assertEquals(1, first.getSupplyType());
        assertEquals(10, first.getProcessNo());
        ErpExtBomLineDO second = lines.get(1);
        assertEquals(2, second.getLineNo());
        assertEquals(0, BigDecimal.ZERO.compareTo(second.getLossRate()));
        assertNull(second.getProcessNo());
    }

    @Test
    public void testSaveBom_invalid() {
        when(erpProductService.getProduct(9999L)).thenReturn(null);
        when(erpProductService.getProduct(8888L)).thenReturn(null);
        LocalDate eff = LocalDate.of(2026, 1, 1);

        // 父件为空 / 不存在
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(null, "V1", eff, null),
                line(2001L, "1", null, 2, null))), BOM_PRODUCT_REQUIRED);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(9999L, "V1", eff, null),
                line(2001L, "1", null, 2, null))), BOM_PRODUCT_NOT_EXISTS);
        // 版本为空
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, " ", eff, null),
                line(2001L, "1", null, 2, null))), BOM_VERSION_REQUIRED);
        // 生效日期为空 / 失效日期不晚于生效日期
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", null, null),
                line(2001L, "1", null, 2, null))), BOM_EFFECTIVE_DATE_REQUIRED);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, eff),
                line(2001L, "1", null, 2, null))), BOM_EXPIRE_DATE_INVALID);
        // 明细为空
        assertServiceException(() -> bomService.saveBom(buildReq(1001L, "V1", eff, null)), BOM_LINE_EMPTY);
        // 子件为空 / 子件=父件 / 子件重复 / 子件不存在
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(null, "1", null, 2, null))), BOM_COMPONENT_REQUIRED);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(1001L, "1", null, 2, null))), BOM_COMPONENT_SELF);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "1", null, 2, null), line(2001L, "2", null, 2, null))), BOM_COMPONENT_DUPLICATE, 2001L);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(8888L, "1", null, 2, null))), BOM_COMPONENT_NOT_EXISTS, 8888L);
        // 用量 / 损耗率 / 供应类型 / 工序号
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "0", null, 2, null))), BOM_QUANTITY_INVALID);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "-1", null, 2, null))), BOM_QUANTITY_INVALID);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "1", "-0.1", 2, null))), BOM_LOSS_RATE_INVALID);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "1", "100.01", 2, null))), BOM_LOSS_RATE_INVALID);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "1", null, 9, null))), BOM_SUPPLY_TYPE_INVALID);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "1", null, 2, 0))), BOM_PROCESS_NO_INVALID);
        // 版本号 / 备注长度超限 + 用量精度超出 decimal(24,6)
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V".repeat(33), eff, null),
                line(2001L, "1", null, 2, null))), BOM_VERSION_TOO_LONG);
        ErpExtBomSaveReqVO longRemark = withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "1", null, 2, null));
        longRemark.setRemark("备".repeat(501));
        assertServiceException(() -> bomService.saveBom(longRemark), BOM_REMARK_TOO_LONG);
        ErpExtBomSaveReqVO longLineRemark = withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "1", null, 2, null));
        longLineRemark.getLines().get(0).setRemark("备".repeat(501));
        assertServiceException(() -> bomService.saveBom(longLineRemark), BOM_REMARK_TOO_LONG);
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "1.1234567", null, 2, null))), BOM_QUANTITY_OUT_OF_RANGE);
        // 非法请求不落库
        assertEquals(0, bomMapper.selectList().size());

        // 版本重复
        createActiveBom(1001L, "V1", eff, line(2001L, "1", null, 2, null));
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1001L, "V1", eff, null),
                line(2001L, "1", null, 2, null))), BOM_VERSION_DUPLICATE);
    }

    @Test
    public void testSaveBom_updateDraftFullReplace() {
        Long id = bomService.saveBom(withLines(buildReq(1001L, "V1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)),
                line(2001L, "1", null, 2, null), line(2002L, "1", null, 2, null)));
        bomService.getBom(id).getRemark();
        // 更新草稿：整单覆盖（版本、日期、备注清空，明细整体替换）
        ErpExtBomSaveReqVO updateReq = withLines(buildReq(1001L, "V2", LocalDate.of(2026, 2, 1), null),
                line(2003L, "2", "10", 1, 10));
        updateReq.setId(id);
        bomService.saveBom(updateReq);

        ErpExtBomDO bom = bomService.getBom(id);
        assertEquals("V2", bom.getVersion());
        assertEquals(LocalDate.of(2026, 2, 1), bom.getEffectiveDate());
        assertNull(bom.getExpireDate());
        assertNull(bom.getRemark());
        List<ErpExtBomLineDO> lines = bomService.getBomLines(id);
        assertEquals(1, lines.size());
        assertEquals(2003L, lines.get(0).getComponentProductId());
        assertEquals(1, lines.get(0).getLineNo());

        // 已生效不可修改
        bomService.activateBom(id);
        assertServiceException(() -> bomService.saveBom(updateReq), BOM_STATUS_INVALID);
    }

    @Test
    public void testCycleDetection_saveAndActivate() {
        LocalDate eff = LocalDate.of(2026, 1, 1);
        // 2 → 3 生效，3 → 1 生效（此时 1 没有生效 BOM，不构成循环）
        createActiveBom(2L, "V1", eff, line(3L, "1", null, 1, null));
        createActiveBom(3L, "V1", eff, line(1L, "1", null, 1, null));
        // 保存 1 → 2：1 → 2 → 3 → 1 循环，保存时即拒绝
        assertServiceException(() -> bomService.saveBom(withLines(buildReq(1L, "V1", eff, null),
                line(2L, "1", null, 1, null))), BOM_CYCLE, "1 → 2 → 3 → 1");

        // 生效时二次校验：10 → 20 草稿；20 → 10 保存并生效（10 尚无生效 BOM）；再生效 10 → 20 时应拒绝
        Long a = bomService.saveBom(withLines(buildReq(10L, "V1", eff, null), line(20L, "1", null, 1, null)));
        Long b = bomService.saveBom(withLines(buildReq(20L, "V1", eff, null), line(10L, "1", null, 1, null)));
        bomService.activateBom(b);
        assertServiceException(() -> bomService.activateBom(a), BOM_CYCLE, "10 → 20 → 10");
        assertEquals(ErpExtLifecycleStatusEnum.DRAFT.getStatus(), bomService.getBom(a).getStatus());
    }

    @Test
    public void testActivate_approvalRequired() {
        when(approvalThresholdService.isBomApprovalEnabled()).thenReturn(true);
        Long id = bomService.saveBom(withLines(buildReq(1001L, "V1", LocalDate.of(2026, 1, 1), null),
                line(2001L, "1", null, 2, null)));

        assertServiceException(() -> bomService.activateBom(id), BOM_APPROVAL_REQUIRED);
        assertEquals(ErpExtLifecycleStatusEnum.DRAFT.getStatus(), bomService.getBom(id).getStatus());
    }

    @Test
    public void testLifecycle_defaultEffectiveDisableDelete() {
        LocalDate eff = LocalDate.of(2026, 1, 1);
        // V1：2026-01-01 ~ 2026-05-31
        Long v1 = createActiveBom(1001L, "V1", LocalDate.of(2026, 1, 1), line(2001L, "1", null, 2, null));
        ErpExtBomDO v1Bom = bomService.getBom(v1);
        v1Bom.setExpireDate(LocalDate.of(2026, 5, 31));
        v1Bom.setRemark("保留备注");
        bomMapper.updateById(v1Bom);
        // 多版本：V2 从 2026-06-01 起
        Long v2 = createActiveBom(1001L, "V2", LocalDate.of(2026, 6, 1), line(2001L, "1", null, 2, null));
        // 草稿不参与生效选择
        assertNull(bomService.resolveActiveBom(1002L, LocalDate.of(2026, 7, 1)));
        // 生效/失效日期边界（含当天）
        assertEquals(v1, bomService.resolveActiveBom(1001L, LocalDate.of(2026, 1, 1)).getId());
        assertEquals(v1, bomService.resolveActiveBom(1001L, LocalDate.of(2026, 5, 31)).getId());
        assertEquals(v2, bomService.resolveActiveBom(1001L, LocalDate.of(2026, 6, 1)).getId());
        assertEquals(v2, bomService.resolveActiveBom(1001L, LocalDate.of(2026, 7, 1)).getId());
        assertNull(bomService.resolveActiveBom(1001L, LocalDate.of(2025, 12, 31)));

        // 默认版本优先
        Long v3 = createActiveBom(1001L, "V3", eff, line(2001L, "1", null, 2, null));
        bomService.setDefaultBom(v3);
        assertEquals(v3, bomService.resolveActiveBom(1001L, LocalDate.of(2026, 7, 1)).getId());
        assertTrue(bomService.getBom(v3).getDefaultFlag());
        bomService.setDefaultBom(v1);
        assertFalse(bomService.getBom(v3).getDefaultFlag());
        assertTrue(bomService.getBom(v1).getDefaultFlag());
        // 状态流转不得覆盖 expireDate/remark（DO 的 ALWAYS 更新策略陷阱）
        assertEquals(LocalDate.of(2026, 5, 31), bomService.getBom(v1).getExpireDate());
        assertEquals("保留备注", bomService.getBom(v1).getRemark());

        // 停用：清默认标记，其他状态不允许停用；已生效不可删除/重复生效
        bomService.disableBom(v3);
        ErpExtBomDO disabled = bomService.getBom(v3);
        assertEquals(ErpExtLifecycleStatusEnum.DISABLED.getStatus(), disabled.getStatus());
        assertFalse(disabled.getDefaultFlag());
        assertServiceException(() -> bomService.disableBom(v3), BOM_STATUS_INVALID);
        assertServiceException(() -> bomService.activateBom(v3), BOM_STATUS_INVALID);
        assertServiceException(() -> bomService.deleteBom(v3), BOM_STATUS_INVALID);
        assertServiceException(() -> bomService.setDefaultBom(v3), BOM_STATUS_INVALID);

        // 草稿可删
        Long draft = bomService.saveBom(withLines(buildReq(1002L, "V1", eff, null), line(2001L, "1", null, 2, null)));
        // 草稿不能设默认
        assertServiceException(() -> bomService.setDefaultBom(draft), BOM_STATUS_INVALID);
        bomService.deleteBom(draft);
        assertNull(bomService.getBom(draft));
        assertTrue(bomService.getBomLines(draft).isEmpty());
        assertServiceException(() -> bomService.deleteBom(draft), BOM_NOT_EXISTS);
        assertServiceException(() -> bomService.activateBom(9999L), BOM_NOT_EXISTS);
        assertNull(bomService.resolveActiveBom(9999L, null));
        assertNull(bomService.resolveActiveBom(null, null));
    }

    @Test
    public void testCopyBom() {
        Long sourceId = createActiveBom(1001L, "V1", LocalDate.of(2026, 1, 1),
                line(2001L, "2", "5", 1, 10), line(2002L, "3", null, 2, null));
        ErpExtBomDO source = bomService.getBom(sourceId);
        source.setExpireDate(LocalDate.of(2026, 12, 31));
        bomMapper.updateById(source);

        // 指定新版本与生效日期：失效日期以入参为准（未传即空），备注沿用源
        ErpExtBomCopyReqVO reqVO = new ErpExtBomCopyReqVO();
        reqVO.setSourceId(sourceId);
        reqVO.setNewVersion("V2");
        reqVO.setEffectiveDate(LocalDate.of(2027, 1, 1));
        Long newId = bomService.copyBom(reqVO);
        assertNotNull(newId);
        ErpExtBomDO copied = bomService.getBom(newId);
        assertEquals(1001L, copied.getProductId());
        assertEquals("V2", copied.getVersion());
        assertEquals(ErpExtLifecycleStatusEnum.DRAFT.getStatus(), copied.getStatus());
        assertFalse(copied.getDefaultFlag());
        assertEquals(LocalDate.of(2027, 1, 1), copied.getEffectiveDate());
        assertNull(copied.getExpireDate());
        List<ErpExtBomLineDO> copiedLines = bomService.getBomLines(newId);
        assertEquals(2, copiedLines.size());
        assertEquals(2001L, copiedLines.get(0).getComponentProductId());
        assertEquals(0, new BigDecimal("2").compareTo(copiedLines.get(0).getQuantity()));
        assertEquals(0, new BigDecimal("5").compareTo(copiedLines.get(0).getLossRate()));
        assertEquals(1, copiedLines.get(0).getSupplyType());
        assertEquals(10, copiedLines.get(0).getProcessNo());
        assertEquals(2002L, copiedLines.get(1).getComponentProductId());

        // 只传新版本：生效/失效日期、备注沿用源
        ErpExtBomCopyReqVO inheritReq = new ErpExtBomCopyReqVO();
        inheritReq.setSourceId(sourceId);
        inheritReq.setNewVersion("V3");
        Long inheritId = bomService.copyBom(inheritReq);
        ErpExtBomDO inherited = bomService.getBom(inheritId);
        assertEquals(LocalDate.of(2026, 1, 1), inherited.getEffectiveDate());
        assertEquals(LocalDate.of(2026, 12, 31), inherited.getExpireDate());
        assertEquals(source.getRemark(), inherited.getRemark());

        // 版本重复 / 新版本为空 / 源不存在 / 失效日期非法
        ErpExtBomCopyReqVO dupReq = new ErpExtBomCopyReqVO();
        dupReq.setSourceId(sourceId);
        dupReq.setNewVersion("V1");
        assertServiceException(() -> bomService.copyBom(dupReq), BOM_VERSION_DUPLICATE);
        ErpExtBomCopyReqVO blankReq = new ErpExtBomCopyReqVO();
        blankReq.setSourceId(sourceId);
        blankReq.setNewVersion(" ");
        assertServiceException(() -> bomService.copyBom(blankReq), BOM_VERSION_REQUIRED);
        ErpExtBomCopyReqVO missingReq = new ErpExtBomCopyReqVO();
        missingReq.setSourceId(9999L);
        missingReq.setNewVersion("V9");
        assertServiceException(() -> bomService.copyBom(missingReq), BOM_NOT_EXISTS);
        ErpExtBomCopyReqVO badDateReq = new ErpExtBomCopyReqVO();
        badDateReq.setSourceId(sourceId);
        badDateReq.setNewVersion("V8");
        badDateReq.setEffectiveDate(LocalDate.of(2027, 1, 1));
        badDateReq.setExpireDate(LocalDate.of(2027, 1, 1));
        assertServiceException(() -> bomService.copyBom(badDateReq), BOM_EXPIRE_DATE_INVALID);
    }

    @Test
    public void testCopyBom_cycleRejected() {
        // A(1001) V1 有效期 2026 年（A→B）；B(2001) V1 从 2027 年起（B→A），两者不重叠故均可生效
        ErpExtBomSaveReqVO reqA = buildReq(1001L, "V1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        reqA.setLines(new ArrayList<>(java.util.Collections.singletonList(line(2001L, "1", null, 2, null))));
        Long bomA = bomService.saveBom(reqA);
        bomService.activateBom(bomA);
        createActiveBom(2001L, "V1", LocalDate.of(2027, 1, 1), line(1001L, "1", null, 2, null));

        // 复制 A 并平移到 2027 年生效：2027 年已存在 B→A，复制出的草稿会形成循环，应在复制时拒绝
        ErpExtBomCopyReqVO copyReq = new ErpExtBomCopyReqVO();
        copyReq.setSourceId(bomA);
        copyReq.setNewVersion("V2");
        copyReq.setEffectiveDate(LocalDate.of(2027, 1, 1));
        assertServiceException(() -> bomService.copyBom(copyReq), BOM_CYCLE, "1001 → 2001 → 1001");
        assertEquals(2, bomMapper.selectList().size());

        // 新版本号超长
        ErpExtBomCopyReqVO longVersionReq = new ErpExtBomCopyReqVO();
        longVersionReq.setSourceId(bomA);
        longVersionReq.setNewVersion("V".repeat(33));
        assertServiceException(() -> bomService.copyBom(longVersionReq), BOM_VERSION_TOO_LONG);
    }

    @Test
    public void testWhereUsed() {
        createActiveBom(1001L, "V1", LocalDate.of(2026, 1, 1),
                line(2001L, "2", "5", 1, 10), line(2002L, "3", null, 2, null));
        bomService.saveBom(withLines(buildReq(1003L, "V1", LocalDate.of(2026, 1, 1), null),
                line(2001L, "4", null, 2, null)));

        List<ErpExtBomWhereUsedRespVO> refs = bomService.getWhereUsed(2001L);
        assertEquals(2, refs.size());
        assertEquals(1001L, refs.get(0).getParentProductId());
        assertEquals("V1", refs.get(0).getVersion());
        assertEquals(ErpExtLifecycleStatusEnum.ACTIVE.getStatus(), refs.get(0).getStatus());
        assertEquals(0, new BigDecimal("2").compareTo(refs.get(0).getQuantity()));
        assertEquals(10, refs.get(0).getProcessNo());
        assertNotNull(refs.get(0).getLineId());
        assertEquals(1003L, refs.get(1).getParentProductId());
        assertEquals(ErpExtLifecycleStatusEnum.DRAFT.getStatus(), refs.get(1).getStatus());

        assertTrue(bomService.getWhereUsed(9999L).isEmpty());
        assertServiceException(() -> bomService.getWhereUsed(null), BOM_COMPONENT_REQUIRED);
    }

    // ========== 多级展开 ==========

    @Test
    public void testExpand_multiLevelWithLoss() {
        LocalDate eff = LocalDate.of(2025, 1, 1);
        // 1001 → 2001(自制, 用量2, 损耗10%)、2002(采购, 用量3)
        Long rootBomId = createActiveBom(1001L, "V1", eff,
                line(2001L, "2", "10", 1, 10), line(2002L, "3", null, 2, null));
        // 2001 → 2003(采购, 用量4, 损耗5%)、2004(自制, 无 BOM → 叶子)
        Long childBomId = createActiveBom(2001L, "V1", eff,
                line(2003L, "4", "5", 2, null), line(2004L, "1", null, 1, null));

        ErpExtBomExpandReqVO reqVO = new ErpExtBomExpandReqVO();
        reqVO.setProductId(1001L);
        reqVO.setDate(LocalDate.of(2026, 6, 1));
        reqVO.setQuantity(new BigDecimal("10"));
        ErpExtBomExpandRespVO root = bomExpandService.expand(reqVO);

        assertEquals(1001L, root.getProductId());
        assertEquals(0, root.getLevel());
        assertEquals(rootBomId, root.getBomId());
        assertEquals("V1", root.getBomVersion());
        assertTrue(root.getExpanded());
        assertDecimal("10", root.getQuantity());
        assertDecimal("10", root.getNetCumulativeQty());
        assertDecimal("10", root.getCumulativeQty());
        assertEquals(2, root.getChildren().size());

        ErpExtBomExpandRespVO child1 = root.getChildren().get(0);
        assertEquals(2001L, child1.getProductId());
        assertEquals(1, child1.getLevel());
        assertEquals(1, child1.getLineNo());
        assertDecimal("2", child1.getQuantity());
        assertDecimal("10", child1.getLossRate());
        assertEquals(1, child1.getSupplyType());
        assertEquals(10, child1.getProcessNo());
        assertDecimal("20", child1.getNetCumulativeQty());
        assertDecimal("22", child1.getCumulativeQty()); // 10 × 2 × 1.10
        assertEquals(childBomId, child1.getBomId());
        assertTrue(child1.getExpanded());
        assertEquals(2, child1.getChildren().size());

        ErpExtBomExpandRespVO grand1 = child1.getChildren().get(0);
        assertEquals(2003L, grand1.getProductId());
        assertEquals(2, grand1.getLevel());
        assertEquals(1, grand1.getLineNo());
        assertDecimal("4", grand1.getQuantity());
        assertDecimal("5", grand1.getLossRate());
        assertEquals(2, grand1.getSupplyType());
        assertDecimal("80", grand1.getNetCumulativeQty());     // 20 × 4
        assertDecimal("92.4", grand1.getCumulativeQty());     // 22 × 4 × 1.05
        assertFalse(grand1.getExpanded());
        assertNull(grand1.getBomId());
        assertNull(grand1.getChildren());

        ErpExtBomExpandRespVO grand2 = child1.getChildren().get(1);
        assertEquals(2004L, grand2.getProductId());
        assertEquals(2, grand2.getLevel());
        assertDecimal("20", grand2.getNetCumulativeQty());
        assertDecimal("22", grand2.getCumulativeQty());
        assertFalse(grand2.getExpanded()); // 自制但无有效 BOM → 叶子

        ErpExtBomExpandRespVO child2 = root.getChildren().get(1);
        assertEquals(2002L, child2.getProductId());
        assertEquals(2, child2.getLineNo());
        assertEquals(2, child2.getSupplyType());
        assertDecimal("30", child2.getNetCumulativeQty());
        assertDecimal("30", child2.getCumulativeQty());
        assertFalse(child2.getExpanded());

        // 默认数量 1 + 显式 bomId
        ErpExtBomExpandReqVO defaultReq = new ErpExtBomExpandReqVO();
        defaultReq.setProductId(1001L);
        defaultReq.setBomId(rootBomId);
        defaultReq.setDate(LocalDate.of(2026, 6, 1));
        ErpExtBomExpandRespVO unit = bomExpandService.expand(defaultReq);
        assertDecimal("1", unit.getCumulativeQty());
        assertDecimal("2.2", unit.getChildren().get(0).getCumulativeQty());

        // 无有效 BOM / 日期不在有效期 / bomId 属于其他产品 / 草稿
        ErpExtBomExpandReqVO noActive = new ErpExtBomExpandReqVO();
        noActive.setProductId(2002L);
        assertServiceException(() -> bomExpandService.expand(noActive), BOM_NOT_ACTIVE);
        ErpExtBomExpandReqVO outOfDate = new ErpExtBomExpandReqVO();
        outOfDate.setProductId(1001L);
        outOfDate.setDate(LocalDate.of(2024, 12, 31));
        assertServiceException(() -> bomExpandService.expand(outOfDate), BOM_NOT_ACTIVE);
        ErpExtBomExpandReqVO wrongBom = new ErpExtBomExpandReqVO();
        wrongBom.setProductId(2001L);
        wrongBom.setBomId(rootBomId);
        wrongBom.setDate(LocalDate.of(2026, 6, 1));
        assertServiceException(() -> bomExpandService.expand(wrongBom), BOM_NOT_ACTIVE);
        Long draftId = bomService.saveBom(withLines(buildReq(1002L, "V1", eff, null), line(2002L, "1", null, 2, null)));
        ErpExtBomExpandReqVO draftReq = new ErpExtBomExpandReqVO();
        draftReq.setProductId(1002L);
        draftReq.setBomId(draftId);
        assertServiceException(() -> bomExpandService.expand(draftReq), BOM_NOT_ACTIVE);
        // 参数校验
        assertServiceException(() -> bomExpandService.expand(new ErpExtBomExpandReqVO()), BOM_PRODUCT_REQUIRED);
        ErpExtBomExpandReqVO badQty = new ErpExtBomExpandReqVO();
        badQty.setProductId(1001L);
        badQty.setQuantity(BigDecimal.ZERO);
        assertServiceException(() -> bomExpandService.expand(badQty), BOM_EXPAND_QUANTITY_INVALID);
    }

    @Test
    public void testExpand_defensiveCycle() {
        // 绕过 Service 校验直接构造脏数据：1 → 2、2 → 1 均已生效
        insertRawActiveBom(1L, "V1", 2L);
        insertRawActiveBom(2L, "V1", 1L);

        ErpExtBomExpandReqVO reqVO = new ErpExtBomExpandReqVO();
        reqVO.setProductId(1L);
        reqVO.setDate(LocalDate.of(2026, 1, 1));
        assertServiceException(() -> bomExpandService.expand(reqVO), BOM_CYCLE, "1 → 2 → 1");
    }

    // ========== 辅助方法 ==========

    private Long createActiveBom(Long productId, String version, LocalDate effective, ErpExtBomSaveReqVO.Line... lines) {
        ErpExtBomSaveReqVO reqVO = buildReq(productId, version, effective, null);
        reqVO.setLines(new ArrayList<>(Arrays.asList(lines)));
        Long id = bomService.saveBom(reqVO);
        bomService.activateBom(id);
        return id;
    }

    private void insertRawActiveBom(Long productId, String version, Long componentId) {
        ErpExtBomDO bom = ErpExtBomDO.builder()
                .productId(productId).version(version)
                .status(ErpExtLifecycleStatusEnum.ACTIVE.getStatus()).defaultFlag(false)
                .effectiveDate(LocalDate.of(2024, 1, 1)).build();
        bomMapper.insert(bom);
        bomLineMapper.insert(ErpExtBomLineDO.builder()
                .bomId(bom.getId()).lineNo(1).componentProductId(componentId)
                .quantity(BigDecimal.ONE).lossRate(BigDecimal.ZERO)
                .supplyType(1).build());
    }

    private static ErpExtBomSaveReqVO buildReq(Long productId, String version, LocalDate effective, LocalDate expire) {
        ErpExtBomSaveReqVO reqVO = new ErpExtBomSaveReqVO();
        reqVO.setProductId(productId);
        reqVO.setVersion(version);
        reqVO.setEffectiveDate(effective);
        reqVO.setExpireDate(expire);
        return reqVO;
    }

    private static ErpExtBomSaveReqVO withLines(ErpExtBomSaveReqVO reqVO, ErpExtBomSaveReqVO.Line... lines) {
        reqVO.setLines(new ArrayList<>(Arrays.asList(lines)));
        return reqVO;
    }

    private static ErpExtBomSaveReqVO.Line line(Long componentId, String qty, String lossRate, Integer supplyType, Integer processNo) {
        ErpExtBomSaveReqVO.Line line = new ErpExtBomSaveReqVO.Line();
        line.setComponentProductId(componentId);
        line.setQuantity(qty != null ? new BigDecimal(qty) : null);
        line.setLossRate(lossRate != null ? new BigDecimal(lossRate) : null);
        line.setSupplyType(supplyType);
        line.setProcessNo(processNo);
        return line;
    }

    private static void assertDecimal(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

}
