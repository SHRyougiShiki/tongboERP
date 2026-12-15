package cn.iocoder.yudao.module.erpext.service.bom;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomImportExcelVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.common.vo.ErpExtImportRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomLineDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.bom.ErpExtBomLineMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.bom.ErpExtBomMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBomSupplyTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.IMPORT_DATA_EMPTY;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.IMPORT_ROW_LIMIT_EXCEEDED;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.MAX_IMPORT_ROWS;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.checkDecimalBounds;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.checkLength;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.joinErrors;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.parseDate;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.parseDecimal;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.parseInteger;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.rowKey;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.trim;

/**
 * BOM Excel 导入 Service 实现类
 */
@Service
@Validated
public class ErpExtBomImportServiceImpl implements ErpExtBomImportService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Resource
    private ErpProductService erpProductService;

    @Resource
    private ErpExtBomService bomService;

    @Resource
    private ErpExtBomMapper bomMapper;

    @Resource
    private ErpExtBomLineMapper bomLineMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtImportRespVO importBom(List<ErpExtBomImportExcelVO> list) {
        if (CollUtil.isEmpty(list)) {
            throw exception(IMPORT_DATA_EMPTY);
        }
        if (list.size() > MAX_IMPORT_ROWS) {
            throw exception(IMPORT_ROW_LIMIT_EXCEEDED, MAX_IMPORT_ROWS);
        }

        // 1. 逐行解析（不访问数据库）
        List<ParsedLine> lines = new ArrayList<>();
        Set<String> barCodes = new LinkedHashSet<>();
        for (int i = 0; i < list.size(); i++) {
            ErpExtBomImportExcelVO vo = list.get(i);
            if (isBlankRow(vo)) {
                continue;
            }
            ParsedLine line = parseLine(vo, i + 2);
            if (StrUtil.isNotBlank(line.productBarCode)) {
                barCodes.add(line.productBarCode);
            }
            if (StrUtil.isNotBlank(line.componentBarCode)) {
                barCodes.add(line.componentBarCode);
            }
            lines.add(line);
        }
        if (lines.isEmpty()) {
            throw exception(IMPORT_DATA_EMPTY);
        }

        // 2. 批量解析产品条码
        Map<String, List<ErpProductRespVO>> productMap = groupProducts(barCodes);
        for (ParsedLine line : lines) {
            if (!line.productBarCode.isEmpty()) {
                line.parentProductId = resolveProduct(productMap, line.productBarCode, "产品条码", line);
            }
            if (!line.componentBarCode.isEmpty()) {
                line.componentProductId = resolveProduct(productMap, line.componentBarCode, "子件条码", line);
            }
            if (line.parentProductId != null && line.parentProductId.equals(line.componentProductId)) {
                line.errors.add("子件条码[" + line.componentBarCode + "]不能与产品条码相同");
            }
        }

        // 3. 按 (产品条码, 版本号) 分组，组内顺序即明细顺序
        Map<String, Group> groupMap = new LinkedHashMap<>();
        for (ParsedLine line : lines) {
            if (line.productBarCode.isEmpty() || line.version.isEmpty()) {
                continue; // 缺少分组键，行级错误已记录
            }
            String groupKey = line.productBarCode + "\u0000" + line.version;
            Group group = groupMap.get(groupKey);
            if (group == null) {
                group = new Group();
                group.productBarCode = line.productBarCode;
                group.version = line.version;
                group.first = line;
                groupMap.put(groupKey, group);
            }
            group.lines.add(line);
        }
        List<Group> groups = new ArrayList<>(groupMap.values());

        // 4. 组级预校验（表头一致性、重复子件、版本唯一）
        for (Group group : groups) {
            validateGroup(group);
        }
        // 4.1 文件内跨分组唯一性（版本号按 MySQL *_ci 排序规则大小写不敏感比较）
        Map<String, Group> fileVersionKeys = new HashMap<>();
        for (Group group : groups) {
            if (group.productId == null) {
                continue;
            }
            String key = group.productId + "\u0000" + group.version.toLowerCase(Locale.ROOT);
            if (fileVersionKeys.putIfAbsent(key, group) != null) {
                group.first.errors.add("同一导入文件中产品条码[" + group.productBarCode
                        + "]版本号[" + group.version + "]重复");
            }
        }

        // 5. 循环引用校验：库中已生效 BOM ∪ 本次导入文件中有效期内的组
        CycleContext cycleContext = new CycleContext();
        for (Group group : groups) {
            if (!isGroupValid(group) || group.productId == null) {
                continue;
            }
            List<Long> components = new ArrayList<>(group.lines.size());
            for (ParsedLine line : group.lines) {
                components.add(line.componentProductId);
            }
            cycleContext.fileEdges.computeIfAbsent(group.productId, k -> new ArrayList<>())
                    .add(new FileEdge(group.effectiveDate, group.expireDate, components));
        }
        for (Group group : groups) {
            if (!isGroupValid(group)) {
                continue;
            }
            checkCycle(group, cycleContext);
        }

        // 6. 任一错误：不写入任何数据，返回全部逐行错误
        List<ErpExtImportRespVO.RowError> errors = collectErrors(lines);
        if (!errors.isEmpty()) {
            return ErpExtImportRespVO.builder()
                    .valid(false).totalRows(lines.size()).createCount(0).updateCount(0).errors(errors).build();
        }

        // 7. 全部通过：同一事务内逐组保存为草稿（出现非预期异常时整体回滚）
        int createCount = 0;
        for (Group group : groups) {
            ErpExtBomSaveReqVO reqVO = new ErpExtBomSaveReqVO();
            reqVO.setProductId(group.productId);
            reqVO.setVersion(group.version);
            reqVO.setEffectiveDate(group.effectiveDate);
            reqVO.setExpireDate(group.expireDate);
            reqVO.setRemark(group.bomRemark());
            List<ErpExtBomSaveReqVO.Line> saveLines = new ArrayList<>(group.lines.size());
            for (ParsedLine line : group.lines) {
                ErpExtBomSaveReqVO.Line saveLine = new ErpExtBomSaveReqVO.Line();
                saveLine.setComponentProductId(line.componentProductId);
                saveLine.setQuantity(line.quantity);
                saveLine.setLossRate(line.lossRate);
                saveLine.setSupplyType(line.supplyType);
                saveLine.setProcessNo(line.processNo);
                saveLine.setRemark(line.lineRemark);
                saveLines.add(saveLine);
            }
            reqVO.setLines(saveLines);
            bomService.saveBom(reqVO);
            createCount++;
        }
        return ErpExtImportRespVO.builder()
                .valid(true).totalRows(lines.size()).createCount(createCount).updateCount(0)
                .errors(new ArrayList<>()).build();
    }

    // ========== 行解析 ==========

    private ParsedLine parseLine(ErpExtBomImportExcelVO vo, int rowNo) {
        ParsedLine line = new ParsedLine();
        line.rowNo = rowNo;
        line.productBarCode = trim(vo.getBarCode());
        line.version = trim(vo.getVersion());
        line.effectiveRaw = trim(vo.getEffectiveDate());
        line.expireRaw = trim(vo.getExpireDate());
        line.bomRemarkRaw = trim(vo.getBomRemark());
        line.componentBarCode = trim(vo.getComponentBarCode());
        line.lineRemark = trim(vo.getLineRemark());
        String preferredKey = line.productBarCode.isEmpty() ? ""
                : (line.version.isEmpty() ? line.productBarCode : line.productBarCode + "/" + line.version);
        line.key = rowKey(preferredKey, rowNo);

        if (line.productBarCode.isEmpty()) {
            line.errors.add("产品条码不能为空");
        }
        if (line.version.isEmpty()) {
            line.errors.add("版本号不能为空");
        } else if (line.version.length() > 32) {
            line.errors.add("版本号长度不能超过 32 个字符");
        }
        line.effectiveDate = parseDate(line.effectiveRaw, "生效日期", line.errors);
        line.expireDate = parseDate(line.expireRaw, "失效日期", line.errors);
        checkLength(line.bomRemarkRaw, 500, "BOM备注", line.errors);

        if (line.componentBarCode.isEmpty()) {
            line.errors.add("子件条码不能为空");
        }
        String quantityRaw = trim(vo.getQuantity());
        if (quantityRaw.isEmpty()) {
            line.errors.add("单位用量不能为空");
        } else {
            line.quantity = parseDecimal(quantityRaw, "单位用量", line.errors);
            if (line.quantity != null && line.quantity.compareTo(BigDecimal.ZERO) <= 0) {
                line.errors.add("单位用量必须大于 0");
            }
            checkDecimalBounds(line.quantity, 18, 6, "单位用量", line.errors);
        }
        String lossRaw = trim(vo.getLossRate());
        if (lossRaw.isEmpty()) {
            line.lossRate = BigDecimal.ZERO;
        } else {
            BigDecimal lossRate = parseDecimal(lossRaw, "损耗率", line.errors);
            if (lossRate != null && (lossRate.compareTo(BigDecimal.ZERO) < 0 || lossRate.compareTo(HUNDRED) > 0)) {
                line.errors.add("损耗率必须在 0-100 之间");
            }
            checkDecimalBounds(lossRate, 5, 4, "损耗率", line.errors);
            line.lossRate = lossRate != null ? lossRate : BigDecimal.ZERO;
        }
        String supplyRaw = trim(vo.getSupplyType());
        if (supplyRaw.isEmpty()) {
            line.errors.add("供应类型不能为空（自制/采购/委外）");
        } else {
            line.supplyType = parseSupplyType(supplyRaw);
            if (line.supplyType == null) {
                line.errors.add("供应类型[" + supplyRaw + "]不合法，可选：自制/采购/委外");
            }
        }
        line.processNo = parseInteger(vo.getProcessNo(), "工序号", line.errors);
        if (line.processNo != null && line.processNo <= 0) {
            line.errors.add("工序号必须大于 0");
        }
        checkLength(line.lineRemark, 500, "明细备注", line.errors);
        line.lineRemark = line.lineRemark.isEmpty() ? null : line.lineRemark;
        return line;
    }

    private static Integer parseSupplyType(String value) {
        for (ErpExtBomSupplyTypeEnum e : ErpExtBomSupplyTypeEnum.values()) {
            if (e.getName().equals(value)) {
                return e.getType();
            }
        }
        try {
            BigDecimal number = new BigDecimal(value);
            if (number.stripTrailingZeros().scale() <= 0) {
                ErpExtBomSupplyTypeEnum e = ErpExtBomSupplyTypeEnum.valueOf(number.intValueExact());
                return e != null ? e.getType() : null;
            }
        } catch (NumberFormatException | ArithmeticException ignored) {
            // 非数字，按非法值处理
        }
        return null;
    }

    private static boolean isBlankRow(ErpExtBomImportExcelVO vo) {
        return vo == null
                || (StrUtil.isBlank(vo.getBarCode()) && StrUtil.isBlank(vo.getVersion())
                && StrUtil.isBlank(vo.getEffectiveDate()) && StrUtil.isBlank(vo.getExpireDate())
                && StrUtil.isBlank(vo.getBomRemark()) && StrUtil.isBlank(vo.getComponentBarCode())
                && StrUtil.isBlank(vo.getQuantity()) && StrUtil.isBlank(vo.getLossRate())
                && StrUtil.isBlank(vo.getSupplyType()) && StrUtil.isBlank(vo.getProcessNo())
                && StrUtil.isBlank(vo.getLineRemark()));
    }

    // ========== 引用解析 ==========

    private Map<String, List<ErpProductRespVO>> groupProducts(Set<String> barCodes) {
        if (barCodes.isEmpty()) {
            return Collections.emptyMap();
        }
        List<ErpProductRespVO> products = erpProductService.getProductVOListByBarCodes(barCodes);
        if (CollUtil.isEmpty(products)) {
            return Collections.emptyMap();
        }
        Map<String, List<ErpProductRespVO>> map = new HashMap<>();
        for (ErpProductRespVO product : products) {
            if (product != null && product.getBarCode() != null) {
                map.computeIfAbsent(product.getBarCode().trim().toLowerCase(Locale.ROOT),
                        k -> new ArrayList<>()).add(product);
            }
        }
        return map;
    }

    private static Long resolveProduct(Map<String, List<ErpProductRespVO>> productMap,
                                       String barCode, String label, ParsedLine line) {
        List<ErpProductRespVO> matched = productMap.getOrDefault(
                barCode.toLowerCase(Locale.ROOT), Collections.emptyList());
        if (matched.isEmpty()) {
            line.errors.add(label + "[" + barCode + "]不存在");
            return null;
        }
        if (matched.size() > 1) {
            line.errors.add(label + "[" + barCode + "]对应多个物料，无法确定");
            return null;
        }
        return matched.get(0).getId();
    }

    // ========== 组级校验 ==========

    private void validateGroup(Group group) {
        ParsedLine first = group.first;
        group.productId = first.parentProductId;
        group.effectiveDate = first.effectiveDate;
        group.expireDate = first.expireDate;

        // 生效日期必填（首行留空时报错；格式错误在行解析阶段已记录）
        if (first.effectiveRaw.isEmpty()) {
            first.errors.add("生效日期不能为空");
        }
        // 后续行的表头字段：留空继承首行，填写则必须与首行一致
        for (int i = 1; i < group.lines.size(); i++) {
            ParsedLine line = group.lines.get(i);
            if (!line.effectiveRaw.isEmpty() && line.effectiveDate != null
                    && !line.effectiveDate.equals(first.effectiveDate)) {
                line.errors.add("生效日期与同组首行不一致");
            }
            if (!line.expireRaw.isEmpty() && line.expireDate != null
                    && !Objects.equals(line.expireDate, first.expireDate)) {
                line.errors.add("失效日期与同组首行不一致");
            }
            if (!line.bomRemarkRaw.isEmpty() && !line.bomRemarkRaw.equals(first.bomRemarkRaw)) {
                line.errors.add("BOM备注与同组首行不一致");
            }
        }
        // 日期范围
        if (first.effectiveDate != null && first.expireDate != null
                && !first.expireDate.isAfter(first.effectiveDate)) {
            first.errors.add("失效日期必须晚于生效日期");
        }
        // 同一 BOM 内子件不重复
        Set<Long> seenComponents = new HashSet<>();
        for (ParsedLine line : group.lines) {
            if (line.componentProductId == null) {
                continue;
            }
            if (!seenComponents.add(line.componentProductId)) {
                line.errors.add("子件条码[" + line.componentBarCode + "]在 BOM 内重复");
            }
        }
        // 版本唯一（与库中已有 BOM 比较）
        if (group.productId != null && bomMapper.selectByProductIdAndVersion(group.productId, group.version) != null) {
            first.errors.add("同一产品已存在相同版本号的 BOM（版本号：" + group.version + "）");
        }
    }

    private static boolean isGroupValid(Group group) {
        for (ParsedLine line : group.lines) {
            if (!line.errors.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // ========== 循环引用校验 ==========

    private void checkCycle(Group group, CycleContext context) {
        Long root = group.productId;
        LocalDate refDate = group.effectiveDate;
        if (root == null || refDate == null) {
            return;
        }
        Deque<Long> path = new ArrayDeque<>();
        path.addLast(root);
        Set<Long> failed = new HashSet<>();
        for (ParsedLine line : group.lines) {
            Long child = line.componentProductId;
            if (child == null || child.equals(root) || failed.contains(child)) {
                continue;
            }
            path.addLast(child);
            if (dfsCycle(child, root, refDate, path, failed, context)) {
                group.first.errors.add("BOM 存在循环引用：" + formatPath(path));
                return;
            }
            path.removeLast();
        }
    }

    private boolean dfsCycle(Long current, Long root, LocalDate refDate,
                             Deque<Long> path, Set<Long> failed, CycleContext context) {
        for (Long child : context.getComponents(current, refDate)) {
            if (child.equals(root)) {
                path.addLast(child);
                return true;
            }
            if (!failed.add(child)) {
                continue;
            }
            path.addLast(child);
            if (dfsCycle(child, root, refDate, path, failed, context)) {
                return true;
            }
            path.removeLast();
        }
        return false;
    }

    private static String formatPath(Deque<Long> path) {
        return path.stream().map(String::valueOf).collect(Collectors.joining(" → "));
    }

    private static boolean isEffectiveOnDate(LocalDate effectiveDate, LocalDate expireDate, LocalDate date) {
        if (effectiveDate == null || date.isBefore(effectiveDate)) {
            return false;
        }
        return expireDate == null || !date.isAfter(expireDate);
    }

    private static List<ErpExtImportRespVO.RowError> collectErrors(List<ParsedLine> lines) {
        List<ErpExtImportRespVO.RowError> errors = new ArrayList<>();
        for (ParsedLine line : lines) {
            if (!line.errors.isEmpty()) {
                errors.add(new ErpExtImportRespVO.RowError(line.rowNo, line.key, joinErrors(line.errors)));
            }
        }
        return errors;
    }

    // ========== 内部结构 ==========

    private static class ParsedLine {
        private int rowNo;
        private String key;
        private final List<String> errors = new ArrayList<>();
        private String productBarCode;
        private String version;
        private String effectiveRaw;
        private LocalDate effectiveDate;
        private String expireRaw;
        private LocalDate expireDate;
        private String bomRemarkRaw;
        private String componentBarCode;
        private BigDecimal quantity;
        private BigDecimal lossRate;
        private Integer supplyType;
        private Integer processNo;
        private String lineRemark;
        private Long parentProductId;
        private Long componentProductId;
    }

    private static class Group {
        private String productBarCode;
        private String version;
        private Long productId;
        private LocalDate effectiveDate;
        private LocalDate expireDate;
        private ParsedLine first;
        private final List<ParsedLine> lines = new ArrayList<>();

        private String bomRemark() {
            return first.bomRemarkRaw.isEmpty() ? null : first.bomRemarkRaw;
        }
    }

    private static class FileEdge {
        private final LocalDate effectiveDate;
        private final LocalDate expireDate;
        private final List<Long> components;

        private FileEdge(LocalDate effectiveDate, LocalDate expireDate, List<Long> components) {
            this.effectiveDate = effectiveDate;
            this.expireDate = expireDate;
            this.components = components;
        }
    }

    /** 单次导入内的循环校验上下文：缓存库中生效 BOM 与文件内分组边 */
    private class CycleContext {
        private final Map<Long, List<FileEdge>> fileEdges = new HashMap<>();
        private final Map<Long, List<ErpExtBomDO>> activeBomCache = new HashMap<>();
        private final Map<Long, List<ErpExtBomLineDO>> bomLinesCache = new HashMap<>();

        private List<Long> getComponents(Long productId, LocalDate refDate) {
            List<Long> result = new ArrayList<>();
            // 库中已生效 BOM（日期有效的版本取并集，保守判定）
            for (ErpExtBomDO bom : activeBomCache.computeIfAbsent(productId, id -> {
                List<ErpExtBomDO> list = bomMapper.selectActiveListByProductId(id);
                return list != null ? list : Collections.emptyList();
            })) {
                if (!isEffectiveOnDate(bom.getEffectiveDate(), bom.getExpireDate(), refDate)) {
                    continue;
                }
                for (ErpExtBomLineDO line : bomLinesCache.computeIfAbsent(bom.getId(), id -> {
                    List<ErpExtBomLineDO> list = bomLineMapper.selectListByBomId(id);
                    return list != null ? list : Collections.emptyList();
                })) {
                    result.add(line.getComponentProductId());
                }
            }
            // 本次导入文件中有效期内的组（导入后均为草稿，但应按同一批 BOM 集合做循环校验）
            List<FileEdge> edges = fileEdges.get(productId);
            if (edges != null) {
                for (FileEdge edge : edges) {
                    if (isEffectiveOnDate(edge.effectiveDate, edge.expireDate, refDate)) {
                        result.addAll(edge.components);
                    }
                }
            }
            return result;
        }
    }

}
