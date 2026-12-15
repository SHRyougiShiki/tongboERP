package cn.iocoder.yudao.module.erpext.service.product;

import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;

/**
 * 物料扩展 Service（PRD FR-MDM-01）
 */
public interface ErpExtProductService {

    /** 默认税率：13% */
    java.math.BigDecimal DEFAULT_TAX_RATE = new java.math.BigDecimal("13.00");

    /**
     * 获得物料扩展；不存在返回 null
     */
    ErpExtProductDO getProductExt(Long productId);

    /**
     * 获得物料扩展；不存在时返回按默认值构造的对象（不落库）
     * 默认：物料属性=采购(2)、税率 13%、安全库存 0、批次=false、来料必检=false
     */
    ErpExtProductDO getProductExtOrDefault(Long productId);

    /**
     * 新增或更新物料扩展（按 productId upsert）
     */
    void saveProductExt(ErpExtProductSaveReqVO reqVO);

    /**
     * 删除物料扩展（逻辑删除）；不存在时直接返回
     */
    void deleteProductExt(Long productId);

}
