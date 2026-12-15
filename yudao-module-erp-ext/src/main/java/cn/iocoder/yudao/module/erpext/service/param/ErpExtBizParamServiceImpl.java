package cn.iocoder.yudao.module.erpext.service.param;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.erpext.controller.admin.param.vo.ErpExtBizParamRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.param.vo.ErpExtBizParamSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.param.ErpExtBizParamDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.param.ErpExtBizParamMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamValueTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BIZ_PARAM_KEY_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BIZ_PARAM_KEY_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BIZ_PARAM_VALUE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BIZ_PARAM_VALUE_REQUIRED;

/**
 * 业务参数 Service 实现类
 */
@Service
@Validated
public class ErpExtBizParamServiceImpl implements ErpExtBizParamService {

    @Resource
    private ErpExtBizParamMapper bizParamMapper;

    @Override
    public String getValue(String paramKey) {
        ErpExtBizParamEnum def = requireDefinition(paramKey);
        return getEffectiveValue(def, bizParamMapper.selectByParamKey(def.getKey()));
    }

    @Override
    public String getString(String paramKey) {
        return getValue(paramKey);
    }

    @Override
    public Integer getInt(String paramKey) {
        ErpExtBizParamEnum def = requireDefinition(paramKey);
        String raw = getEffectiveValue(def, bizParamMapper.selectByParamKey(def.getKey()));
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            throw invalid(def, raw, "必须为整数");
        }
    }

    @Override
    public BigDecimal getDecimal(String paramKey) {
        ErpExtBizParamEnum def = requireDefinition(paramKey);
        String raw = getEffectiveValue(def, bizParamMapper.selectByParamKey(def.getKey()));
        return parseDecimal(def, raw);
    }

    @Override
    public Boolean getBoolean(String paramKey) {
        ErpExtBizParamEnum def = requireDefinition(paramKey);
        String raw = getEffectiveValue(def, bizParamMapper.selectByParamKey(def.getKey()));
        return parseBoolean(def, raw);
    }

    @Override
    public ErpExtBizParamRespVO getParam(String paramKey) {
        ErpExtBizParamEnum def = requireDefinition(paramKey);
        return buildResp(def, bizParamMapper.selectByParamKey(def.getKey()));
    }

    @Override
    public List<ErpExtBizParamRespVO> getParamList(String group, String key) {
        List<ErpExtBizParamDO> rows = bizParamMapper.selectList();
        Map<String, ErpExtBizParamDO> rowMap = new HashMap<>(rows.size());
        for (ErpExtBizParamDO row : rows) {
            rowMap.put(row.getParamKey(), row);
        }
        List<ErpExtBizParamRespVO> result = new ArrayList<>();
        Set<String> registryKeys = new HashSet<>();
        // 1. 注册表参数：与覆盖值合并（过滤条件只影响展示，不影响 handled 判定）
        for (ErpExtBizParamEnum def : ErpExtBizParamEnum.values()) {
            registryKeys.add(def.getKey());
            if (!matches(def.getGroup(), def.getKey(), group, key)) {
                continue;
            }
            result.add(buildResp(def, rowMap.get(def.getKey())));
        }
        // 2. 库中存在但注册表已没有的残留键：原样展示，便于清理
        for (ErpExtBizParamDO row : rows) {
            if (registryKeys.contains(row.getParamKey())) {
                continue;
            }
            if (!matches(row.getParamGroup(), row.getParamKey(), group, key)) {
                continue;
            }
            result.add(buildResp(null, row));
        }
        result.sort(Comparator.comparing(ErpExtBizParamRespVO::getParamGroup, Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(ErpExtBizParamRespVO::getParamKey, Comparator.nullsFirst(Comparator.naturalOrder())));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveParamValue(ErpExtBizParamSaveReqVO reqVO) {
        if (reqVO == null || StrUtil.isBlank(reqVO.getParamKey())) {
            throw exception(BIZ_PARAM_KEY_REQUIRED);
        }
        ErpExtBizParamEnum def = ErpExtBizParamEnum.valueOfKey(reqVO.getParamKey().trim());
        if (def == null) {
            throw exception(BIZ_PARAM_KEY_INVALID, reqVO.getParamKey());
        }
        if (StrUtil.isBlank(reqVO.getParamValue())) {
            throw exception(BIZ_PARAM_VALUE_REQUIRED);
        }
        String raw = reqVO.getParamValue().trim();
        String normalized = parseAndValidateForStore(def, raw);

        ErpExtBizParamDO existing = bizParamMapper.selectByParamKey(def.getKey());
        if (existing == null) {
            try {
                bizParamMapper.insert(ErpExtBizParamDO.builder()
                        .paramKey(def.getKey())
                        .paramName(def.getName())
                        .paramGroup(def.getGroup())
                        .paramValue(normalized)
                        .valueType(def.getValueType().getType())
                        .description(def.getDescription())
                        .build());
                return;
            } catch (DuplicateKeyException e) {
                // 并发首次保存：唯一索引兜底，后提交方转为更新已存在记录
                // RR 隔离级别下普通快照读看不到并发事务刚提交的行，必须用锁定当前读重查
                existing = bizParamMapper.selectByParamKeyForUpdate(def.getKey());
                if (existing == null) {
                    throw e;
                }
            }
        }
        ErpExtBizParamDO update = new ErpExtBizParamDO();
        update.setId(existing.getId());
        update.setParamName(def.getName());
        update.setParamGroup(def.getGroup());
        update.setParamValue(normalized);
        update.setValueType(def.getValueType().getType());
        update.setDescription(def.getDescription());
        bizParamMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteParamValue(String paramKey) {
        if (StrUtil.isBlank(paramKey)) {
            throw exception(BIZ_PARAM_KEY_REQUIRED);
        }
        ErpExtBizParamDO existing = bizParamMapper.selectByParamKey(paramKey.trim());
        if (existing != null) {
            bizParamMapper.deleteById(existing.getId());
        }
    }

    // ========== 内部方法 ==========

    private static ErpExtBizParamEnum requireDefinition(String paramKey) {
        if (StrUtil.isBlank(paramKey)) {
            throw exception(BIZ_PARAM_KEY_REQUIRED);
        }
        ErpExtBizParamEnum def = ErpExtBizParamEnum.valueOfKey(paramKey.trim());
        if (def == null) {
            throw exception(BIZ_PARAM_KEY_INVALID, paramKey);
        }
        return def;
    }

    private static String getEffectiveValue(ErpExtBizParamEnum def, ErpExtBizParamDO row) {
        if (row != null && StrUtil.isNotBlank(row.getParamValue())) {
            return row.getParamValue();
        }
        return def.getDefaultValue();
    }

    private static String parseAndValidateForStore(ErpExtBizParamEnum def, String raw) {
        if (raw.length() > 500) {
            throw invalid(def, raw, "长度不能超过 500");
        }
        ErpExtBizParamValueTypeEnum type = def.getValueType();
        if (type == null) {
            throw invalid(def, raw, "不支持的值类型");
        }
        switch (type) {
            case STRING: {
                String allowed = def.getAllowedValues();
                if (StrUtil.isNotBlank(allowed)) {
                    boolean matched = false;
                    for (String option : allowed.split(",")) {
                        if (option.trim().equals(raw)) {
                            matched = true;
                            break;
                        }
                    }
                    if (!matched) {
                        throw invalid(def, raw, "可选值为 " + allowed);
                    }
                }
                return raw;
            }
            case INTEGER: {
                Integer value;
                try {
                    value = Integer.valueOf(raw);
                } catch (NumberFormatException e) {
                    throw invalid(def, raw, "必须为整数");
                }
                if (value < 0) {
                    throw invalid(def, raw, "不能为负数");
                }
                return String.valueOf(value);
            }
            case DECIMAL: {
                BigDecimal value = parseDecimal(def, raw);
                if (value.compareTo(BigDecimal.ZERO) < 0) {
                    throw invalid(def, raw, "不能为负数");
                }
                return raw;
            }
            case BOOLEAN: {
                String normalized = normalizeBoolean(raw);
                if (normalized == null) {
                    throw invalid(def, raw, "必须为布尔值（true/false/1/0）");
                }
                return normalized;
            }
            default:
                throw invalid(def, raw, "不支持的值类型");
        }
    }

    private static BigDecimal parseDecimal(ErpExtBizParamEnum def, String raw) {
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            throw invalid(def, raw, "必须为数字");
        }
    }

    private static Boolean parseBoolean(ErpExtBizParamEnum def, String raw) {
        String normalized = normalizeBoolean(raw);
        if (normalized == null) {
            throw invalid(def, raw, "必须为布尔值（true/false/1/0）");
        }
        return Boolean.valueOf(normalized);
    }

    private static String normalizeBoolean(String raw) {
        String value = raw.trim();
        if ("true".equalsIgnoreCase(value) || "1".equals(value)) {
            return "true";
        }
        if ("false".equalsIgnoreCase(value) || "0".equals(value)) {
            return "false";
        }
        return null;
    }

    private static boolean matches(String paramGroup, String paramKey, String group, String key) {
        if (StrUtil.isNotBlank(group) && !group.trim().equalsIgnoreCase(paramGroup)) {
            return false;
        }
        if (StrUtil.isNotBlank(key) && (paramKey == null || !StrUtil.containsIgnoreCase(paramKey, key.trim()))) {
            return false;
        }
        return true;
    }

    private static ErpExtBizParamRespVO buildResp(ErpExtBizParamEnum def, ErpExtBizParamDO row) {
        ErpExtBizParamRespVO vo = new ErpExtBizParamRespVO();
        if (def != null) {
            vo.setParamKey(def.getKey());
            vo.setParamName(def.getName());
            vo.setParamGroup(def.getGroup());
            vo.setValueType(def.getValueType().getType());
            vo.setDefaultValue(def.getDefaultValue());
            vo.setDescription(def.getDescription());
            vo.setParamValue(row != null && StrUtil.isNotBlank(row.getParamValue())
                    ? row.getParamValue() : def.getDefaultValue());
            vo.setOverridden(row != null);
        } else {
            vo.setParamKey(row.getParamKey());
            vo.setParamName(row.getParamName());
            vo.setParamGroup(row.getParamGroup());
            vo.setValueType(row.getValueType());
            vo.setParamValue(row.getParamValue());
            vo.setOverridden(true);
            vo.setDescription(row.getDescription());
        }
        if (row != null) {
            vo.setId(row.getId());
            vo.setCreateTime(row.getCreateTime());
            vo.setUpdateTime(row.getUpdateTime());
        }
        return vo;
    }

    private static ServiceException invalid(ErpExtBizParamEnum def, String raw, String reason) {
        return exception(BIZ_PARAM_VALUE_INVALID, def.getKey(), raw, reason);
    }

}
