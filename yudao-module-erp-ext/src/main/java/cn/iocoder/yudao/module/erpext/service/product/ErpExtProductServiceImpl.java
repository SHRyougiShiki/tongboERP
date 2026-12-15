package cn.iocoder.yudao.module.erpext.service.product;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.product.ErpExtProductMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtMaterialTypeEnum;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtBizParamService;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_LEAD_TIME_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_MATERIAL_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_NUMBER_OUT_OF_RANGE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_PRODUCT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_PRODUCT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_STOCK_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.PRODUCT_EXT_STOCK_RANGE_INVALID;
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

    @Resource
    private ErpProductService erpProductService;

    @Resource
    private ErpExtBizParamService bizParamService;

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
                .taxRate(getDefaultTaxRate())
                .safetyStock(BigDecimal.ZERO)
                .batchFlag(false)
                .inspectionRequired(false)
                .build();
    }

    /**
     * 新增或更新物料扩展（整单覆盖语义）
     *
     * <p>更新时未传（null）的字段恢复为默认值或空值，与前端表单整体提交一致；
     * 可空字段依赖 DO 上的 {@code updateStrategy = ALWAYS} 才能真正写回 NULL。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProductExt(ErpExtProductSaveReqVO reqVO) {
        ErpExtProductDO entity = buildValidatedEntity(reqVO);

        // 按 productId upsert（并发首次写入由唯一索引兜底，后提交方转为更新）
        ErpExtProductDO existing = productExtMapper.selectByProductId(reqVO.getProductId());
        if (existing == null) {
            entity.setId(null);
            try {
                productExtMapper.insert(entity);
                return;
            } catch (DuplicateKeyException e) {
                // RR 隔离级别下普通快照读看不到并发事务刚提交的行，必须用锁定当前读重查
                existing = productExtMapper.selectByProductIdForUpdate(reqVO.getProductId());
                if (existing == null) {
                    throw e;
                }
            }
        }
        entity.setId(existing.getId());
        productExtMapper.updateById(entity);
    }

    @Override
    public void validateProductExt(ErpExtProductSaveReqVO reqVO) {
        buildValidatedEntity(reqVO);
    }

    /** 构造最终落库值并完成全部业务校验（保存与导入预校验共用同一套规则） */
    private ErpExtProductDO buildValidatedEntity(ErpExtProductSaveReqVO reqVO) {
        validateSaveReq(reqVO);
        // 1. 物料必须存在于主档，避免出现孤儿扩展记录
        if (erpProductService.getProduct(reqVO.getProductId()) == null) {
            throw exception(PRODUCT_EXT_PRODUCT_NOT_EXISTS);
        }
        // 2. 构造最终落库值：未传字段按默认值处理（新增/更新同一套规则），并对最终值统一校验
        ErpExtProductDO entity = buildEntity(reqVO);
        validateTaxRate(entity.getTaxRate());
        validateStockRange(entity);
        validateDecimalBounds(entity);
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProductExt(Long productId) {
        if (productId == null) {
            return;
        }
        ErpExtProductDO existing = productExtMapper.selectByProductId(productId);
        if (existing != null) {
            productExtMapper.deleteById(existing.getId());
        }
    }

    private ErpExtProductDO buildEntity(ErpExtProductSaveReqVO reqVO) {
        ErpExtProductDO entity = BeanUtils.toBean(reqVO, ErpExtProductDO.class);
        if (entity.getMaterialType() == null) {
            entity.setMaterialType(ErpExtMaterialTypeEnum.PURCHASE.getType());
        }
        if (entity.getTaxRate() == null) {
            entity.setTaxRate(getDefaultTaxRate());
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
        return entity;
    }

    /**
     * 默认税率读取业务参数 mdm.default.tax.rate（配置化）；
     * 参数服务对非法配置会直接抛业务异常，这里仅对 mock/异常空值做 13% 防御性兜底
     */
    private BigDecimal getDefaultTaxRate() {
        BigDecimal rate = bizParamService.getDecimal(ErpExtBizParamEnum.DEFAULT_TAX_RATE.getKey());
        return rate != null ? rate : DEFAULT_TAX_RATE;
    }

    private void validateSaveReq(ErpExtProductSaveReqVO reqVO) {
        if (reqVO.getProductId() == null) {
            throw exception(PRODUCT_EXT_PRODUCT_REQUIRED);
        }
        if (reqVO.getMaterialType() != null && ErpExtMaterialTypeEnum.valueOf(reqVO.getMaterialType()) == null) {
            throw exception(PRODUCT_EXT_MATERIAL_TYPE_INVALID);
        }
        if (reqVO.getTaxRate() != null) {
            validateTaxRate(reqVO.getTaxRate());
        }
        if (isNegative(reqVO.getSafetyStock()) || isNegative(reqVO.getMaxStock()) || isNegative(reqVO.getMinPurchaseQty())) {
            throw exception(PRODUCT_EXT_STOCK_INVALID);
        }
        if ((reqVO.getLeadTimeDays() != null && reqVO.getLeadTimeDays() < 0)
                || (reqVO.getShelfLifeDays() != null && reqVO.getShelfLifeDays() < 0)) {
            throw exception(PRODUCT_EXT_LEAD_TIME_INVALID);
        }
        if (reqVO.getRemark() != null && reqVO.getRemark().length() > 500) {
            throw exception(PRODUCT_EXT_REMARK_TOO_LONG);
        }
    }

    /** 对最终落库税率统一校验（含业务参数默认值），保证 0–100 约束不被默认值绕过 */
    private static void validateTaxRate(BigDecimal taxRate) {
        if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) < 0 || taxRate.compareTo(TAX_RATE_MAX) > 0) {
            throw exception(PRODUCT_EXT_TAX_RATE_INVALID);
        }
    }

    private void validateStockRange(ErpExtProductDO entity) {
        if (entity.getMaxStock() != null && entity.getSafetyStock().compareTo(entity.getMaxStock()) > 0) {
            throw exception(PRODUCT_EXT_STOCK_RANGE_INVALID);
        }
    }

    /** 与 DDL 精度对齐：tax_rate decimal(5,2)，库存/采购数量 decimal(24,6) */
    private static void validateDecimalBounds(ErpExtProductDO entity) {
        if (isOutOfBounds(entity.getTaxRate(), 3, 2)
                || isOutOfBounds(entity.getSafetyStock(), 18, 6)
                || isOutOfBounds(entity.getMaxStock(), 18, 6)
                || isOutOfBounds(entity.getMinPurchaseQty(), 18, 6)) {
            throw exception(PRODUCT_EXT_NUMBER_OUT_OF_RANGE);
        }
    }

    private static boolean isOutOfBounds(BigDecimal value, int maxIntegerDigits, int maxScale) {
        if (value == null) {
            return false;
        }
        BigDecimal normalized = value.stripTrailingZeros();
        return Math.max(normalized.scale(), 0) > maxScale
                || normalized.precision() - normalized.scale() > maxIntegerDigits;
    }

    private static boolean isNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) < 0;
    }

}
