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

    /** 锁定读（当前读）：用于并发首次插入冲突后的兜底重查，RR 下普通快照读看不到其他事务刚提交的行 */
    default ErpExtProductDO selectByProductIdForUpdate(Long productId) {
        return selectOneForUpdate(ErpExtProductDO::getProductId, productId);
    }

}
