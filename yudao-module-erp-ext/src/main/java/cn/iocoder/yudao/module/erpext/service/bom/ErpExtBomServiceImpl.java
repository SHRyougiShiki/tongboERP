package cn.iocoder.yudao.module.erpext.service.bom;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomCopyReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomWhereUsedRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomLineDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.bom.ErpExtBomLineMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.bom.ErpExtBomMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBomSupplyTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtLifecycleStatusEnum;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtApprovalThresholdService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_APPROVAL_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_COMPONENT_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_COMPONENT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_COMPONENT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_COMPONENT_SELF;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_CYCLE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_EFFECTIVE_DATE_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_EXPIRE_DATE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_LINE_EMPTY;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_LOSS_RATE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_PROCESS_NO_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_PRODUCT_NOT_EXISTS;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_PRODUCT_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_QUANTITY_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_QUANTITY_OUT_OF_RANGE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_REMARK_TOO_LONG;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_STATUS_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_SUPPLY_TYPE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_VERSION_DUPLICATE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_VERSION_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_VERSION_TOO_LONG;

/**
 * BOM Service 实现类
 */
@Service
@Validated
public class ErpExtBomServiceImpl implements ErpExtBomService {

    private static final Integer DRAFT = ErpExtLifecycleStatusEnum.DRAFT.getStatus();
    private static final Integer ACTIVE = ErpExtLifecycleStatusEnum.ACTIVE.getStatus();
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Resource
    private ErpExtBomMapper bomMapper;

    @Resource
    private ErpExtBomLineMapper bomLineMapper;

    @Resource
    private ErpProductService erpProductService;

    @Resource
    private ErpExtApprovalThresholdService approvalThresholdService;

    @Override
    public PageResult<ErpExtBomDO> getBomPage(ErpExtBomPageReqVO reqVO) {
        return bomMapper.selectPage(reqVO);
    }

    @Override
    public ErpExtBomDO getBom(Long id) {
        if (id == null) {
            return null;
        }
        return bomMapper.selectById(id);
    }

    @Override
    public List<ErpExtBomLineDO> getBomLines(Long bomId) {
        if (bomId == null) {
            return new ArrayList<>();
        }
        return bomLineMapper.selectListByBomId(bomId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveBom(ErpExtBomSaveReqVO reqVO) {
        String version = validateHeader(reqVO);
        List<ErpExtBomLineDO> lines = buildValidatedLines(reqVO.getProductId(), reqVO.getLines());

        // 修改草稿先锁定该行（当前读），避免与并发生效/停用/删除交错导致已生效 BOM 被改
        ErpExtBomDO existing = null;
        if (reqVO.getId() != null) {
            existing = requireBomForUpdate(reqVO.getId());
            if (!DRAFT.equals(existing.getStatus())) {
                throw exception(BOM_STATUS_INVALID);
            }
        }
        validateNoCycle(reqVO.getProductId(), lines, reqVO.getEffectiveDate(), false);

        if (existing == null) {
            checkVersionUnique(reqVO.getProductId(), version, null);
            ErpExtBomDO entity = ErpExtBomDO.builder()
                    .productId(reqVO.getProductId())
                    .version(version)
                    .status(DRAFT)
                    .defaultFlag(false)
                    .effectiveDate(reqVO.getEffectiveDate())
                    .expireDate(reqVO.getExpireDate())
                    .remark(reqVO.getRemark())
                    .build();
            try {
                bomMapper.insert(entity);
            } catch (DuplicateKeyException e) {
                // 并发创建同产品同版本：唯一索引兜底，转为业务错误码
                throw exception(BOM_VERSION_DUPLICATE);
            }
            insertLines(entity.getId(), lines);
            return entity.getId();
        }

        checkVersionUnique(reqVO.getProductId(), version, existing.getId());
        ErpExtBomDO update = new ErpExtBomDO();
        update.setId(existing.getId());
        update.setProductId(reqVO.getProductId());
        update.setVersion(version);
        update.setEffectiveDate(reqVO.getEffectiveDate());
        update.setExpireDate(reqVO.getExpireDate()); // updateStrategy=ALWAYS，可清空
        update.setRemark(reqVO.getRemark());
        bomMapper.updateById(update);
        // 明细整单替换：逻辑删除旧行，再插入新行
        bomLineMapper.deleteByBomId(existing.getId());
        insertLines(existing.getId(), lines);
        return existing.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyBom(ErpExtBomCopyReqVO reqVO) {
        if (reqVO == null || reqVO.getSourceId() == null) {
            throw exception(BOM_NOT_EXISTS);
        }
        ErpExtBomDO source = bomMapper.selectById(reqVO.getSourceId());
        if (source == null) {
            throw exception(BOM_NOT_EXISTS);
        }
        if (StrUtil.isBlank(reqVO.getNewVersion())) {
            throw exception(BOM_VERSION_REQUIRED);
        }
        String newVersion = reqVO.getNewVersion().trim();
        if (newVersion.length() > 32) {
            throw exception(BOM_VERSION_TOO_LONG);
        }
        if (reqVO.getRemark() != null && reqVO.getRemark().length() > 500) {
            throw exception(BOM_REMARK_TOO_LONG);
        }
        checkVersionUnique(source.getProductId(), newVersion, null);
        // 日期：未传沿用源；只传生效日期时失效日期以入参为准（可空）
        LocalDate effectiveDate = reqVO.getEffectiveDate() != null ? reqVO.getEffectiveDate() : source.getEffectiveDate();
        LocalDate expireDate;
        if (reqVO.getExpireDate() != null) {
            expireDate = reqVO.getExpireDate();
        } else if (reqVO.getEffectiveDate() != null) {
            expireDate = null;
        } else {
            expireDate = source.getExpireDate();
        }
        validateDates(effectiveDate, expireDate);
        String remark = reqVO.getRemark() != null ? reqVO.getRemark() : source.getRemark();

        // 复制明细并做与 saveBom 相同的校验：子件仍存在 + 新日期下不构成循环引用
        List<ErpExtBomLineDO> copiedLines = new ArrayList<>();
        for (ErpExtBomLineDO line : bomLineMapper.selectListByBomId(source.getId())) {
            if (erpProductService.getProduct(line.getComponentProductId()) == null) {
                throw exception(BOM_COMPONENT_NOT_EXISTS, line.getComponentProductId());
            }
            copiedLines.add(ErpExtBomLineDO.builder()
                    .lineNo(line.getLineNo())
                    .componentProductId(line.getComponentProductId())
                    .quantity(line.getQuantity())
                    .lossRate(line.getLossRate())
                    .supplyType(line.getSupplyType())
                    .processNo(line.getProcessNo())
                    .remark(line.getRemark())
                    .build());
        }
        validateNoCycle(source.getProductId(), copiedLines, effectiveDate, false);

        ErpExtBomDO entity = ErpExtBomDO.builder()
                .productId(source.getProductId())
                .version(newVersion)
                .status(DRAFT)
                .defaultFlag(false)
                .effectiveDate(effectiveDate)
                .expireDate(expireDate)
                .remark(remark)
                .build();
        try {
            bomMapper.insert(entity);
        } catch (DuplicateKeyException e) {
            throw exception(BOM_VERSION_DUPLICATE);
        }
        insertLines(entity.getId(), copiedLines);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activateBom(Long id) {
        // 先锁定全部 BOM 行：串行化并发激活，防止两个并发激活各自通过循环校验后写入 A→B、B→A 的循环
        // （BOM 表量级小，粗粒度表级行锁换取正确性；锁定读为当前读，不受 RR 快照影响）
        bomMapper.selectListForUpdate(new LambdaQueryWrapper<>());
        ErpExtBomDO bom = requireBomForUpdate(id);
        if (!DRAFT.equals(bom.getStatus())) {
            throw exception(BOM_STATUS_INVALID);
        }
        // FR-MDM-07/13：BOM 生效需审批（可配置）
        if (approvalThresholdService.isBomApprovalEnabled()) {
            throw exception(BOM_APPROVAL_REQUIRED);
        }
        List<ErpExtBomLineDO> lines = bomLineMapper.selectListByBomIdForUpdate(id);
        if (lines.isEmpty()) {
            throw exception(BOM_LINE_EMPTY);
        }
        // 生效时再校验一次循环引用（期间其他 BOM 的生效状态可能已变化），使用锁定当前读
        validateNoCycle(bom.getProductId(), lines, bom.getEffectiveDate(), true);
        // 必须基于完整实体更新：expireDate/remark 为 updateStrategy=ALWAYS，用空壳对象 updateById 会把这些列清空
        bom.setStatus(ACTIVE);
        bomMapper.updateById(bom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableBom(Long id) {
        ErpExtBomDO bom = requireBomForUpdate(id);
        if (!ACTIVE.equals(bom.getStatus())) {
            throw exception(BOM_STATUS_INVALID);
        }
        bom.setStatus(ErpExtLifecycleStatusEnum.DISABLED.getStatus());
        bom.setDefaultFlag(false);
        bomMapper.updateById(bom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultBom(Long id) {
        ErpExtBomDO bom = requireBomForUpdate(id);
        if (!ACTIVE.equals(bom.getStatus())) {
            throw exception(BOM_STATUS_INVALID);
        }
        // 同一产品最多一个默认版本：逐个锁定其他默认版本再清除，避免把并发已停用的版本整行写回
        for (ErpExtBomDO other : bomMapper.selectListByProductId(bom.getProductId())) {
            if (!other.getId().equals(id) && Boolean.TRUE.equals(other.getDefaultFlag())) {
                ErpExtBomDO locked = bomMapper.selectOneForUpdate(ErpExtBomDO::getId, other.getId());
                if (locked != null && Boolean.TRUE.equals(locked.getDefaultFlag())) {
                    locked.setDefaultFlag(false);
                    bomMapper.updateById(locked);
                }
            }
        }
        bom.setDefaultFlag(true);
        bomMapper.updateById(bom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBom(Long id) {
        ErpExtBomDO bom = requireBomForUpdate(id);
        if (!DRAFT.equals(bom.getStatus())) {
            throw exception(BOM_STATUS_INVALID);
        }
        bomLineMapper.deleteByBomId(id);
        bomMapper.deleteById(id);
    }

    @Override
    public List<ErpExtBomWhereUsedRespVO> getWhereUsed(Long componentProductId) {
        if (componentProductId == null) {
            throw exception(BOM_COMPONENT_REQUIRED);
        }
        List<ErpExtBomLineDO> lines = bomLineMapper.selectListByComponentProductId(componentProductId);
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> bomIds = lines.stream().map(ErpExtBomLineDO::getBomId).collect(Collectors.toSet());
        Map<Long, ErpExtBomDO> bomMap = bomMapper.selectBatchIds(bomIds).stream()
                .collect(Collectors.toMap(ErpExtBomDO::getId, b -> b));
        List<ErpExtBomWhereUsedRespVO> result = new ArrayList<>(lines.size());
        for (ErpExtBomLineDO line : lines) {
            ErpExtBomDO bom = bomMap.get(line.getBomId());
            if (bom == null) {
                continue;
            }
            ErpExtBomWhereUsedRespVO vo = new ErpExtBomWhereUsedRespVO();
            vo.setBomId(bom.getId());
            vo.setParentProductId(bom.getProductId());
            vo.setVersion(bom.getVersion());
            vo.setStatus(bom.getStatus());
            vo.setDefaultFlag(bom.getDefaultFlag());
            vo.setEffectiveDate(bom.getEffectiveDate());
            vo.setExpireDate(bom.getExpireDate());
            vo.setLineId(line.getId());
            vo.setLineNo(line.getLineNo());
            vo.setComponentProductId(line.getComponentProductId());
            vo.setQuantity(line.getQuantity());
            vo.setLossRate(line.getLossRate());
            vo.setSupplyType(line.getSupplyType());
            vo.setProcessNo(line.getProcessNo());
            result.add(vo);
        }
        return result;
    }

    @Override
    public ErpExtBomDO resolveActiveBom(Long productId, LocalDate date) {
        if (productId == null) {
            return null;
        }
        LocalDate refDate = date != null ? date : LocalDate.now();
        ErpExtBomDO defaultBom = null;
        ErpExtBomDO first = null;
        for (ErpExtBomDO bom : bomMapper.selectActiveListByProductId(productId)) {
            if (!isEffectiveOnDate(bom, refDate)) {
                continue;
            }
            if (first == null) {
                first = bom;
            }
            if (Boolean.TRUE.equals(bom.getDefaultFlag())) {
                defaultBom = bom;
                break;
            }
        }
        return defaultBom != null ? defaultBom : first;
    }

    // ========== 内部方法 ==========

    private ErpExtBomDO requireBom(Long id) {
        if (id == null) {
            throw exception(BOM_NOT_EXISTS);
        }
        ErpExtBomDO bom = bomMapper.selectById(id);
        if (bom == null) {
            throw exception(BOM_NOT_EXISTS);
        }
        return bom;
    }

    /** 锁定读（当前读）BOM 头：所有状态变更/草稿修改都先锁行，防止并发越过状态机 */
    private ErpExtBomDO requireBomForUpdate(Long id) {
        if (id == null) {
            throw exception(BOM_NOT_EXISTS);
        }
        ErpExtBomDO bom = bomMapper.selectOneForUpdate(ErpExtBomDO::getId, id);
        if (bom == null) {
            throw exception(BOM_NOT_EXISTS);
        }
        return bom;
    }

    private String validateHeader(ErpExtBomSaveReqVO reqVO) {
        if (reqVO == null || reqVO.getProductId() == null) {
            throw exception(BOM_PRODUCT_REQUIRED);
        }
        if (erpProductService.getProduct(reqVO.getProductId()) == null) {
            throw exception(BOM_PRODUCT_NOT_EXISTS);
        }
        if (StrUtil.isBlank(reqVO.getVersion())) {
            throw exception(BOM_VERSION_REQUIRED);
        }
        String version = reqVO.getVersion().trim();
        if (version.length() > 32) {
            throw exception(BOM_VERSION_TOO_LONG);
        }
        if (reqVO.getRemark() != null && reqVO.getRemark().length() > 500) {
            throw exception(BOM_REMARK_TOO_LONG);
        }
        if (reqVO.getEffectiveDate() == null) {
            throw exception(BOM_EFFECTIVE_DATE_REQUIRED);
        }
        validateDates(reqVO.getEffectiveDate(), reqVO.getExpireDate());
        return version;
    }

    private static void validateDates(LocalDate effectiveDate, LocalDate expireDate) {
        if (effectiveDate == null) {
            throw exception(BOM_EFFECTIVE_DATE_REQUIRED);
        }
        if (expireDate != null && !expireDate.isAfter(effectiveDate)) {
            throw exception(BOM_EXPIRE_DATE_INVALID);
        }
    }

    private void checkVersionUnique(Long productId, String version, Long selfId) {
        ErpExtBomDO same = bomMapper.selectByProductIdAndVersion(productId, version);
        if (same != null && !same.getId().equals(selfId)) {
            throw exception(BOM_VERSION_DUPLICATE);
        }
    }

    private List<ErpExtBomLineDO> buildValidatedLines(Long productId, List<ErpExtBomSaveReqVO.Line> lines) {
        if (lines == null || lines.isEmpty()) {
            throw exception(BOM_LINE_EMPTY);
        }
        Set<Long> components = new HashSet<>();
        List<ErpExtBomLineDO> result = new ArrayList<>(lines.size());
        int lineNo = 1;
        for (ErpExtBomSaveReqVO.Line line : lines) {
            if (line == null || line.getComponentProductId() == null) {
                throw exception(BOM_COMPONENT_REQUIRED);
            }
            Long componentId = line.getComponentProductId();
            if (componentId.equals(productId)) {
                throw exception(BOM_COMPONENT_SELF);
            }
            if (!components.add(componentId)) {
                throw exception(BOM_COMPONENT_DUPLICATE, componentId);
            }
            if (erpProductService.getProduct(componentId) == null) {
                throw exception(BOM_COMPONENT_NOT_EXISTS, componentId);
            }
            if (line.getQuantity() == null || line.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw exception(BOM_QUANTITY_INVALID);
            }
            // 与 decimal(24,6) 对齐：最多 18 位整数、6 位小数
            BigDecimal quantity = line.getQuantity().stripTrailingZeros();
            if (Math.max(quantity.scale(), 0) > 6 || quantity.precision() - quantity.scale() > 18) {
                throw exception(BOM_QUANTITY_OUT_OF_RANGE);
            }
            BigDecimal lossRate = line.getLossRate() != null ? line.getLossRate() : BigDecimal.ZERO;
            if (lossRate.compareTo(BigDecimal.ZERO) < 0 || lossRate.compareTo(HUNDRED) > 0) {
                throw exception(BOM_LOSS_RATE_INVALID);
            }
            if (ErpExtBomSupplyTypeEnum.valueOf(line.getSupplyType()) == null) {
                throw exception(BOM_SUPPLY_TYPE_INVALID);
            }
            if (line.getProcessNo() != null && line.getProcessNo() <= 0) {
                throw exception(BOM_PROCESS_NO_INVALID);
            }
            if (line.getRemark() != null && line.getRemark().length() > 500) {
                throw exception(BOM_REMARK_TOO_LONG);
            }
            result.add(ErpExtBomLineDO.builder()
                    .lineNo(lineNo++)
                    .componentProductId(componentId)
                    .quantity(line.getQuantity())
                    .lossRate(lossRate)
                    .supplyType(line.getSupplyType())
                    .processNo(line.getProcessNo())
                    .remark(line.getRemark())
                    .build());
        }
        return result;
    }

    private void insertLines(Long bomId, List<ErpExtBomLineDO> lines) {
        for (ErpExtBomLineDO line : lines) {
            line.setId(null);
            line.setBomId(bomId);
            bomLineMapper.insert(line);
        }
    }

    /**
     * 循环引用校验：以参考日期构造「产品 → 子件」有向图。
     * 当前产品使用本次提交的明细；其他产品使用其在该日期已生效的 BOM（多个生效版本取并集，保守判定）。
     *
     * @param forUpdate 是否使用锁定当前读（生效时必须为 true，避免 RR 快照读不到并发刚提交的生效 BOM）
     */
    private void validateNoCycle(Long productId, List<ErpExtBomLineDO> candidateLines, LocalDate refDate,
                                 boolean forUpdate) {
        Deque<Long> path = new ArrayDeque<>();
        path.addLast(productId);
        Set<Long> failed = new HashSet<>();
        for (ErpExtBomLineDO line : candidateLines) {
            Long child = line.getComponentProductId();
            if (child.equals(productId)) {
                path.addLast(child);
                throw exception(BOM_CYCLE, formatPath(path));
            }
            if (!failed.add(child)) {
                continue;
            }
            path.addLast(child);
            if (dfsCycle(child, productId, refDate, path, failed, forUpdate)) {
                throw exception(BOM_CYCLE, formatPath(path));
            }
            path.removeLast();
        }
    }

    private boolean dfsCycle(Long current, Long root, LocalDate refDate, Deque<Long> path, Set<Long> failed,
                             boolean forUpdate) {
        for (Long child : getEffectiveComponents(current, refDate, forUpdate)) {
            if (child.equals(root)) {
                path.addLast(child);
                return true;
            }
            if (!failed.add(child)) {
                continue;
            }
            path.addLast(child);
            if (dfsCycle(child, root, refDate, path, failed, forUpdate)) {
                return true;
            }
            path.removeLast();
        }
        return false;
    }

    private List<Long> getEffectiveComponents(Long productId, LocalDate refDate, boolean forUpdate) {
        List<Long> components = new ArrayList<>();
        List<ErpExtBomDO> activeBoms = forUpdate
                ? bomMapper.selectActiveListByProductIdForUpdate(productId)
                : bomMapper.selectActiveListByProductId(productId);
        for (ErpExtBomDO bom : activeBoms) {
            if (!isEffectiveOnDate(bom, refDate)) {
                continue;
            }
            List<ErpExtBomLineDO> bomLines = forUpdate
                    ? bomLineMapper.selectListByBomIdForUpdate(bom.getId())
                    : bomLineMapper.selectListByBomId(bom.getId());
            for (ErpExtBomLineDO line : bomLines) {
                components.add(line.getComponentProductId());
            }
        }
        return components;
    }

    private static String formatPath(Deque<Long> path) {
        return path.stream().map(String::valueOf).collect(Collectors.joining(" → "));
    }

    static boolean isEffectiveOnDate(ErpExtBomDO bom, LocalDate date) {
        if (bom.getEffectiveDate() == null || date.isBefore(bom.getEffectiveDate())) {
            return false;
        }
        return bom.getExpireDate() == null || !date.isAfter(bom.getExpireDate());
    }

}
