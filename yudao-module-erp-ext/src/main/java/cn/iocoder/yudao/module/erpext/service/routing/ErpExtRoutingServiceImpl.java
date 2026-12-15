package cn.iocoder.yudao.module.erpext.service.routing;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erpext.controller.admin.routing.vo.ErpExtRoutingPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.routing.vo.ErpExtRoutingSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingStepDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.workcenter.ErpExtWorkCenterDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.routing.ErpExtRoutingMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.routing.ErpExtRoutingStepMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.workcenter.ErpExtWorkCenterMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtLifecycleStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_EFFECTIVE_DATE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_EXPIRE_DATE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_PRODUCT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_PRODUCT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STANDARD_HOURS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_EMPTY;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_NAME_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_NAME_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_NO_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_STEP_NO_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_VERSION_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_VERSION_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_VERSION_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_WORK_CENTER_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.ROUTING_WORK_CENTER_REQUIRED;

/**
 * 工艺路线 Service 实现类
 */
@Service
@Validated
public class ErpExtRoutingServiceImpl implements ErpExtRoutingService {

    private static final Integer DRAFT = ErpExtLifecycleStatusEnum.DRAFT.getStatus();
    private static final Integer ACTIVE = ErpExtLifecycleStatusEnum.ACTIVE.getStatus();

    @Resource
    private ErpExtRoutingMapper routingMapper;

    @Resource
    private ErpExtRoutingStepMapper routingStepMapper;

    @Resource
    private ErpExtWorkCenterMapper workCenterMapper;

    @Resource
    private ErpProductService erpProductService;

    @Override
    public PageResult<ErpExtRoutingDO> getRoutingPage(ErpExtRoutingPageReqVO reqVO) {
        return routingMapper.selectPage(reqVO);
    }

    @Override
    public ErpExtRoutingDO getRouting(Long id) {
        if (id == null) {
            return null;
        }
        return routingMapper.selectById(id);
    }

    @Override
    public List<ErpExtRoutingStepDO> getRoutingSteps(Long routingId) {
        if (routingId == null) {
            return new ArrayList<>();
        }
        return routingStepMapper.selectListByRoutingId(routingId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveRouting(ErpExtRoutingSaveReqVO reqVO) {
        String version = validateHeader(reqVO);
        List<ErpExtRoutingStepDO> steps = buildValidatedSteps(reqVO.getSteps());

        if (reqVO.getId() == null) {
            checkVersionUnique(reqVO.getProductId(), version, null);
            ErpExtRoutingDO entity = ErpExtRoutingDO.builder()
                    .productId(reqVO.getProductId())
                    .version(version)
                    .status(DRAFT)
                    .defaultFlag(false)
                    .effectiveDate(reqVO.getEffectiveDate())
                    .expireDate(reqVO.getExpireDate())
                    .remark(reqVO.getRemark())
                    .build();
            try {
                routingMapper.insert(entity);
            } catch (DuplicateKeyException e) {
                // 并发创建同产品同版本：唯一索引兜底，转为业务错误码
                throw exception(ROUTING_VERSION_DUPLICATE);
            }
            insertSteps(entity.getId(), steps);
            return entity.getId();
        }

        // 修改草稿前先锁定该行（当前读），避免与并发生效/停用/删除交错
        ErpExtRoutingDO existing = requireRoutingForUpdate(reqVO.getId());
        if (!DRAFT.equals(existing.getStatus())) {
            throw exception(ROUTING_STATUS_INVALID);
        }
        checkVersionUnique(reqVO.getProductId(), version, existing.getId());
        ErpExtRoutingDO update = new ErpExtRoutingDO();
        update.setId(existing.getId());
        update.setProductId(reqVO.getProductId());
        update.setVersion(version);
        update.setEffectiveDate(reqVO.getEffectiveDate());
        update.setExpireDate(reqVO.getExpireDate()); // updateStrategy=ALWAYS，可清空
        update.setRemark(reqVO.getRemark());
        routingMapper.updateById(update);
        // 明细整单替换：逻辑删除旧工序，再插入新工序
        routingStepMapper.deleteByRoutingId(existing.getId());
        insertSteps(existing.getId(), steps);
        return existing.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activateRouting(Long id) {
        ErpExtRoutingDO routing = requireRoutingForUpdate(id);
        if (!DRAFT.equals(routing.getStatus())) {
            throw exception(ROUTING_STATUS_INVALID);
        }
        List<ErpExtRoutingStepDO> steps = routingStepMapper.selectListByRoutingId(id);
        if (steps.isEmpty()) {
            throw exception(ROUTING_STEP_EMPTY);
        }
        // 生效前复核工作中心仍存在且启用
        for (ErpExtRoutingStepDO step : steps) {
            validateWorkCenter(step.getWorkCenterId());
        }
        // 必须基于完整实体更新：expireDate/remark 为 updateStrategy=ALWAYS，用空壳对象 updateById 会把这些列清空
        routing.setStatus(ACTIVE);
        routingMapper.updateById(routing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableRouting(Long id) {
        ErpExtRoutingDO routing = requireRoutingForUpdate(id);
        if (!ACTIVE.equals(routing.getStatus())) {
            throw exception(ROUTING_STATUS_INVALID);
        }
        routing.setStatus(ErpExtLifecycleStatusEnum.DISABLED.getStatus());
        routing.setDefaultFlag(false);
        routingMapper.updateById(routing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultRouting(Long id) {
        ErpExtRoutingDO routing = requireRoutingForUpdate(id);
        if (!ACTIVE.equals(routing.getStatus())) {
            throw exception(ROUTING_STATUS_INVALID);
        }
        // 同一产品最多一个默认版本：逐个锁定其他默认版本再清除，避免并发状态变化被整行写回
        for (ErpExtRoutingDO other : routingMapper.selectListByProductId(routing.getProductId())) {
            if (!other.getId().equals(id) && Boolean.TRUE.equals(other.getDefaultFlag())) {
                ErpExtRoutingDO locked = routingMapper.selectOneForUpdate(ErpExtRoutingDO::getId, other.getId());
                if (locked != null && Boolean.TRUE.equals(locked.getDefaultFlag())) {
                    locked.setDefaultFlag(false);
                    routingMapper.updateById(locked);
                }
            }
        }
        routing.setDefaultFlag(true);
        routingMapper.updateById(routing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRouting(Long id) {
        ErpExtRoutingDO routing = requireRoutingForUpdate(id);
        if (!DRAFT.equals(routing.getStatus())) {
            throw exception(ROUTING_STATUS_INVALID);
        }
        routingStepMapper.deleteByRoutingId(id);
        routingMapper.deleteById(id);
    }

    @Override
    public ErpExtRoutingDO getEffectiveRouting(Long productId, LocalDate date) {
        if (productId == null) {
            return null;
        }
        LocalDate refDate = date != null ? date : LocalDate.now();
        ErpExtRoutingDO defaultBom = null;
        ErpExtRoutingDO first = null;
        for (ErpExtRoutingDO routing : routingMapper.selectActiveListByProductId(productId)) {
            if (!isEffectiveOnDate(routing, refDate)) {
                continue;
            }
            if (first == null) {
                first = routing;
            }
            if (Boolean.TRUE.equals(routing.getDefaultFlag())) {
                defaultBom = routing;
                break;
            }
        }
        return defaultBom != null ? defaultBom : first;
    }

    // ========== 内部方法 ==========

    private ErpExtRoutingDO requireRouting(Long id) {
        if (id == null) {
            throw exception(ROUTING_NOT_EXISTS);
        }
        ErpExtRoutingDO routing = routingMapper.selectById(id);
        if (routing == null) {
            throw exception(ROUTING_NOT_EXISTS);
        }
        return routing;
    }

    /** 锁定读（当前读）工艺路线头：所有状态变更/草稿修改都先锁行，防止并发越过状态机 */
    private ErpExtRoutingDO requireRoutingForUpdate(Long id) {
        if (id == null) {
            throw exception(ROUTING_NOT_EXISTS);
        }
        ErpExtRoutingDO routing = routingMapper.selectOneForUpdate(ErpExtRoutingDO::getId, id);
        if (routing == null) {
            throw exception(ROUTING_NOT_EXISTS);
        }
        return routing;
    }

    private String validateHeader(ErpExtRoutingSaveReqVO reqVO) {
        if (reqVO == null || reqVO.getProductId() == null) {
            throw exception(ROUTING_PRODUCT_REQUIRED);
        }
        if (erpProductService.getProduct(reqVO.getProductId()) == null) {
            throw exception(ROUTING_PRODUCT_NOT_EXISTS);
        }
        if (StrUtil.isBlank(reqVO.getVersion())) {
            throw exception(ROUTING_VERSION_REQUIRED);
        }
        String version = reqVO.getVersion().trim();
        if (version.length() > 32) {
            throw exception(ROUTING_VERSION_TOO_LONG);
        }
        if (reqVO.getRemark() != null && reqVO.getRemark().length() > 500) {
            throw exception(ROUTING_REMARK_TOO_LONG);
        }
        if (reqVO.getEffectiveDate() == null) {
            throw exception(ROUTING_EFFECTIVE_DATE_REQUIRED);
        }
        if (reqVO.getExpireDate() != null && !reqVO.getExpireDate().isAfter(reqVO.getEffectiveDate())) {
            throw exception(ROUTING_EXPIRE_DATE_INVALID);
        }
        return version;
    }

    private void checkVersionUnique(Long productId, String version, Long selfId) {
        ErpExtRoutingDO same = routingMapper.selectByProductIdAndVersion(productId, version);
        if (same != null && !same.getId().equals(selfId)) {
            throw exception(ROUTING_VERSION_DUPLICATE);
        }
    }

    private List<ErpExtRoutingStepDO> buildValidatedSteps(List<ErpExtRoutingSaveReqVO.Step> steps) {
        if (steps == null || steps.isEmpty()) {
            throw exception(ROUTING_STEP_EMPTY);
        }
        Set<Integer> stepNos = new HashSet<>();
        List<ErpExtRoutingStepDO> result = new ArrayList<>(steps.size());
        for (ErpExtRoutingSaveReqVO.Step step : steps) {
            if (step == null || step.getStepNo() == null || step.getStepNo() <= 0) {
                throw exception(ROUTING_STEP_NO_INVALID);
            }
            if (!stepNos.add(step.getStepNo())) {
                throw exception(ROUTING_STEP_NO_DUPLICATE, step.getStepNo());
            }
            if (StrUtil.isBlank(step.getStepName())) {
                throw exception(ROUTING_STEP_NAME_REQUIRED);
            }
            if (step.getStepName().trim().length() > 100) {
                throw exception(ROUTING_STEP_NAME_TOO_LONG);
            }
            if (step.getRemark() != null && step.getRemark().length() > 500) {
                throw exception(ROUTING_REMARK_TOO_LONG);
            }
            validateWorkCenter(step.getWorkCenterId());
            BigDecimal hours = step.getStandardHours() != null ? step.getStandardHours() : BigDecimal.ZERO;
            if (hours.compareTo(BigDecimal.ZERO) < 0) {
                throw exception(ROUTING_STANDARD_HOURS_INVALID);
            }
            result.add(ErpExtRoutingStepDO.builder()
                    .stepNo(step.getStepNo())
                    .stepName(step.getStepName().trim())
                    .workCenterId(step.getWorkCenterId())
                    .standardHours(hours)
                    .subcontractFlag(Boolean.TRUE.equals(step.getSubcontractFlag()))
                    .inspectionFlag(Boolean.TRUE.equals(step.getInspectionFlag()))
                    .remark(step.getRemark())
                    .build());
        }
        return result;
    }

    private void validateWorkCenter(Long workCenterId) {
        if (workCenterId == null) {
            throw exception(ROUTING_WORK_CENTER_REQUIRED);
        }
        ErpExtWorkCenterDO workCenter = workCenterMapper.selectById(workCenterId);
        if (workCenter == null || !CommonStatusEnum.ENABLE.getStatus().equals(workCenter.getStatus())) {
            throw exception(ROUTING_WORK_CENTER_NOT_EXISTS, workCenterId);
        }
    }

    private void insertSteps(Long routingId, List<ErpExtRoutingStepDO> steps) {
        for (ErpExtRoutingStepDO step : steps) {
            step.setId(null);
            step.setRoutingId(routingId);
            routingStepMapper.insert(step);
        }
    }

    static boolean isEffectiveOnDate(ErpExtRoutingDO routing, LocalDate date) {
        if (routing.getEffectiveDate() == null || date.isBefore(routing.getEffectiveDate())) {
            return false;
        }
        return routing.getExpireDate() == null || !date.isAfter(routing.getExpireDate());
    }

}
