package cn.iocoder.yudao.module.erpext.dal.mysql.approval;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.approval.ErpExtApprovalDO;
import cn.iocoder.yudao.module.erpext.enums.ErpExtApprovalStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 单据审批记录 Mapper
 */
@Mapper
public interface ErpExtApprovalMapper extends BaseMapperX<ErpExtApprovalDO> {

    default List<ErpExtApprovalDO> selectListByBiz(Integer bizType, Long bizId) {
        return selectList(new LambdaQueryWrapperX<ErpExtApprovalDO>()
                .eq(ErpExtApprovalDO::getBizType, bizType)
                .eq(ErpExtApprovalDO::getBizId, bizId)
                .orderByDesc(ErpExtApprovalDO::getId));
    }

    /** 当前待审批记录（至多一条，由唯一索引保证） */
    default ErpExtApprovalDO selectPendingByBiz(Integer bizType, Long bizId) {
        List<ErpExtApprovalDO> list = selectList(new LambdaQueryWrapperX<ErpExtApprovalDO>()
                .eq(ErpExtApprovalDO::getBizType, bizType)
                .eq(ErpExtApprovalDO::getBizId, bizId)
                .eq(ErpExtApprovalDO::getStatus, ErpExtApprovalStatusEnum.PENDING.getStatus()));
        return list.isEmpty() ? null : list.get(0);
    }

    /** 当前待审批记录（锁定当前读；不加 ORDER BY，避免锁范围变化） */
    default ErpExtApprovalDO selectPendingByBizForUpdate(Integer bizType, Long bizId) {
        List<ErpExtApprovalDO> list = selectListForUpdate(new LambdaQueryWrapperX<ErpExtApprovalDO>()
                .eq(ErpExtApprovalDO::getBizType, bizType)
                .eq(ErpExtApprovalDO::getBizId, bizId)
                .eq(ErpExtApprovalDO::getStatus, ErpExtApprovalStatusEnum.PENDING.getStatus()));
        return list.isEmpty() ? null : list.get(0);
    }

}
