package cn.iocoder.yudao.module.erpext.dal.mysql.product;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.product.ErpExtProductDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物料扩展 Mapper
 */
@Mapper
public interface ErpExtProductMapper extends BaseMapperX<ErpExtProductDO> {

    default ErpExtProductDO selectByProductId(Long productId) {
        return selectOne(ErpExtProductDO::getProductId, productId);
    }

}
