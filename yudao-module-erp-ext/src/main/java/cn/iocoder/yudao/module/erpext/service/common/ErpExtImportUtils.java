package cn.iocoder.yudao.module.erpext.service.common;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

/**
 * Excel 导入通用工具：单元格统一按 String 读取，由这里解析并给出逐行错误
 *
 * <p>不直接把数字/日期列声明为目标类型，是为了避免单个单元格格式错误在 Fesod 读取阶段
 * 直接抛异常导致整份文件失败，无法返回逐行错误报告。
 */
public final class ErpExtImportUtils {

    /** 单次导入最大数据行数 */
    public static final int MAX_IMPORT_ROWS = 2000;

    // STRICT 模式 + uuuu：避免 SMART 模式把 2026-02-30 静默纠正为 2026-02-28
    private static final DateTimeFormatter DATE_ISO = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_SLASH = DateTimeFormatter.ofPattern("uuuu/M/d")
            .withResolverStyle(ResolverStyle.STRICT);

    private ErpExtImportUtils() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static String rowKey(String preferred, int rowNo) {
        return StrUtil.isNotBlank(preferred) ? preferred.trim() : "第" + rowNo + "行";
    }

    public static BigDecimal parseDecimal(String raw, String fieldName, List<String> errors) {
        String value = trim(raw);
        if (value.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            errors.add(fieldName + "[" + value + "]不是有效数字");
            return null;
        }
    }

    public static Integer parseInteger(String raw, String fieldName, List<String> errors) {
        String value = trim(raw);
        if (value.isEmpty()) {
            return null;
        }
        try {
            BigDecimal decimal = new BigDecimal(value);
            if (decimal.stripTrailingZeros().scale() > 0) {
                errors.add(fieldName + "[" + value + "]必须是整数");
                return null;
            }
            return decimal.intValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            errors.add(fieldName + "[" + value + "]不是有效整数");
            return null;
        }
    }

    public static Boolean parseBoolean(String raw, String fieldName, List<String> errors) {
        String value = trim(raw);
        if (value.isEmpty()) {
            return null;
        }
        String lower = value.toLowerCase();
        if ("是".equals(value) || "true".equals(lower) || "1".equals(value) || "y".equals(lower) || "yes".equals(lower)) {
            return Boolean.TRUE;
        }
        if ("否".equals(value) || "false".equals(lower) || "0".equals(value) || "n".equals(lower) || "no".equals(lower)) {
            return Boolean.FALSE;
        }
        errors.add(fieldName + "[" + value + "]不合法，请填写是/否");
        return null;
    }

    public static LocalDate parseDate(String raw, String fieldName, List<String> errors) {
        String value = trim(raw);
        if (value.isEmpty()) {
            return null;
        }
        for (DateTimeFormatter formatter : new DateTimeFormatter[]{DATE_ISO, DATE_SLASH}) {
            try {
                return LocalDate.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
                // 尝试下一种格式
            }
        }
        errors.add(fieldName + "[" + value + "]日期格式不正确，请使用 yyyy-MM-dd");
        return null;
    }

    public static void checkLength(String raw, int maxLength, String fieldName, List<String> errors) {
        String value = trim(raw);
        if (value.length() > maxLength) {
            errors.add(fieldName + "长度不能超过 " + maxLength + " 个字符");
        }
    }

    /** 校验数值列与 DDL 精度一致（整数位 + 小数位），避免落库阶段超范围导致整批 500 */
    public static void checkDecimalBounds(BigDecimal value, int maxIntegerDigits, int maxScale,
                                          String fieldName, List<String> errors) {
        if (value == null) {
            return;
        }
        BigDecimal normalized = value.stripTrailingZeros();
        int scale = Math.max(normalized.scale(), 0);
        int integerDigits = normalized.precision() - normalized.scale();
        if (integerDigits > maxIntegerDigits || scale > maxScale) {
            errors.add(fieldName + "超出范围（最多 " + maxIntegerDigits + " 位整数、" + maxScale + " 位小数）");
        }
    }

    public static String joinErrors(List<String> errors) {
        return String.join("；", errors);
    }

    /** 服务层校验异常转成行错误消息 */
    public static String messageOf(ServiceException ex) {
        return ex.getMessage();
    }

}
