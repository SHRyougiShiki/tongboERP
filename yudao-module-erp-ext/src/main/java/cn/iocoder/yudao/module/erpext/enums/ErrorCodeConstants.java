package cn.iocoder.yudao.module.erpext.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * ERP 扩展模块错误码枚举类
 * <p>
 * erpext 系统，使用 1-070-000-000 段（与现有模块 1-001/002/009/030/040/052/060 不冲突）
 */
public interface ErrorCodeConstants {

    // ========== 物料扩展 1-070-001-000 ==========
    ErrorCode PRODUCT_EXT_PRODUCT_REQUIRED = new ErrorCode(1_070_001_000, "物料编号不能为空");
    ErrorCode PRODUCT_EXT_MATERIAL_TYPE_INVALID = new ErrorCode(1_070_001_002, "物料属性不合法");
    ErrorCode PRODUCT_EXT_TAX_RATE_INVALID = new ErrorCode(1_070_001_003, "税率必须在 0-100 之间");
    ErrorCode PRODUCT_EXT_STOCK_INVALID = new ErrorCode(1_070_001_004, "安全库存/最高库存/最低采购量不能为负数");
    ErrorCode PRODUCT_EXT_LEAD_TIME_INVALID = new ErrorCode(1_070_001_005, "采购提前期不能为负数");

    // ========== 库存占用/预留 1-070-002-000 ==========
    ErrorCode STOCK_RESERVE_COUNT_INVALID = new ErrorCode(1_070_002_000, "占用数量必须大于 0");
    ErrorCode STOCK_RESERVE_BIZ_TYPE_INVALID = new ErrorCode(1_070_002_001, "占用业务类型不合法");
    ErrorCode STOCK_RESERVE_NOT_ENOUGH = new ErrorCode(1_070_002_002, "有效占用量不足");
    ErrorCode STOCK_RESERVE_PARAM_REQUIRED = new ErrorCode(1_070_002_003, "物料、仓库、单据编号不能为空");

}
