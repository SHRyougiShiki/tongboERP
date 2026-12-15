package cn.iocoder.yudao.module.erpext.dal.mysql.bom;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomLineDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * BOM 明细行 Mapper
 */
@Mapper
public interface ErpExtBomLineMapper extends BaseMapperX<ErpExtBomLineDO> {

    default List<ErpExtBomLineDO> selectListByBomId(Long bomId) {
        return selectList(new LambdaQueryWrapperX<ErpExtBomLineDO>()
                .eq(ErpExtBomLineDO::getBomId, bomId)
                .orderByAsc(ErpExtBomLineDO::getLineNo)
                .orderByAsc(ErpExtBomLineDO::getId));
    }

    /** 锁定读某 BOM 的全部明细行（当前读；不加 ORDER BY，避免锁范围随优化器变化） */
    default List<ErpExtBomLineDO> selectListByBomIdForUpdate(Long bomId) {
        return selectListForUpdate(new LambdaQueryWrapperX<ErpExtBomLineDO>()
                .eq(ErpExtBomLineDO::getBomId, bomId));
    }

    /** 按子件反查（用在何处） */
    default List<ErpExtBomLineDO> selectListByComponentProductId(Long componentProductId) {
        return selectList(new LambdaQueryWrapperX<ErpExtBomLineDO>()
                .eq(ErpExtBomLineDO::getComponentProductId, componentProductId)
                .orderByAsc(ErpExtBomLineDO::getBomId)
                .orderByAsc(ErpExtBomLineDO::getLineNo));
    }

    /** 逻辑删除某 BOM 的全部明细行（修改草稿、删除草稿时使用） */
    default void deleteByBomId(Long bomId) {
        delete(new LambdaQueryWrapperX<ErpExtBomLineDO>().eq(ErpExtBomLineDO::getBomId, bomId));
    }

}
