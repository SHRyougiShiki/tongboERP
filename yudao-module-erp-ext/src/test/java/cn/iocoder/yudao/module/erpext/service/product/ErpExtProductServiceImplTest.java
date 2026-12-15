package cn.iocoder.yudao.module.erpext.service.product;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.product.ErpExtProductMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_LEAD_TIME_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_MATERIAL_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_PRODUCT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_STOCK_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_TAX_RATE_INVALID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ErpExtProductServiceImpl} 的单元测试类
 */
@Import(ErpExtProductServiceImpl.class)
public class ErpExtProductServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ErpExtProductService productExtService;

    @Resource
    private ErpExtProductMapper productExtMapper;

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
    public void testSaveProductExt_update() {
        // 先创建
        productExtService.saveProductExt(buildReq(1001L));
        // 再更新：只改税率与安全库存
        ErpExtProductSaveReqVO updateReq = buildReq(1001L);
        updateReq.setTaxRate(new BigDecimal("6.00"));
        updateReq.setSafetyStock(new BigDecimal("20"));
        productExtService.saveProductExt(updateReq);

        // 断言：只有一条记录，且字段已更新、未传字段保留原值
        List<ErpExtProductDO> list = productExtMapper.selectList();
        assertEquals(1, list.size());
        ErpExtProductDO ext = list.get(0);
        assertEquals(0, new BigDecimal("6.00").compareTo(ext.getTaxRate()));
        assertEquals(0, new BigDecimal("20").compareTo(ext.getSafetyStock()));
        assertEquals(2, ext.getMaterialType()); // 原默认值保留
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
        // 非法请求不应落库
        assertEquals(0, productExtMapper.selectList().size());
    }

    private static ErpExtProductSaveReqVO buildReq(Long productId) {
        ErpExtProductSaveReqVO reqVO = new ErpExtProductSaveReqVO();
        reqVO.setProductId(productId);
        return reqVO;
    }

}
