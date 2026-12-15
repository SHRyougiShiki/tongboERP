package cn.iocoder.yudao.module.erpext.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 应收单 Mapper
 */
@Mapper
public interface ErpExtArBillMapper extends BaseMapperX<ErpExtArBillDO> {

    /** 查询来源单据对应的有效应收单（已作废 VOID 不算） */
    default ErpExtArBillDO selectBySource(Integer sourceType, Long sourceId) {
        return selectOne(new LambdaQueryWrapperX<ErpExtArBillDO>()
                .eq(ErpExtArBillDO::getSourceType, sourceType)
                .eq(ErpExtArBillDO::getSourceId, sourceId)
                .ne(ErpExtArBillDO::getStatus, ErpExtBillStatusEnum.VOID.getStatus()));
    }

    /** 锁定应收单行，核销/冲销时串行化同单并发 */
    default ErpExtArBillDO selectByIdForUpdate(Long id) {
        return selectOneForUpdate(ErpExtArBillDO::getId, id);
    }

    default PageResult<ErpExtArBillDO> selectPage(ErpExtArBillPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpExtArBillDO>()
                .likeIfPresent(ErpExtArBillDO::getBillNo, reqVO.getBillNo())
                .eqIfPresent(ErpExtArBillDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(ErpExtArBillDO::getSourceType, reqVO.getSourceType())
                .eqIfPresent(ErpExtArBillDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ErpExtArBillDO::getBizDate, reqVO.getBizDateStart(), reqVO.getBizDateEnd())
                .orderByDesc(ErpExtArBillDO::getId));
    }

    /** 未作废应收单列表（账龄分析用） */
    default List<ErpExtArBillDO> selectActiveList(Long customerId) {
        return selectList(new LambdaQueryWrapperX<ErpExtArBillDO>()
                .eqIfPresent(ErpExtArBillDO::getCustomerId, customerId)
                .ne(ErpExtArBillDO::getStatus, ErpExtBillStatusEnum.VOID.getStatus())
                .orderByAsc(ErpExtArBillDO::getCustomerId)
                .orderByAsc(ErpExtArBillDO::getBizDate)
                .orderByAsc(ErpExtArBillDO::getId));
    }

}
