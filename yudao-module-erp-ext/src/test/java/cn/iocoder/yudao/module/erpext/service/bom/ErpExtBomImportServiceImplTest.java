package cn.iocoder.yudao.module.erpext.service.bom;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomImportExcelVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.common.vo.ErpExtImportRespVO;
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
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.IMPORT_DATA_EMPTY;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.IMPORT_ROW_LIMIT_EXCEEDED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtBomImportServiceImpl} 的单元测试类
 */
@Import({ErpExtBomImportServiceImpl.class, ErpExtBomServiceImpl.class, ErpExtBomExpandServiceImpl.class})
public class ErpExtBomImportServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ErpExtBomImportService importService;

    @Resource
    private ErpExtBomService bomService;

    @Resource
    private ErpExtBomMapper bomMapper;

    @Resource
    private ErpExtBomLineMapper bomLineMapper;

    @MockitoBean
    private ErpProductService erpProductService;

    @MockitoBean
    private ErpExtApprovalThresholdService approvalThresholdService;

    private static final Map<String, Long> PRODUCTS = new HashMap<>();

    static {
        PRODUCTS.put("P1", 1001L);
        PRODUCTS.put("P2", 1002L);
        PRODUCTS.put("P3", 1003L);
        PRODUCTS.put("P4", 1004L);
    }

    @BeforeEach
    public void setUp() {
        when(erpProductService.getProduct(anyLong())).thenReturn(new ErpProductDO());
        when(erpProductService.getProductVOListByBarCodes(anyCollection())).thenAnswer(invocation -> {
            Collection<String> codes = invocation.getArgument(0);
            List<ErpProductRespVO> result = new ArrayList<>();
            for (String code : codes) {
                // 模拟 MySQL *_ci 排序规则：查询大小写不敏感，返回主档中的规范条码
                for (Map.Entry<String, Long> entry : PRODUCTS.entrySet()) {
                    if (entry.getKey().equalsIgnoreCase(code)) {
                        // SQL IN 按主档行返回，同一物料即使文件里出现多种大小写也只返回一行
                        if (result.stream().noneMatch(r -> r.getId().equals(entry.getValue()))) {
                            ErpProductRespVO vo = new ErpProductRespVO();
                            vo.setId(entry.getValue());
                            vo.setBarCode(entry.getKey());
                            result.add(vo);
                        }
                        break;
                    }
                }
            }
            return result;
        });
    }

    @Test
    public void testImportBom_createGrouped() {
        List<ErpExtBomImportExcelVO> rows = Arrays.asList(
                // 组 1：P1/V1，首行带表头字段
                ErpExtBomImportExcelVO.builder().barCode("P1").version("V1").effectiveDate("2026-01-01")
                        .bomRemark("备注B").componentBarCode("P2").quantity("2").lossRate("10")
                        .supplyType("自制").processNo("10").build(),
                // 组 1 第二行：表头字段留空继承首行
                ErpExtBomImportExcelVO.builder().barCode("P1").version("V1")
                        .componentBarCode("P3").quantity("3").supplyType("采购").lineRemark("行备注").build(),
                // 组 2：P4/V2，日期带斜杠格式、供应类型用数字编码
                ErpExtBomImportExcelVO.builder().barCode("P4").version("V2").effectiveDate("2026/2/1")
                        .expireDate("2026/12/31").componentBarCode("P3").quantity("1.5").lossRate("0")
                        .supplyType("2").build());

        ErpExtImportRespVO resp = importService.importBom(rows);

        assertTrue(resp.getValid());
        assertEquals(3, resp.getTotalRows());
        assertEquals(2, resp.getCreateCount());
        assertEquals(0, resp.getUpdateCount());
        assertTrue(resp.getErrors().isEmpty());

        List<ErpExtBomDO> boms = bomMapper.selectList();
        assertEquals(2, boms.size());
        ErpExtBomDO bom1 = bomMapper.selectByProductIdAndVersion(1001L, "V1");
        assertEquals(ErpExtLifecycleStatusEnum.DRAFT.getStatus(), bom1.getStatus());
        assertFalse(bom1.getDefaultFlag());
        assertEquals(LocalDate.of(2026, 1, 1), bom1.getEffectiveDate());
        assertNull(bom1.getExpireDate());
        assertEquals("备注B", bom1.getRemark());
        List<ErpExtBomLineDO> lines1 = bomLineMapper.selectListByBomId(bom1.getId());
        assertEquals(2, lines1.size());
        assertEquals(1, lines1.get(0).getLineNo());
        assertEquals(1002L, lines1.get(0).getComponentProductId());
        assertEquals(0, new BigDecimal("2").compareTo(lines1.get(0).getQuantity()));
        assertEquals(0, new BigDecimal("10").compareTo(lines1.get(0).getLossRate()));
        assertEquals(1, lines1.get(0).getSupplyType());
        assertEquals(10, lines1.get(0).getProcessNo());
        assertEquals(2, lines1.get(1).getLineNo());
        assertEquals(1003L, lines1.get(1).getComponentProductId());
        assertEquals(2, lines1.get(1).getSupplyType());
        assertEquals(0, BigDecimal.ZERO.compareTo(lines1.get(1).getLossRate()));
        assertEquals("行备注", lines1.get(1).getRemark());

        ErpExtBomDO bom2 = bomMapper.selectByProductIdAndVersion(1004L, "V2");
        assertEquals(LocalDate.of(2026, 2, 1), bom2.getEffectiveDate());
        assertEquals(LocalDate.of(2026, 12, 31), bom2.getExpireDate());
        assertNull(bom2.getRemark());
        List<ErpExtBomLineDO> lines2 = bomLineMapper.selectListByBomId(bom2.getId());
        assertEquals(1, lines2.size());
        assertEquals(0, new BigDecimal("1.5").compareTo(lines2.get(0).getQuantity()));
        assertEquals(2, lines2.get(0).getSupplyType());
    }

    @Test
    public void testImportBom_rowErrorsAtomic() {
        List<ErpExtBomImportExcelVO> rows = Arrays.asList(
                // 第 2 行：合法行，用于验证整批原子（有错误时不落库）
                ErpExtBomImportExcelVO.builder().barCode("P1").version("V1").effectiveDate("2026-01-01")
                        .componentBarCode("P2").quantity("1").supplyType("采购").build(),
                // 第 3 行：数量/损耗率/供应类型/工序号错误
                ErpExtBomImportExcelVO.builder().barCode("P2").version("V1").effectiveDate("2026-01-01")
                        .componentBarCode("P3").quantity("0").lossRate("150").supplyType("未知")
                        .processNo("0").build(),
                // 第 4 行：同组第二行，生效日期与首行不一致 + 子件重复
                ErpExtBomImportExcelVO.builder().barCode("P2").version("V1").effectiveDate("2026-02-01")
                        .componentBarCode("P3").quantity("1").supplyType("采购").build(),
                // 第 5 行：子件=父件 + 失效日期不晚于生效日期
                ErpExtBomImportExcelVO.builder().barCode("P3").version("V1").effectiveDate("2026-01-01")
                        .expireDate("2026-01-01").componentBarCode("P3").quantity("1").supplyType("采购").build(),
                // 第 6 行：缺生效日期、子件不存在、缺供应类型
                ErpExtBomImportExcelVO.builder().barCode("P4").version("V1")
                        .componentBarCode("P9").quantity("1").build());

        ErpExtImportRespVO resp = importService.importBom(rows);

        assertFalse(resp.getValid());
        assertEquals(5, resp.getTotalRows());
        assertEquals(0, resp.getCreateCount());
        assertEquals(0, resp.getUpdateCount());
        Map<Integer, String> errorByRow = new HashMap<>();
        for (ErpExtImportRespVO.RowError error : resp.getErrors()) {
            errorByRow.put(error.getRowNo(), error.getMessage());
        }
        assertFalse(errorByRow.containsKey(2));
        assertTrue(errorByRow.get(3).contains("单位用量必须大于 0"));
        assertTrue(errorByRow.get(3).contains("损耗率必须在 0-100 之间"));
        assertTrue(errorByRow.get(3).contains("供应类型[未知]不合法"));
        assertTrue(errorByRow.get(3).contains("工序号必须大于 0"));
        assertTrue(errorByRow.get(4).contains("生效日期与同组首行不一致"));
        assertTrue(errorByRow.get(4).contains("子件条码[P3]在 BOM 内重复"));
        assertTrue(errorByRow.get(5).contains("子件条码[P3]不能与产品条码相同"));
        assertTrue(errorByRow.get(5).contains("失效日期必须晚于生效日期"));
        assertTrue(errorByRow.get(6).contains("生效日期不能为空"));
        assertTrue(errorByRow.get(6).contains("子件条码[P9]不存在"));
        assertTrue(errorByRow.get(6).contains("供应类型不能为空"));

        // 整批原子：一行都不落库
        assertTrue(bomMapper.selectList().isEmpty());
        assertTrue(bomLineMapper.selectList().isEmpty());
    }

    @Test
    public void testImportBom_versionDuplicate() {
        saveDraftBom(1001L, "V1", LocalDate.of(2026, 1, 1), 1002L);
        List<ErpExtBomImportExcelVO> rows = Collections.singletonList(
                ErpExtBomImportExcelVO.builder().barCode("P1").version("V1").effectiveDate("2026-01-01")
                        .componentBarCode("P2").quantity("1").supplyType("采购").build());

        ErpExtImportRespVO resp = importService.importBom(rows);

        assertFalse(resp.getValid());
        assertEquals(1, resp.getErrors().size());
        assertEquals(2, resp.getErrors().get(0).getRowNo());
        assertTrue(resp.getErrors().get(0).getMessage().contains("同一产品已存在相同版本号的 BOM"));
        assertEquals(1, bomMapper.selectList().size());
    }

    @Test
    public void testImportBom_cycleInFile() {
        List<ErpExtBomImportExcelVO> rows = Arrays.asList(
                ErpExtBomImportExcelVO.builder().barCode("P1").version("V1").effectiveDate("2026-01-01")
                        .componentBarCode("P2").quantity("1").supplyType("自制").build(),
                ErpExtBomImportExcelVO.builder().barCode("P2").version("V1").effectiveDate("2026-01-01")
                        .componentBarCode("P1").quantity("1").supplyType("自制").build());

        ErpExtImportRespVO resp = importService.importBom(rows);

        assertFalse(resp.getValid());
        assertEquals(2, resp.getErrors().size());
        assertEquals(2, resp.getErrors().get(0).getRowNo());
        assertEquals("BOM 存在循环引用：1001 → 1002 → 1001", resp.getErrors().get(0).getMessage());
        assertEquals(3, resp.getErrors().get(1).getRowNo());
        assertEquals("BOM 存在循环引用：1002 → 1001 → 1002", resp.getErrors().get(1).getMessage());
        assertTrue(bomMapper.selectList().isEmpty());
    }

    @Test
    public void testImportBom_cycleAgainstExistingActive() {
        // 库中已生效：P2(1002) V1 → 组件 P1(1001)
        Long bomId = saveDraftBom(1002L, "V1", LocalDate.of(2025, 1, 1), 1001L);
        bomService.activateBom(bomId);

        List<ErpExtBomImportExcelVO> rows = Collections.singletonList(
                ErpExtBomImportExcelVO.builder().barCode("P1").version("V1").effectiveDate("2026-01-01")
                        .componentBarCode("P2").quantity("1").supplyType("自制").build());

        ErpExtImportRespVO resp = importService.importBom(rows);

        assertFalse(resp.getValid());
        assertEquals(1, resp.getErrors().size());
        assertTrue(resp.getErrors().get(0).getMessage().contains("BOM 存在循环引用：1001 → 1002 → 1001"));
        assertEquals(1, bomMapper.selectList().size());
    }

    @Test
    public void testImportBom_boundsDateAndVersionLength() {
        String longVersion = "V" + "1".repeat(32);
        List<ErpExtBomImportExcelVO> rows = Arrays.asList(
                // 第 2 行：非法日期（2026-02-30 不得被静默纠正为 2 月末）+ 数值超出 DDL 精度
                ErpExtBomImportExcelVO.builder().barCode("P1").version("V1").effectiveDate("2026-02-30")
                        .componentBarCode("P2").quantity("1.1234567").lossRate("5.12345")
                        .supplyType("采购").build(),
                // 第 3 行：版本号超过 32 字符
                ErpExtBomImportExcelVO.builder().barCode("P2").version(longVersion).effectiveDate("2026-01-01")
                        .componentBarCode("P1").quantity("1").supplyType("采购").build());

        ErpExtImportRespVO resp = importService.importBom(rows);

        assertFalse(resp.getValid());
        Map<Integer, String> errorByRow = new HashMap<>();
        for (ErpExtImportRespVO.RowError error : resp.getErrors()) {
            errorByRow.put(error.getRowNo(), error.getMessage());
        }
        assertTrue(errorByRow.get(2).contains("生效日期[2026-02-30]日期格式不正确"));
        assertTrue(errorByRow.get(2).contains("单位用量超出范围（最多 18 位整数、6 位小数）"));
        assertTrue(errorByRow.get(2).contains("损耗率超出范围（最多 5 位整数、4 位小数）"));
        assertTrue(errorByRow.get(3).contains("版本号长度不能超过 32 个字符"));
        assertTrue(bomMapper.selectList().isEmpty());
    }

    @Test
    public void testImportBom_duplicateVersionInFileCaseInsensitive() {
        List<ErpExtBomImportExcelVO> rows = Arrays.asList(
                ErpExtBomImportExcelVO.builder().barCode("P1").version("V1").effectiveDate("2026-01-01")
                        .componentBarCode("P2").quantity("1").supplyType("采购").build(),
                // 与第 2 行仅大小写不同：MySQL 唯一索引大小写不敏感，必须在预校验阶段报错
                ErpExtBomImportExcelVO.builder().barCode("p1").version("v1").effectiveDate("2026-01-01")
                        .componentBarCode("P3").quantity("1").supplyType("采购").build());

        ErpExtImportRespVO resp = importService.importBom(rows);

        assertFalse(resp.getValid());
        assertEquals(1, resp.getErrors().size(), () -> resp.getErrors().toString());
        assertEquals(3, resp.getErrors().get(0).getRowNo());
        assertTrue(resp.getErrors().get(0).getMessage().contains("同一导入文件中产品条码[p1]版本号[v1]重复"));
        assertTrue(bomMapper.selectList().isEmpty());
    }

    @Test
    public void testImportBom_emptyAndLimit() {
        assertServiceException(() -> importService.importBom(Collections.emptyList()), IMPORT_DATA_EMPTY);
        assertServiceException(() -> importService.importBom(
                Collections.singletonList(new ErpExtBomImportExcelVO())), IMPORT_DATA_EMPTY);

        List<ErpExtBomImportExcelVO> tooMany = new ArrayList<>();
        for (int i = 0; i < 2001; i++) {
            tooMany.add(new ErpExtBomImportExcelVO());
        }
        assertServiceException(() -> importService.importBom(tooMany), IMPORT_ROW_LIMIT_EXCEEDED, 2000);
    }

    private Long saveDraftBom(Long productId, String version, LocalDate effective, Long componentId) {
        ErpExtBomSaveReqVO reqVO = new ErpExtBomSaveReqVO();
        reqVO.setProductId(productId);
        reqVO.setVersion(version);
        reqVO.setEffectiveDate(effective);
        ErpExtBomSaveReqVO.Line line = new ErpExtBomSaveReqVO.Line();
        line.setComponentProductId(componentId);
        line.setQuantity(BigDecimal.ONE);
        line.setSupplyType(1);
        reqVO.setLines(Collections.singletonList(line));
        return bomService.saveBom(reqVO);
    }

}
