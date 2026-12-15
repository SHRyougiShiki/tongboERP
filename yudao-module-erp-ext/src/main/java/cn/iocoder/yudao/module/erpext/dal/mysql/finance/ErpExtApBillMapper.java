package cn.iocoder.yudao.module.erpext.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 应付单 Mapper
 */
@Mapper
public interface ErpExtApBillMapper extends BaseMapperX<ErpExtApBillDO> {

    /** 查询来源单据对应的有效应付单（已作废 VOID 不算） */
    default ErpExtApBillDO selectBySource(Integer sourceType, Long sourceId) {
        return selectOne(new LambdaQueryWrapperX<ErpExtApBillDO>()
                .eq(ErpExtApBillDO::getSourceType, sourceType)
                .eq(ErpExtApBillDO::getSourceId, sourceId)
                .ne(ErpExtApBillDO::getStatus, ErpExtBillStatusEnum.VOID.getStatus()));
    }

    default ErpExtApBillDO selectByIdForUpdate(Long id) {
        return selectOneForUpdate(ErpExtApBillDO::getId, id);
    }

    default PageResult<ErpExtApBillDO> selectPage(ErpExtApBillPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpExtApBillDO>()
                .likeIfPresent(ErpExtApBillDO::getBillNo, reqVO.getBillNo())
                .eqIfPresent(ErpExtApBillDO::getSupplierId, reqVO.getSupplierId())
                .eqIfPresent(ErpExtApBillDO::getSourceType, reqVO.getSourceType())
                .eqIfPresent(ErpExtApBillDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ErpExtApBillDO::getBizDate, reqVO.getBizDateStart(), reqVO.getBizDateEnd())
                .orderByDesc(ErpExtApBillDO::getId));
    }

    default List<ErpExtApBillDO> selectActiveList(Long supplierId) {
        return selectList(new LambdaQueryWrapperX<ErpExtApBillDO>()
                .eqIfPresent(ErpExtApBillDO::getSupplierId, supplierId)
                .ne(ErpExtApBillDO::getStatus, ErpExtBillStatusEnum.VOID.getStatus())
                .orderByAsc(ErpExtApBillDO::getSupplierId)
                .orderByAsc(ErpExtApBillDO::getBizDate)
                .orderByAsc(ErpExtApBillDO::getId));
    }

}
