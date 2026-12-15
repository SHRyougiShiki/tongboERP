package cn.iocoder.yudao.module.erpext.service.product;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.product.ErpExtProductMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtMaterialTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_LEAD_TIME_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_MATERIAL_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_PRODUCT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_STOCK_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_TAX_RATE_INVALID;

/**
 * 物料扩展 Service 实现类
 */
@Service
@Validated
public class ErpExtProductServiceImpl implements ErpExtProductService {

    private static final BigDecimal TAX_RATE_MAX = new BigDecimal("100");

    @Resource
    private ErpExtProductMapper productExtMapper;

    @Override
    public ErpExtProductDO getProductExt(Long productId) {
        if (productId == null) {
            return null;
        }
        return productExtMapper.selectByProductId(productId);
    }

    @Override
    public ErpExtProductDO getProductExtOrDefault(Long productId) {
        ErpExtProductDO ext = getProductExt(productId);
        if (ext != null) {
            return ext;
        }
        return ErpExtProductDO.builder()
                .productId(productId)
                .materialType(ErpExtMaterialTypeEnum.PURCHASE.getType())
                .taxRate(DEFAULT_TAX_RATE)
                .safetyStock(BigDecimal.ZERO)
                .batchFlag(false)
                .inspectionRequired(false)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProductExt(ErpExtProductSaveReqVO reqVO) {
        validateSaveReq(reqVO);
        ErpExtProductDO existing = productExtMapper.selectByProductId(reqVO.getProductId());
        ErpExtProductDO entity = BeanUtils.toBean(reqVO, ErpExtProductDO.class);
        if (existing == null) {
            // 新增：空字段按默认值落库，避免后续查询再判空
            if (entity.getMaterialType() == null) {
                entity.setMaterialType(ErpExtMaterialTypeEnum.PURCHASE.getType());
            }
            if (entity.getTaxRate() == null) {
                entity.setTaxRate(DEFAULT_TAX_RATE);
            }
            if (entity.getSafetyStock() == null) {
                entity.setSafetyStock(BigDecimal.ZERO);
            }
            if (entity.getBatchFlag() == null) {
                entity.setBatchFlag(false);
            }
            if (entity.getInspectionRequired() == null) {
                entity.setInspectionRequired(false);
            }
            entity.setId(null);
            productExtMapper.insert(entity);
            return;
        }
        // 更新：MyBatis-Plus 默认忽略 null 字段，未传的字段保持原值
        entity.setId(existing.getId());
        productExtMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProductExt(Long productId) {
        ErpExtProductDO existing = productExtMapper.selectByProductId(productId);
        if (existing != null) {
            productExtMapper.deleteById(existing.getId());
        }
    }

    private void validateSaveReq(ErpExtProductSaveReqVO reqVO) {
        if (reqVO.getProductId() == null) {
            throw exception(PRODUCT_EXT_PRODUCT_REQUIRED);
        }
        if (reqVO.getMaterialType() != null && ErpExtMaterialTypeEnum.valueOf(reqVO.getMaterialType()) == null) {
            throw exception(PRODUCT_EXT_MATERIAL_TYPE_INVALID);
        }
        if (reqVO.getTaxRate() != null
                && (reqVO.getTaxRate().compareTo(BigDecimal.ZERO) < 0 || reqVO.getTaxRate().compareTo(TAX_RATE_MAX) > 0)) {
            throw exception(PRODUCT_EXT_TAX_RATE_INVALID);
        }
        if (isNegative(reqVO.getSafetyStock()) || isNegative(reqVO.getMaxStock()) || isNegative(reqVO.getMinPurchaseQty())) {
            throw exception(PRODUCT_EXT_STOCK_INVALID);
        }
        if ((reqVO.getLeadTimeDays() != null && reqVO.getLeadTimeDays() < 0)
                || (reqVO.getShelfLifeDays() != null && reqVO.getShelfLifeDays() < 0)) {
            throw exception(PRODUCT_EXT_LEAD_TIME_INVALID);
        }
    }

    private static boolean isNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) < 0;
    }

}
