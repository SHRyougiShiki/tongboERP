package cn.iocoder.yudao.module.erpext.service.approval;

import cn.iocoder.yudao.module.erpext.dal.dataobject.approval.ErpExtApprovalDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.approval.ErpExtApprovalMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtApprovalBizTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtApprovalStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_BIZ_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_NOT_PENDING;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_OPERATOR_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_PENDING_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.APPROVAL_REJECT_REASON_TOO_LONG;

/**
 * 单据审批记录 Service 实现类
 */
@Service
@Validated
public class ErpExtApprovalServiceImpl implements ErpExtApprovalService {

    @Resource
    private ErpExtApprovalMapper approvalMapper;

    @Override
    public List<ErpExtApprovalDO> getApprovalList(Integer bizType, Long bizId) {
        validateBizType(bizType);
        if (bizId == null) {
            return List.of();
        }
        return approvalMapper.selectListByBiz(bizType, bizId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPending(Integer bizType, Long bizId, String bizNo, Long submitterId) {
        validateBizType(bizType);
        if (submitterId == null) {
            throw exception(APPROVAL_OPERATOR_REQUIRED);
        }
        // 应用层先查一次给出明确错误；并发场景由生成列唯一索引 uk_erp_ext_approval_pending 兜底
        if (approvalMapper.selectPendingByBiz(bizType, bizId) != null) {
            throw exception(APPROVAL_PENDING_EXISTS);
        }
        ErpExtApprovalDO record = ErpExtApprovalDO.builder()
                .bizType(bizType)
                .bizId(bizId)
                .bizNo(bizNo != null ? bizNo : "")
                .status(ErpExtApprovalStatusEnum.PENDING.getStatus())
                .submitterId(submitterId)
                .submitTime(LocalDateTime.now())
                .autoApproved(false)
                .build();
        try {
            approvalMapper.insert(record);
        } catch (DuplicateKeyException e) {
            throw exception(APPROVAL_PENDING_EXISTS);
        }
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAutoApproved(Long id) {
        markApproved(id, null, true);
    }

    @Override
    public ErpExtApprovalDO getPendingForUpdate(Integer bizType, Long bizId) {
        validateBizType(bizType);
        ErpExtApprovalDO pending = approvalMapper.selectPendingByBizForUpdate(bizType, bizId);
        if (pending == null) {
            throw exception(APPROVAL_NOT_PENDING);
        }
        return pending;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markApproved(Long id, Long approverId) {
        if (approverId == null) {
            throw exception(APPROVAL_OPERATOR_REQUIRED);
        }
        markApproved(id, approverId, false);
    }

    private void markApproved(Long id, Long approverId, boolean autoApproved) {
        ErpExtApprovalDO update = new ErpExtApprovalDO();
        update.setId(id);
        update.setStatus(ErpExtApprovalStatusEnum.APPROVED.getStatus());
        update.setApproverId(approverId);
        update.setApproveTime(LocalDateTime.now());
        update.setAutoApproved(autoApproved);
        if (approvalMapper.updateById(update) == 0) {
            throw exception(APPROVAL_NOT_PENDING);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRejected(Long id, Long approverId, String reason) {
        if (approverId == null) {
            throw exception(APPROVAL_OPERATOR_REQUIRED);
        }
        String normalizedReason = normalizeReason(reason);
        ErpExtApprovalDO update = new ErpExtApprovalDO();
        update.setId(id);
        update.setStatus(ErpExtApprovalStatusEnum.REJECTED.getStatus());
        update.setApproverId(approverId);
        update.setApproveTime(LocalDateTime.now());
        update.setRejectReason(normalizedReason);
        if (approvalMapper.updateById(update) == 0) {
            throw exception(APPROVAL_NOT_PENDING);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markWithdrawn(Long id) {
        ErpExtApprovalDO update = new ErpExtApprovalDO();
        update.setId(id);
        update.setStatus(ErpExtApprovalStatusEnum.WITHDRAWN.getStatus());
        update.setApproveTime(LocalDateTime.now());
        if (approvalMapper.updateById(update) == 0) {
            throw exception(APPROVAL_NOT_PENDING);
        }
    }

    private static String normalizeReason(String reason) {
        if (reason == null) {
            return null;
        }
        String trimmed = reason.trim();
        if (trimmed.length() > 500) {
            throw exception(APPROVAL_REJECT_REASON_TOO_LONG);
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static void validateBizType(Integer bizType) {
        if (ErpExtApprovalBizTypeEnum.valueOf(bizType) == null) {
            throw exception(APPROVAL_BIZ_TYPE_INVALID);
        }
    }

}
