package cn.iocoder.yudao.module.erpext.service.product;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.product.ErpExtProductMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtBizParamService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_LEAD_TIME_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_MATERIAL_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_NUMBER_OUT_OF_RANGE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_PRODUCT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_PRODUCT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_STOCK_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_STOCK_RANGE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_TAX_RATE_INVALID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * {@link ErpExtProductServiceImpl} 的单元测试类
 */
@Import(ErpExtProductServiceImpl.class)
public class ErpExtProductServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ErpExtProductService productExtService;

    @Resource
    private ErpExtProductMapper productExtMapper;

    /** 物料主档来自上游 erp 模块，用 Mock 代替 */
    @MockitoBean
    private ErpProductService erpProductService;

    /** 默认税率读取业务参数 mdm.default.tax.rate，用 Mock 代替 */
    @MockitoBean
    private ErpExtBizParamService bizParamService;

    @BeforeEach
    public void setUp() {
        // 默认：物料均存在；不存在的场景在具体用例覆盖
        when(erpProductService.getProduct(anyLong())).thenReturn(new ErpProductDO());
        // 默认税率走注册表默认值 13%
        when(bizParamService.getDecimal(ErpExtBizParamEnum.DEFAULT_TAX_RATE.getKey()))
                .thenReturn(new BigDecimal("13.00"));
    }

    @Test
    public void testSaveProductExt_create() {
        ErpExtProductSaveReqVO reqVO = buildReq(1001L);
        reqVO.setMaterialType(1);
        reqVO.setDefaultWarehouseId(2L);
        reqVO.setTaxRate(new BigDecimal("9.00"));
        reqVO.setSafetyStock(new BigDecimal("10"));
        reqVO.setMaxStock(new BigDecimal("1000"));
        reqVO.setMinPurchaseQty(new BigDecimal("5"));
        reqVO.setLeadTimeDays(7);
        reqVO.setBatchFlag(true);
        reqVO.setShelfLifeDays(365);
        reqVO.setInspectionRequired(true);
        reqVO.setRemark("重点物料");

        // 调用
        productExtService.saveProductExt(reqVO);

        // 断言
        ErpExtProductDO ext = productExtMapper.selectByProductId(1001L);
        assertNotNull(ext);
        assertEquals(1, ext.getMaterialType());
        assertEquals(2L, ext.getDefaultWarehouseId());
        assertEquals(0, new BigDecimal("9.00").compareTo(ext.getTaxRate()));
        assertEquals(0, new BigDecimal("10").compareTo(ext.getSafetyStock()));
        assertEquals(0, new BigDecimal("1000").compareTo(ext.getMaxStock()));
        assertEquals(0, new BigDecimal("5").compareTo(ext.getMinPurchaseQty()));
        assertEquals(7, ext.getLeadTimeDays());
        assertTrue(ext.getBatchFlag());
        assertEquals(365, ext.getShelfLifeDays());
        assertTrue(ext.getInspectionRequired());
        assertEquals("重点物料", ext.getRemark());
    }

    @Test
    public void testSaveProductExt_createWithDefaults() {
        // 只传 productId，其余走默认值
        productExtService.saveProductExt(buildReq(1002L));

        ErpExtProductDO ext = productExtMapper.selectByProductId(1002L);
        assertNotNull(ext);
        assertEquals(2, ext.getMaterialType()); // 默认采购
        assertEquals(0, ErpExtProductService.DEFAULT_TAX_RATE.compareTo(ext.getTaxRate()));
        assertEquals(0, BigDecimal.ZERO.compareTo(ext.getSafetyStock()));
        assertFalse(ext.getBatchFlag());
        assertFalse(ext.getInspectionRequired());
    }

    @Test
    public void testSaveProductExt_defaultTaxRateFromBizParam() {
        // 业务参数 mdm.default.tax.rate 被覆盖为 9% 时，未传税率的扩展记录应使用 9%
        when(bizParamService.getDecimal(ErpExtBizParamEnum.DEFAULT_TAX_RATE.getKey()))
                .thenReturn(new BigDecimal("9.00"));

        productExtService.saveProductExt(buildReq(1003L));

        ErpExtProductDO ext = productExtMapper.selectByProductId(1003L);
        assertNotNull(ext);
        assertEquals(0, new BigDecimal("9.00").compareTo(ext.getTaxRate()));
        assertEquals(0, new BigDecimal("9.00").compareTo(productExtService.getProductExtOrDefault(1004L).getTaxRate()));
    }

    @Test
    public void testSaveProductExt_defaultTaxRateOutOfRange() {
        // 业务参数把默认税率配成 150（>100）时，未传税率的保存也应被税率约束拒绝
        when(bizParamService.getDecimal(ErpExtBizParamEnum.DEFAULT_TAX_RATE.getKey()))
                .thenReturn(new BigDecimal("150.00"));

        assertServiceException(() -> productExtService.saveProductExt(buildReq(1005L)), PRODUCT_EXT_TAX_RATE_INVALID);
        assertEquals(0, productExtMapper.selectList().size());
    }

    @Test
    public void testSaveProductExt_update_fullReplace() {
        // 先创建一条带可空字段的记录
        ErpExtProductSaveReqVO createReq = buildReq(1001L);
        createReq.setDefaultWarehouseId(2L);
        createReq.setMaxStock(new BigDecimal("1000"));
        createReq.setLeadTimeDays(7);
        createReq.setRemark("重点物料");
        productExtService.saveProductExt(createReq);

        // 再更新：只传 productId + 税率 + 安全库存；整单覆盖语义下其余字段恢复默认/空值
        ErpExtProductSaveReqVO updateReq = buildReq(1001L);
        updateReq.setTaxRate(new BigDecimal("6.00"));
        updateReq.setSafetyStock(new BigDecimal("20"));
        productExtService.saveProductExt(updateReq);

        // 断言：只有一条记录，字段被覆盖，未传的可空字段被清空
        List<ErpExtProductDO> list = productExtMapper.selectList();
        assertEquals(1, list.size());
        ErpExtProductDO ext = list.get(0);
        assertEquals(0, new BigDecimal("6.00").compareTo(ext.getTaxRate()));
        assertEquals(0, new BigDecimal("20").compareTo(ext.getSafetyStock()));
        assertEquals(2, ext.getMaterialType()); // 未传 → 默认采购
        assertNull(ext.getDefaultWarehouseId());
        assertNull(ext.getMaxStock());
        assertNull(ext.getLeadTimeDays());
        assertNull(ext.getRemark());
        assertFalse(ext.getBatchFlag());
    }

    @Test
    public void testGetProductExtOrDefault_absent() {
        ErpExtProductDO ext = productExtService.getProductExtOrDefault(2000L);
        assertNotNull(ext);
        assertEquals(2000L, ext.getProductId());
        assertEquals(2, ext.getMaterialType());
        assertEquals(0, ErpExtProductService.DEFAULT_TAX_RATE.compareTo(ext.getTaxRate()));
        assertEquals(0, BigDecimal.ZERO.compareTo(ext.getSafetyStock()));
        assertFalse(ext.getBatchFlag());
        assertFalse(ext.getInspectionRequired());
        assertNull(ext.getId());
    }

    @Test
    public void testGetProductExt_nullProductId() {
        assertNull(productExtService.getProductExt(null));
    }

    @Test
    public void testDeleteProductExt() {
        productExtService.saveProductExt(buildReq(1001L));
        assertNotNull(productExtService.getProductExt(1001L));

        productExtService.deleteProductExt(1001L);
        assertNull(productExtService.getProductExt(1001L));

        // 删除不存在的记录：幂等，不抛异常
        productExtService.deleteProductExt(9999L);
        productExtService.deleteProductExt(null);
    }

    @Test
    public void testSaveProductExt_invalid() {
        // 物料编号为空
        assertServiceException(() -> productExtService.saveProductExt(buildReq(null)),
                PRODUCT_EXT_PRODUCT_REQUIRED);
        // 物料属性非法
        ErpExtProductSaveReqVO badType = buildReq(1001L);
        badType.setMaterialType(9);
        assertServiceException(() -> productExtService.saveProductExt(badType),
                PRODUCT_EXT_MATERIAL_TYPE_INVALID);
        // 税率越界
        ErpExtProductSaveReqVO badTax = buildReq(1001L);
        badTax.setTaxRate(new BigDecimal("100.01"));
        assertServiceException(() -> productExtService.saveProductExt(badTax),
                PRODUCT_EXT_TAX_RATE_INVALID);
        // 库存为负
        ErpExtProductSaveReqVO badStock = buildReq(1001L);
        badStock.setSafetyStock(new BigDecimal("-1"));
        assertServiceException(() -> productExtService.saveProductExt(badStock),
                PRODUCT_EXT_STOCK_INVALID);
        // 提前期为负
        ErpExtProductSaveReqVO badLead = buildReq(1001L);
        badLead.setLeadTimeDays(-1);
        assertServiceException(() -> productExtService.saveProductExt(badLead),
                PRODUCT_EXT_LEAD_TIME_INVALID);
        // 效期天数为负（与提前期共用错误码）
        ErpExtProductSaveReqVO badShelfLife = buildReq(1001L);
        badShelfLife.setShelfLifeDays(-1);
        assertServiceException(() -> productExtService.saveProductExt(badShelfLife),
                PRODUCT_EXT_LEAD_TIME_INVALID);
        // 备注超长
        ErpExtProductSaveReqVO badRemark = buildReq(1001L);
        badRemark.setRemark("备".repeat(501));
        assertServiceException(() -> productExtService.saveProductExt(badRemark),
                PRODUCT_EXT_REMARK_TOO_LONG);
        // 数值精度超出 DDL（tax_rate decimal(5,2) / 库存 decimal(24,6)）
        ErpExtProductSaveReqVO badTaxScale = buildReq(1001L);
        badTaxScale.setTaxRate(new BigDecimal("13.123"));
        assertServiceException(() -> productExtService.saveProductExt(badTaxScale),
                PRODUCT_EXT_NUMBER_OUT_OF_RANGE);
        ErpExtProductSaveReqVO badStockScale = buildReq(1001L);
        badStockScale.setSafetyStock(new BigDecimal("1.1234567"));
        assertServiceException(() -> productExtService.saveProductExt(badStockScale),
                PRODUCT_EXT_NUMBER_OUT_OF_RANGE);
        // 非法请求不应落库
        assertEquals(0, productExtMapper.selectList().size());
    }

    @Test
    public void testSaveProductExt_productNotExists() {
        when(erpProductService.getProduct(9999L)).thenReturn(null);

        assertServiceException(() -> productExtService.saveProductExt(buildReq(9999L)),
                PRODUCT_EXT_PRODUCT_NOT_EXISTS);
        assertEquals(0, productExtMapper.selectList().size());
    }

    @Test
    public void testSaveProductExt_stockRangeInvalid() {
        // 安全库存 > 最高库存
        ErpExtProductSaveReqVO reqVO = buildReq(1001L);
        reqVO.setSafetyStock(new BigDecimal("100"));
        reqVO.setMaxStock(new BigDecimal("50"));
        assertServiceException(() -> productExtService.saveProductExt(reqVO),
                PRODUCT_EXT_STOCK_RANGE_INVALID);

        // 边界：安全库存 == 最高库存允许
        reqVO.setMaxStock(new BigDecimal("100"));
        productExtService.saveProductExt(reqVO);
        assertEquals(0, new BigDecimal("100").compareTo(productExtMapper.selectByProductId(1001L).getMaxStock()));
    }

    private static ErpExtProductSaveReqVO buildReq(Long productId) {
        ErpExtProductSaveReqVO reqVO = new ErpExtProductSaveReqVO();
        reqVO.setProductId(productId);
        return reqVO;
    }

}
