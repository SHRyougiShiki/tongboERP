package cn.iocoder.yudao.module.erpext.dal.mysql.bom;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomDO;
import cn.iocoder.yudao.module.erpext.enums.ErpExtLifecycleStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * BOM 头 Mapper
 */
@Mapper
public interface ErpExtBomMapper extends BaseMapperX<ErpExtBomDO> {

    default ErpExtBomDO selectByProductIdAndVersion(Long productId, String version) {
        return selectOne(new LambdaQueryWrapperX<ErpExtBomDO>()
                .eq(ErpExtBomDO::getProductId, productId)
                .eq(ErpExtBomDO::getVersion, version));
    }

    /** 某产品全部已生效版本（日期有效性在业务层判断） */
    default List<ErpExtBomDO> selectActiveListByProductId(Long productId) {
        return selectList(new LambdaQueryWrapperX<ErpExtBomDO>()
                .eq(ErpExtBomDO::getProductId, productId)
                .eq(ErpExtBomDO::getStatus, ErpExtLifecycleStatusEnum.ACTIVE.getStatus())
                .orderByAsc(ErpExtBomDO::getId));
    }

    /** 某产品全部已生效版本（锁定当前读；不加 ORDER BY，避免锁范围变化） */
    default List<ErpExtBomDO> selectActiveListByProductIdForUpdate(Long productId) {
        return selectListForUpdate(new LambdaQueryWrapperX<ErpExtBomDO>()
                .eq(ErpExtBomDO::getProductId, productId)
                .eq(ErpExtBomDO::getStatus, ErpExtLifecycleStatusEnum.ACTIVE.getStatus()));
    }

    /** 某产品全部未删除版本（用于清理默认标记等） */
    default List<ErpExtBomDO> selectListByProductId(Long productId) {
        return selectList(new LambdaQueryWrapperX<ErpExtBomDO>()
                .eq(ErpExtBomDO::getProductId, productId));
    }

    default PageResult<ErpExtBomDO> selectPage(ErpExtBomPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpExtBomDO>()
                .eqIfPresent(ErpExtBomDO::getProductId, reqVO.getProductId())
                .likeIfPresent(ErpExtBomDO::getVersion, reqVO.getVersion())
                .eqIfPresent(ErpExtBomDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ErpExtBomDO::getDefaultFlag, reqVO.getDefaultFlag())
                .orderByDesc(ErpExtBomDO::getId));
    }

}
