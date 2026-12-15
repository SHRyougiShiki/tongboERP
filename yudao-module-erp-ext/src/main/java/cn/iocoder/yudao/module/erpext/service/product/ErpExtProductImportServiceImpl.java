package cn.iocoder.yudao.module.erpext.service.product;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpWarehouseDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erp.service.stock.ErpWarehouseService;
import cn.iocoder.yudao.module.erpext.controller.admin.common.vo.ErpExtImportRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductImportExcelVO;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductSaveReqVO;
import cn.iocoder.yudao.module.erpext.enums.ErpExtMaterialTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.IMPORT_DATA_EMPTY;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.IMPORT_ROW_LIMIT_EXCEEDED;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.MAX_IMPORT_ROWS;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.checkDecimalBounds;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.checkLength;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.joinErrors;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.parseBoolean;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.parseDecimal;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.parseInteger;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.rowKey;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.trim;

/**
 * 物料扩展 Excel 导入 Service 实现类
 */
@Service
@Validated
public class ErpExtProductImportServiceImpl implements ErpExtProductImportService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Resource
    private ErpProductService erpProductService;

    @Resource
    private ErpWarehouseService erpWarehouseService;

    @Resource
    private ErpExtProductService productExtService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ErpExtImportRespVO importProductExt(List<ErpExtProductImportExcelVO> list, boolean updateSupport) {
        if (CollUtil.isEmpty(list)) {
            throw exception(IMPORT_DATA_EMPTY);
        }
        if (list.size() > MAX_IMPORT_ROWS) {
            throw exception(IMPORT_ROW_LIMIT_EXCEEDED, MAX_IMPORT_ROWS);
        }

        // 1. 逐行解析（不访问数据库），汇总需要批量查询的条码/仓库名
        List<ParsedRow> rows = new ArrayList<>();
        Set<String> barCodes = new LinkedHashSet<>();
        Set<String> warehouseNames = new LinkedHashSet<>();
        for (int i = 0; i < list.size(); i++) {
            ErpExtProductImportExcelVO vo = list.get(i);
            if (isBlankRow(vo)) {
                continue;
            }
            ParsedRow row = parseRow(vo, i + 2);
            if (StrUtil.isNotBlank(row.barCode)) {
                barCodes.add(row.barCode);
            }
            if (StrUtil.isNotBlank(row.warehouseName)) {
                warehouseNames.add(row.warehouseName);
            }
            rows.add(row);
        }
        if (rows.isEmpty()) {
            throw exception(IMPORT_DATA_EMPTY);
        }

        // 2. 批量解析引用的主数据（产品条码、仓库名称）
        Map<String, List<ErpProductRespVO>> productMap = groupProducts(barCodes);
        Map<String, List<ErpWarehouseDO>> warehouseMap = groupWarehouses(warehouseNames);

        // 3. 逐行完成引用/重复/存在性校验与业务规则校验（只读）
        // MySQL 常用 *_ci 排序规则：条码/仓库名大小写不敏感，Java 侧统一按 trim + lower 归一化匹配
        Map<String, Integer> seenBarCodes = new HashMap<>();
        for (ParsedRow row : rows) {
            if (StrUtil.isNotBlank(row.barCode)) {
                String normalizedBarCode = row.barCode.toLowerCase(Locale.ROOT);
                Integer firstRowNo = seenBarCodes.putIfAbsent(normalizedBarCode, row.rowNo);
                if (firstRowNo != null) {
                    row.errors.add("产品条码[" + row.barCode + "]与第 " + firstRowNo + " 行重复");
                }
                List<ErpProductRespVO> matched = productMap.getOrDefault(normalizedBarCode, Collections.emptyList());
                if (matched.isEmpty()) {
                    row.errors.add("产品条码[" + row.barCode + "]不存在");
                } else if (matched.size() > 1) {
                    row.errors.add("产品条码[" + row.barCode + "]对应多个物料，无法确定");
                } else {
                    row.reqVO.setProductId(matched.get(0).getId());
                }
            }
            if (StrUtil.isNotBlank(row.warehouseName)) {
                List<ErpWarehouseDO> matched = warehouseMap.getOrDefault(
                        row.warehouseName.toLowerCase(Locale.ROOT), Collections.emptyList());
                if (matched.isEmpty()) {
                    row.errors.add("默认仓库名称[" + row.warehouseName + "]不存在");
                } else if (matched.size() > 1) {
                    row.errors.add("默认仓库名称[" + row.warehouseName + "]对应多个仓库，无法确定");
                } else {
                    row.reqVO.setDefaultWarehouseId(matched.get(0).getId());
                }
            }
            if (!row.errors.isEmpty() || row.reqVO.getProductId() == null) {
                continue;
            }
            try {
                boolean exists = productExtService.getProductExt(row.reqVO.getProductId()) != null;
                if (exists && !updateSupport) {
                    row.errors.add("产品条码[" + row.barCode + "]已存在扩展信息（未开启更新）");
                    continue;
                }
                row.create = !exists;
                // 复用保存接口同一套业务校验（含默认税率兜底等）
                productExtService.validateProductExt(row.reqVO);
            } catch (ServiceException ex) {
                row.errors.add(ex.getMessage());
            }
        }

        // 4. 任一错误：不写入任何数据，返回全部逐行错误
        List<ErpExtImportRespVO.RowError> errors = collectErrors(rows);
        if (!errors.isEmpty()) {
            return ErpExtImportRespVO.builder()
                    .valid(false).totalRows(rows.size()).createCount(0).updateCount(0).errors(errors).build();
        }

        // 5. 全部通过：同一事务内保存（出现非预期异常时整体回滚）
        int createCount = 0;
        int updateCount = 0;
        for (ParsedRow row : rows) {
            productExtService.saveProductExt(row.reqVO);
            if (row.create) {
                createCount++;
            } else {
                updateCount++;
            }
        }
        return ErpExtImportRespVO.builder()
                .valid(true).totalRows(rows.size()).createCount(createCount).updateCount(updateCount)
                .errors(new ArrayList<>()).build();
    }

    // ========== 行解析 ==========

    private ParsedRow parseRow(ErpExtProductImportExcelVO vo, int rowNo) {
        ParsedRow row = new ParsedRow();
        row.rowNo = rowNo;
        row.barCode = trim(vo.getBarCode());
        row.warehouseName = trim(vo.getDefaultWarehouseName());
        row.key = rowKey(row.barCode, rowNo);
        if (row.barCode.isEmpty()) {
            row.errors.add("产品条码不能为空");
        }
        ErpExtProductSaveReqVO reqVO = row.reqVO;

        String materialType = trim(vo.getMaterialType());
        if (!materialType.isEmpty()) {
            Integer code = parseMaterialType(materialType);
            if (code == null) {
                row.errors.add("物料属性[" + materialType + "]不合法，可选：自制/采购/委外/虚拟件");
            } else {
                reqVO.setMaterialType(code);
            }
        }

        BigDecimal taxRate = parseDecimal(vo.getTaxRate(), "默认税率", row.errors);
        if (taxRate != null && (taxRate.compareTo(BigDecimal.ZERO) < 0 || taxRate.compareTo(HUNDRED) > 0)) {
            row.errors.add("默认税率必须在 0-100 之间");
        }
        checkDecimalBounds(taxRate, 3, 2, "默认税率", row.errors);
        reqVO.setTaxRate(taxRate);

        BigDecimal safetyStock = parseDecimal(vo.getSafetyStock(), "安全库存下限", row.errors);
        BigDecimal maxStock = parseDecimal(vo.getMaxStock(), "库存上限", row.errors);
        BigDecimal minPurchaseQty = parseDecimal(vo.getMinPurchaseQty(), "最低采购量", row.errors);
        checkDecimalBounds(safetyStock, 18, 6, "安全库存下限", row.errors);
        checkDecimalBounds(maxStock, 18, 6, "库存上限", row.errors);
        checkDecimalBounds(minPurchaseQty, 18, 6, "最低采购量", row.errors);
        if (isNegative(safetyStock) || isNegative(maxStock) || isNegative(minPurchaseQty)) {
            row.errors.add("安全库存/最高库存/最低采购量不能为负数");
        }
        if (safetyStock != null && maxStock != null && safetyStock.compareTo(maxStock) > 0) {
            row.errors.add("安全库存不能大于最高库存");
        }
        reqVO.setSafetyStock(safetyStock);
        reqVO.setMaxStock(maxStock);
        reqVO.setMinPurchaseQty(minPurchaseQty);

        Integer leadTimeDays = parseInteger(vo.getLeadTimeDays(), "采购提前期", row.errors);
        Integer shelfLifeDays = parseInteger(vo.getShelfLifeDays(), "效期天数", row.errors);
        if ((leadTimeDays != null && leadTimeDays < 0) || (shelfLifeDays != null && shelfLifeDays < 0)) {
            row.errors.add("采购提前期/效期天数不能为负数");
        }
        reqVO.setLeadTimeDays(leadTimeDays);
        reqVO.setShelfLifeDays(shelfLifeDays);

        reqVO.setBatchFlag(parseBoolean(vo.getBatchFlag(), "批次管理", row.errors));
        reqVO.setInspectionRequired(parseBoolean(vo.getInspectionRequired(), "来料必检", row.errors));

        String remark = trim(vo.getRemark());
        checkLength(remark, 500, "备注", row.errors);
        reqVO.setRemark(remark.isEmpty() ? null : remark);
        return row;
    }

    private static Integer parseMaterialType(String value) {
        for (ErpExtMaterialTypeEnum e : ErpExtMaterialTypeEnum.values()) {
            if (e.getName().equals(value)) {
                return e.getType();
            }
        }
        // 数字编码（兼容 Excel 数值单元格读出 "1" 或 "1.0"）
        try {
            BigDecimal number = new BigDecimal(value);
            if (number.stripTrailingZeros().scale() <= 0) {
                int code = number.intValueExact();
                ErpExtMaterialTypeEnum e = ErpExtMaterialTypeEnum.valueOf(code);
                return e != null ? e.getType() : null;
            }
        } catch (NumberFormatException | ArithmeticException ignored) {
            // 非数字，按非法值处理
        }
        return null;
    }

    private static boolean isNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) < 0;
    }

    private static boolean isBlankRow(ErpExtProductImportExcelVO vo) {
        return vo == null
                || (StrUtil.isBlank(vo.getBarCode()) && StrUtil.isBlank(vo.getMaterialType())
                && StrUtil.isBlank(vo.getDefaultWarehouseName()) && StrUtil.isBlank(vo.getTaxRate())
                && StrUtil.isBlank(vo.getSafetyStock()) && StrUtil.isBlank(vo.getMaxStock())
                && StrUtil.isBlank(vo.getMinPurchaseQty()) && StrUtil.isBlank(vo.getLeadTimeDays())
                && StrUtil.isBlank(vo.getBatchFlag()) && StrUtil.isBlank(vo.getShelfLifeDays())
                && StrUtil.isBlank(vo.getInspectionRequired()) && StrUtil.isBlank(vo.getRemark()));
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

    private Map<String, List<ErpWarehouseDO>> groupWarehouses(Set<String> names) {
        if (names.isEmpty()) {
            return Collections.emptyMap();
        }
        List<ErpWarehouseDO> warehouses = erpWarehouseService.getWarehouseListByNames(names);
        if (CollUtil.isEmpty(warehouses)) {
            return Collections.emptyMap();
        }
        Map<String, List<ErpWarehouseDO>> map = new HashMap<>();
        for (ErpWarehouseDO warehouse : warehouses) {
            if (warehouse != null && warehouse.getName() != null) {
                map.computeIfAbsent(warehouse.getName().trim().toLowerCase(Locale.ROOT),
                        k -> new ArrayList<>()).add(warehouse);
            }
        }
        return map;
    }

    private static List<ErpExtImportRespVO.RowError> collectErrors(List<ParsedRow> rows) {
        List<ErpExtImportRespVO.RowError> errors = new ArrayList<>();
        for (ParsedRow row : rows) {
            if (!row.errors.isEmpty()) {
                errors.add(new ErpExtImportRespVO.RowError(row.rowNo, row.key, joinErrors(row.errors)));
            }
        }
        return errors;
    }

    private static class ParsedRow {
        private int rowNo;
        private String key;
        private String barCode;
        private String warehouseName;
        private boolean create;
        private final ErpExtProductSaveReqVO reqVO = new ErpExtProductSaveReqVO();
        private final List<String> errors = new ArrayList<>();
    }

}
