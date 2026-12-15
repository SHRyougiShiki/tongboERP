package cn.iocoder.yudao.module.erpext.service.workcenter;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.workcenter.ErpExtWorkCenterDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.routing.ErpExtRoutingStepMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.workcenter.ErpExtWorkCenterMapper;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_CODE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_CODE_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_IN_USE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_NAME_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_NAME_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.WORK_CENTER_STATUS_INVALID;

/**
 * 工作中心 Service 实现类
 */
@Service
@Validated
public class ErpExtWorkCenterServiceImpl implements ErpExtWorkCenterService {

    @Resource
    private ErpExtWorkCenterMapper workCenterMapper;

    @Resource
    private ErpExtRoutingStepMapper routingStepMapper;

    @Override
    public PageResult<ErpExtWorkCenterDO> getWorkCenterPage(ErpExtWorkCenterPageReqVO reqVO) {
        return workCenterMapper.selectPage(reqVO);
    }

    @Override
    public ErpExtWorkCenterDO getWorkCenter(Long id) {
        if (id == null) {
            return null;
        }
        return workCenterMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createWorkCenter(ErpExtWorkCenterSaveReqVO reqVO) {
        String code = validateAndNormalize(reqVO, null);
        ErpExtWorkCenterDO entity = ErpExtWorkCenterDO.builder()
                .code(code)
                .name(reqVO.getName().trim())
                .status(normalizeStatus(reqVO.getStatus()))
                .remark(reqVO.getRemark())
                .build();
        try {
            workCenterMapper.insert(entity);
        } catch (DuplicateKeyException e) {
            // 并发创建同编码：唯一索引兜底，转为业务错误码
            throw exception(WORK_CENTER_CODE_DUPLICATE, code);
        }
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWorkCenter(ErpExtWorkCenterSaveReqVO reqVO) {
        if (reqVO == null || reqVO.getId() == null) {
            throw exception(WORK_CENTER_NOT_EXISTS);
        }
        ErpExtWorkCenterDO existing = workCenterMapper.selectOneForUpdate(ErpExtWorkCenterDO::getId, reqVO.getId());
        if (existing == null) {
            throw exception(WORK_CENTER_NOT_EXISTS);
        }
        String code = validateAndNormalize(reqVO, reqVO.getId());
        ErpExtWorkCenterDO update = new ErpExtWorkCenterDO();
        update.setId(existing.getId());
        update.setCode(code);
        update.setName(reqVO.getName().trim());
        update.setStatus(normalizeStatus(reqVO.getStatus()));
        update.setRemark(reqVO.getRemark()); // remark 字段 updateStrategy=ALWAYS，可清空
        try {
            workCenterMapper.updateById(update);
        } catch (DuplicateKeyException e) {
            throw exception(WORK_CENTER_CODE_DUPLICATE, code);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWorkCenter(Long id) {
        ErpExtWorkCenterDO existing = id == null ? null
                : workCenterMapper.selectOneForUpdate(ErpExtWorkCenterDO::getId, id);
        if (existing == null) {
            throw exception(WORK_CENTER_NOT_EXISTS);
        }
        Long refCount = routingStepMapper.selectCountByWorkCenterId(id);
        if (refCount != null && refCount > 0) {
            throw exception(WORK_CENTER_IN_USE);
        }
        workCenterMapper.deleteById(id);
    }

    private String validateAndNormalize(ErpExtWorkCenterSaveReqVO reqVO, Long selfId) {
        if (reqVO == null || StrUtil.isBlank(reqVO.getCode())) {
            throw exception(WORK_CENTER_CODE_REQUIRED);
        }
        if (StrUtil.isBlank(reqVO.getName())) {
            throw exception(WORK_CENTER_NAME_REQUIRED);
        }
        String code = reqVO.getCode().trim();
        if (code.length() > 64) {
            throw exception(WORK_CENTER_CODE_TOO_LONG);
        }
        if (reqVO.getName().trim().length() > 100) {
            throw exception(WORK_CENTER_NAME_TOO_LONG);
        }
        if (reqVO.getRemark() != null && reqVO.getRemark().length() > 500) {
            throw exception(WORK_CENTER_REMARK_TOO_LONG);
        }
        ErpExtWorkCenterDO sameCode = workCenterMapper.selectByCode(code);
        if (sameCode != null && !sameCode.getId().equals(selfId)) {
            throw exception(WORK_CENTER_CODE_DUPLICATE, code);
        }
        normalizeStatus(reqVO.getStatus()); // 提前校验状态合法性
        return code;
    }

    private static Integer normalizeStatus(Integer status) {
        if (status == null) {
            return CommonStatusEnum.ENABLE.getStatus();
        }
        if (!CommonStatusEnum.ENABLE.getStatus().equals(status) && !CommonStatusEnum.DISABLE.getStatus().equals(status)) {
            throw exception(WORK_CENTER_STATUS_INVALID);
        }
        return status;
    }

}
