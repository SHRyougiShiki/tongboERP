package cn.iocoder.yudao.module.erpext.service.product;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpWarehouseDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erp.service.stock.ErpWarehouseService;
import cn.iocoder.yudao.module.erpext.controller.admin.common.vo.ErpExtImportRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductImportExcelVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.product.ErpExtProductMapper;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtBizParamService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtProductImportServiceImpl} 的单元测试类
 */
@Import({ErpExtProductImportServiceImpl.class, ErpExtProductServiceImpl.class})
public class ErpExtProductImportServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ErpExtProductImportService importService;

    @Resource
    private ErpExtProductMapper productExtMapper;

    @MockitoBean
    private ErpProductService erpProductService;

    @MockitoBean
    private ErpWarehouseService erpWarehouseService;

    @MockitoBean
    private ErpExtBizParamService bizParamService;

    private static final Map<String, Long> PRODUCTS = new HashMap<>();
    private static final Map<String, Long> WAREHOUSES = new HashMap<>();

    static {
        PRODUCTS.put("SP001", 1001L);
        PRODUCTS.put("SP002", 1002L);
        PRODUCTS.put("SP003", 1003L);
        WAREHOUSES.put("原材料仓", 11L);
    }

    @BeforeEach
    public void setUp() {
        when(bizParamService.getDecimal(anyString())).thenReturn(new BigDecimal("13"));
        when(erpProductService.getProduct(anyLong())).thenReturn(new ErpProductDO());
        when(erpProductService.getProductVOListByBarCodes(anyCollection())).thenAnswer(invocation -> {
            Collection<String> codes = invocation.getArgument(0);
            List<ErpProductRespVO> result = new ArrayList<>();
            for (String code : codes) {
                // 模拟 MySQL *_ci 排序规则：查询大小写不敏感，返回主档中的规范条码
                for (Map.Entry<String, Long> entry : PRODUCTS.entrySet()) {
                    if (entry.getKey().equalsIgnoreCase(code)) {
                        ErpProductRespVO vo = new ErpProductRespVO();
                        vo.setId(entry.getValue());
                        vo.setBarCode(entry.getKey());
                        result.add(vo);
                        break;
                    }
                }
            }
            return result;
        });
        when(erpWarehouseService.getWarehouseListByNames(anyCollection())).thenAnswer(invocation -> {
            Collection<String> names = invocation.getArgument(0);
            List<ErpWarehouseDO> result = new ArrayList<>();
            for (String name : names) {
                Long id = WAREHOUSES.get(name);
                if (id != null) {
                    result.add(ErpWarehouseDO.builder().id(id).name(name).build());
                }
            }
            return result;
        });
    }

    @Test
    public void testImport_createAndUpdate() {
        // 预置 SP003 已有扩展记录
        productExtMapper.insert(ErpExtProductDO.builder().productId(1003L)
                .materialType(2).taxRate(new BigDecimal("13")).safetyStock(BigDecimal.ZERO)
                .batchFlag(false).inspectionRequired(false).build());

        List<ErpExtProductImportExcelVO> rows = Arrays.asList(
                // 完整字段的新增行
                ErpExtProductImportExcelVO.builder().barCode("SP001").materialType("自制")
                        .defaultWarehouseName("原材料仓").taxRate("9").safetyStock("10").maxStock("100")
                        .minPurchaseQty("2").leadTimeDays("7").batchFlag("是").shelfLifeDays("365")
                        .inspectionRequired("1").remark("备注A").build(),
                // 仅必填项，其余取默认（属性默认采购、税率取业务参数 13、安全库存 0、布尔 false）
                // 条码故意用小写：模拟 MySQL 大小写不敏感匹配主档条码 SP002
                ErpExtProductImportExcelVO.builder().barCode("sp002").materialType("采购").batchFlag("否").build(),
                // 更新已有扩展（整单覆盖）
                ErpExtProductImportExcelVO.builder().barCode("SP003").materialType("3").taxRate("6")
                        .inspectionRequired("true").build());

        ErpExtImportRespVO resp = importService.importProductExt(rows, true);

        assertTrue(resp.getValid());
        assertEquals(3, resp.getTotalRows());
        assertEquals(2, resp.getCreateCount());
        assertEquals(1, resp.getUpdateCount());
        assertTrue(resp.getErrors().isEmpty());

        ErpExtProductDO ext1 = productExtMapper.selectByProductId(1001L);
        assertEquals(1, ext1.getMaterialType());
        assertEquals(11L, ext1.getDefaultWarehouseId());
        assertEquals(0, new BigDecimal("9").compareTo(ext1.getTaxRate()));
        assertEquals(0, new BigDecimal("10").compareTo(ext1.getSafetyStock()));
        assertEquals(0, new BigDecimal("100").compareTo(ext1.getMaxStock()));
        assertEquals(0, new BigDecimal("2").compareTo(ext1.getMinPurchaseQty()));
        assertEquals(7, ext1.getLeadTimeDays());
        assertEquals(365, ext1.getShelfLifeDays());
        assertTrue(ext1.getBatchFlag());
        assertTrue(ext1.getInspectionRequired());
        assertEquals("备注A", ext1.getRemark());

        ErpExtProductDO ext2 = productExtMapper.selectByProductId(1002L);
        assertEquals(2, ext2.getMaterialType());
        assertEquals(0, new BigDecimal("13").compareTo(ext2.getTaxRate()));
        assertEquals(0, BigDecimal.ZERO.compareTo(ext2.getSafetyStock()));
        assertFalse(ext2.getBatchFlag());
        assertFalse(ext2.getInspectionRequired());
        assertNull(ext2.getDefaultWarehouseId());
        assertNull(ext2.getRemark());

        ErpExtProductDO ext3 = productExtMapper.selectByProductId(1003L);
        assertEquals(3, ext3.getMaterialType());
        assertEquals(0, new BigDecimal("6").compareTo(ext3.getTaxRate()));
        assertTrue(ext3.getInspectionRequired());
        assertFalse(ext3.getBatchFlag());
    }

    @Test
    public void testImport_validationErrorsAtomic() {
        // 预置 SP003 已有扩展记录
        productExtMapper.insert(ErpExtProductDO.builder().productId(1003L)
                .materialType(2).taxRate(new BigDecimal("13")).safetyStock(BigDecimal.ZERO)
                .batchFlag(false).inspectionRequired(false).build());

        List<ErpExtProductImportExcelVO> rows = Arrays.asList(
                ErpExtProductImportExcelVO.builder().barCode("SP001").materialType("采购").build(),
                // 第 3 行：产品不存在
                ErpExtProductImportExcelVO.builder().barCode("SPX").build(),
                // 第 4 行：多个字段错误
                ErpExtProductImportExcelVO.builder().barCode("SP002").materialType("未知").taxRate("abc")
                        .batchFlag("maybe").build(),
                // 第 5 行：文件内条码重复 + 仓库不存在 + 安全库存大于最高库存 + 税率为负
                ErpExtProductImportExcelVO.builder().barCode("SP002").defaultWarehouseName("不存在仓")
                        .safetyStock("100").maxStock("10").taxRate("-1").build(),
                // 第 6 行：已存在扩展信息且未开启更新
                ErpExtProductImportExcelVO.builder().barCode("SP003").materialType("采购").build(),
                // 第 7 行：产品条码为空
                ErpExtProductImportExcelVO.builder().barCode(" ").materialType("采购").build());

        ErpExtImportRespVO resp = importService.importProductExt(rows, false);

        assertFalse(resp.getValid());
        assertEquals(6, resp.getTotalRows());
        assertEquals(0, resp.getCreateCount());
        assertEquals(0, resp.getUpdateCount());
        assertEquals(5, resp.getErrors().size());
        Map<Integer, String> errorByRow = new HashMap<>();
        for (ErpExtImportRespVO.RowError error : resp.getErrors()) {
            errorByRow.put(error.getRowNo(), error.getMessage());
        }
        assertEquals(Collections.emptySet(), errorByRow.keySet().stream().filter(no -> no == 2).collect(java.util.stream.Collectors.toSet()));
        assertTrue(errorByRow.get(3).contains("产品条码[SPX]不存在"));
        assertTrue(errorByRow.get(4).contains("物料属性[未知]不合法"));
        assertTrue(errorByRow.get(4).contains("默认税率[abc]不是有效数字"));
        assertTrue(errorByRow.get(4).contains("批次管理[maybe]不合法"));
        assertTrue(errorByRow.get(5).contains("产品条码[SP002]与第 4 行重复"));
        assertTrue(errorByRow.get(5).contains("默认仓库名称[不存在仓]不存在"));
        assertTrue(errorByRow.get(5).contains("安全库存不能大于最高库存"));
        assertTrue(errorByRow.get(5).contains("默认税率必须在 0-100 之间"));
        assertTrue(errorByRow.get(6).contains("已存在扩展信息"));
        assertTrue(errorByRow.get(7).contains("产品条码不能为空"));

        // 整批原子：合法行（SP001）也不得落库；已有扩展记录保持不变
        assertNull(productExtMapper.selectByProductId(1001L));
        assertNull(productExtMapper.selectByProductId(1002L));
        assertEquals(2, productExtMapper.selectByProductId(1003L).getMaterialType());
        assertEquals(1, productExtMapper.selectList().size());
    }

    @Test
    public void testImport_decimalBounds() {
        List<ErpExtProductImportExcelVO> rows = Arrays.asList(
                ErpExtProductImportExcelVO.builder().barCode("SP001").materialType("采购")
                        .taxRate("13.123").safetyStock("12345678901234567890").build(),
                ErpExtProductImportExcelVO.builder().barCode("SP002").materialType("采购")
                        .maxStock("1.1234567").build());

        ErpExtImportRespVO resp = importService.importProductExt(rows, false);

        assertFalse(resp.getValid());
        Map<Integer, String> errorByRow = new HashMap<>();
        for (ErpExtImportRespVO.RowError error : resp.getErrors()) {
            errorByRow.put(error.getRowNo(), error.getMessage());
        }
        assertTrue(errorByRow.get(2).contains("默认税率超出范围（最多 3 位整数、2 位小数）"));
        assertTrue(errorByRow.get(2).contains("安全库存下限超出范围（最多 18 位整数、6 位小数）"));
        assertTrue(errorByRow.get(3).contains("库存上限超出范围（最多 18 位整数、6 位小数）"));
        assertTrue(productExtMapper.selectList().isEmpty());
    }

    @Test
    public void testImport_emptyAndLimit() {
        assertServiceException(() -> importService.importProductExt(Collections.emptyList(), false), IMPORT_DATA_EMPTY);
        assertServiceException(() -> importService.importProductExt(
                Collections.singletonList(new ErpExtProductImportExcelVO()), false), IMPORT_DATA_EMPTY);

        List<ErpExtProductImportExcelVO> tooMany = new ArrayList<>();
        for (int i = 0; i < 2001; i++) {
            tooMany.add(new ErpExtProductImportExcelVO());
        }
        assertServiceException(() -> importService.importProductExt(tooMany, false),
                IMPORT_ROW_LIMIT_EXCEEDED, 2000);
    }

}
