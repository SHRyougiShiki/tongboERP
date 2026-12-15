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
    ErrorCode PRODUCT_EXT_PRODUCT_NOT_EXISTS = new ErrorCode(1_070_001_001, "物料不存在");
    ErrorCode PRODUCT_EXT_MATERIAL_TYPE_INVALID = new ErrorCode(1_070_001_002, "物料属性不合法");
    ErrorCode PRODUCT_EXT_TAX_RATE_INVALID = new ErrorCode(1_070_001_003, "税率必须在 0-100 之间");
    ErrorCode PRODUCT_EXT_STOCK_INVALID = new ErrorCode(1_070_001_004, "安全库存/最高库存/最低采购量不能为负数");
    ErrorCode PRODUCT_EXT_LEAD_TIME_INVALID = new ErrorCode(1_070_001_005, "采购提前期/效期天数不能为负数");
    ErrorCode PRODUCT_EXT_STOCK_RANGE_INVALID = new ErrorCode(1_070_001_006, "安全库存不能大于最高库存");
    ErrorCode PRODUCT_EXT_REMARK_TOO_LONG = new ErrorCode(1_070_001_007, "备注长度不能超过 500 个字符");
    ErrorCode PRODUCT_EXT_NUMBER_OUT_OF_RANGE = new ErrorCode(1_070_001_008, "数值超出允许范围（安全库存/最高库存/最低采购量最多 18 位整数、6 位小数；税率最多 3 位整数、2 位小数）");

    // ========== 库存占用/预留 1-070-002-000 ==========
    ErrorCode STOCK_RESERVE_COUNT_INVALID = new ErrorCode(1_070_002_000, "占用数量必须大于 0");
    ErrorCode STOCK_RESERVE_BIZ_TYPE_INVALID = new ErrorCode(1_070_002_001, "占用业务类型不合法");
    ErrorCode STOCK_RESERVE_NOT_ENOUGH = new ErrorCode(1_070_002_002, "有效占用量不足");
    ErrorCode STOCK_RESERVE_PARAM_REQUIRED = new ErrorCode(1_070_002_003, "物料、仓库、单据编号不能为空");
    ErrorCode STOCK_RESERVE_BIZ_NO_TOO_LONG = new ErrorCode(1_070_002_004, "单据编号长度不能超过 64 个字符");

    // ========== 业务参数 1-070-003-000 ==========
    ErrorCode BIZ_PARAM_KEY_INVALID = new ErrorCode(1_070_003_000, "业务参数[{}]不存在");
    ErrorCode BIZ_PARAM_VALUE_REQUIRED = new ErrorCode(1_070_003_001, "参数值不能为空");
    ErrorCode BIZ_PARAM_VALUE_INVALID = new ErrorCode(1_070_003_002, "业务参数[{}]的值[{}]不合法：{}");
    ErrorCode BIZ_PARAM_KEY_REQUIRED = new ErrorCode(1_070_003_003, "参数键不能为空");

    // ========== BOM 1-070-004-000 ==========
    ErrorCode BOM_PRODUCT_REQUIRED = new ErrorCode(1_070_004_000, "BOM 产品不能为空");
    ErrorCode BOM_PRODUCT_NOT_EXISTS = new ErrorCode(1_070_004_001, "BOM 产品不存在");
    ErrorCode BOM_VERSION_REQUIRED = new ErrorCode(1_070_004_002, "BOM 版本号不能为空");
    ErrorCode BOM_VERSION_DUPLICATE = new ErrorCode(1_070_004_003, "同一产品已存在相同版本号的 BOM");
    ErrorCode BOM_EFFECTIVE_DATE_REQUIRED = new ErrorCode(1_070_004_004, "生效日期不能为空");
    ErrorCode BOM_EXPIRE_DATE_INVALID = new ErrorCode(1_070_004_005, "失效日期必须晚于生效日期");
    ErrorCode BOM_LINE_EMPTY = new ErrorCode(1_070_004_006, "BOM 明细不能为空");
    ErrorCode BOM_COMPONENT_REQUIRED = new ErrorCode(1_070_004_007, "子件物料不能为空");
    ErrorCode BOM_COMPONENT_SELF = new ErrorCode(1_070_004_008, "子件不能与父件相同");
    ErrorCode BOM_COMPONENT_DUPLICATE = new ErrorCode(1_070_004_009, "同一 BOM 中子件[{}]重复");
    ErrorCode BOM_QUANTITY_INVALID = new ErrorCode(1_070_004_010, "子件单位用量必须大于 0");
    ErrorCode BOM_LOSS_RATE_INVALID = new ErrorCode(1_070_004_011, "损耗率必须在 0-100 之间");
    ErrorCode BOM_SUPPLY_TYPE_INVALID = new ErrorCode(1_070_004_012, "供应类型不合法");
    ErrorCode BOM_PROCESS_NO_INVALID = new ErrorCode(1_070_004_013, "工序号必须大于 0");
    ErrorCode BOM_NOT_EXISTS = new ErrorCode(1_070_004_014, "BOM 不存在");
    ErrorCode BOM_STATUS_INVALID = new ErrorCode(1_070_004_015, "BOM 当前状态不允许该操作");
    ErrorCode BOM_CYCLE = new ErrorCode(1_070_004_016, "BOM 存在循环引用：{}");
    ErrorCode BOM_COMPONENT_NOT_EXISTS = new ErrorCode(1_070_004_017, "子件物料[{}]不存在");
    ErrorCode BOM_APPROVAL_REQUIRED = new ErrorCode(1_070_004_018, "BOM 生效需审批，请通过审批流提交");
    ErrorCode BOM_NOT_ACTIVE = new ErrorCode(1_070_004_019, "BOM 未生效或不在有效期内");
    ErrorCode BOM_EXPAND_DEPTH_EXCEEDED = new ErrorCode(1_070_004_020, "BOM 展开层级超过最大限制({})");
    ErrorCode BOM_EXPAND_QUANTITY_INVALID = new ErrorCode(1_070_004_021, "展开数量必须大于 0");
    ErrorCode BOM_EXPAND_TOO_LARGE = new ErrorCode(1_070_004_022, "BOM 展开节点数超过限制({})");
    ErrorCode BOM_VERSION_TOO_LONG = new ErrorCode(1_070_004_023, "BOM 版本号长度不能超过 32 个字符");
    ErrorCode BOM_REMARK_TOO_LONG = new ErrorCode(1_070_004_024, "BOM 备注长度不能超过 500 个字符");
    ErrorCode BOM_QUANTITY_OUT_OF_RANGE = new ErrorCode(1_070_004_025, "单位用量超出范围（最多 18 位整数、6 位小数）");

    // ========== 工艺路线 1-070-005-000 ==========
    ErrorCode ROUTING_PRODUCT_REQUIRED = new ErrorCode(1_070_005_000, "工艺路线产品不能为空");
    ErrorCode ROUTING_PRODUCT_NOT_EXISTS = new ErrorCode(1_070_005_001, "工艺路线产品不存在");
    ErrorCode ROUTING_VERSION_REQUIRED = new ErrorCode(1_070_005_002, "工艺路线版本号不能为空");
    ErrorCode ROUTING_VERSION_DUPLICATE = new ErrorCode(1_070_005_003, "同一产品已存在相同版本号的工艺路线");
    ErrorCode ROUTING_EFFECTIVE_DATE_REQUIRED = new ErrorCode(1_070_005_004, "生效日期不能为空");
    ErrorCode ROUTING_EXPIRE_DATE_INVALID = new ErrorCode(1_070_005_005, "失效日期必须晚于生效日期");
    ErrorCode ROUTING_STEP_EMPTY = new ErrorCode(1_070_005_006, "工艺路线工序不能为空");
    ErrorCode ROUTING_STEP_NO_INVALID = new ErrorCode(1_070_005_007, "工序号必须大于 0");
    ErrorCode ROUTING_STEP_NO_DUPLICATE = new ErrorCode(1_070_005_008, "工序号[{}]重复");
    ErrorCode ROUTING_STEP_NAME_REQUIRED = new ErrorCode(1_070_005_009, "工序名称不能为空");
    ErrorCode ROUTING_WORK_CENTER_REQUIRED = new ErrorCode(1_070_005_010, "工作中心不能为空");
    ErrorCode ROUTING_WORK_CENTER_NOT_EXISTS = new ErrorCode(1_070_005_011, "工作中心[{}]不存在或已停用");
    ErrorCode ROUTING_STANDARD_HOURS_INVALID = new ErrorCode(1_070_005_012, "标准工时不能为负数");
    ErrorCode ROUTING_NOT_EXISTS = new ErrorCode(1_070_005_013, "工艺路线不存在");
    ErrorCode ROUTING_STATUS_INVALID = new ErrorCode(1_070_005_014, "工艺路线当前状态不允许该操作");
    ErrorCode ROUTING_VERSION_TOO_LONG = new ErrorCode(1_070_005_015, "工艺路线版本号长度不能超过 32 个字符");
    ErrorCode ROUTING_STEP_NAME_TOO_LONG = new ErrorCode(1_070_005_016, "工序名称长度不能超过 100 个字符");
    ErrorCode ROUTING_REMARK_TOO_LONG = new ErrorCode(1_070_005_017, "工艺路线备注长度不能超过 500 个字符");

    // ========== 工作中心 1-070-006-000 ==========
    ErrorCode WORK_CENTER_CODE_REQUIRED = new ErrorCode(1_070_006_000, "工作中心编码不能为空");
    ErrorCode WORK_CENTER_CODE_DUPLICATE = new ErrorCode(1_070_006_001, "工作中心编码[{}]已存在");
    ErrorCode WORK_CENTER_NAME_REQUIRED = new ErrorCode(1_070_006_002, "工作中心名称不能为空");
    ErrorCode WORK_CENTER_NOT_EXISTS = new ErrorCode(1_070_006_003, "工作中心不存在");
    ErrorCode WORK_CENTER_IN_USE = new ErrorCode(1_070_006_004, "工作中心已被工艺路线引用，不能删除");
    ErrorCode WORK_CENTER_STATUS_INVALID = new ErrorCode(1_070_006_005, "工作中心状态不合法");
    ErrorCode WORK_CENTER_CODE_TOO_LONG = new ErrorCode(1_070_006_006, "工作中心编码长度不能超过 64 个字符");
    ErrorCode WORK_CENTER_NAME_TOO_LONG = new ErrorCode(1_070_006_007, "工作中心名称长度不能超过 100 个字符");
    ErrorCode WORK_CENTER_REMARK_TOO_LONG = new ErrorCode(1_070_006_008, "工作中心备注长度不能超过 500 个字符");

    // ========== Excel 导入 1-070-007-000 ==========
    ErrorCode IMPORT_DATA_EMPTY = new ErrorCode(1_070_007_000, "导入数据不能为空");
    ErrorCode IMPORT_ROW_LIMIT_EXCEEDED = new ErrorCode(1_070_007_001, "单次导入行数不能超过 {} 行");

    // ========== 单据审批编排 1-070-008-000 ==========
    ErrorCode APPROVAL_SALE_ORDER_NOT_EXISTS = new ErrorCode(1_070_008_000, "销售订单不存在");
    ErrorCode APPROVAL_PURCHASE_ORDER_NOT_EXISTS = new ErrorCode(1_070_008_001, "采购订单不存在");
    ErrorCode APPROVAL_ORDER_STATUS_INVALID = new ErrorCode(1_070_008_002, "单据当前状态不允许提交审批");
    ErrorCode APPROVAL_PENDING_EXISTS = new ErrorCode(1_070_008_003, "单据已存在待审批记录，请勿重复提交");
    ErrorCode APPROVAL_NOT_PENDING = new ErrorCode(1_070_008_004, "单据当前没有待审批记录");
    ErrorCode APPROVAL_SELF_FORBIDDEN = new ErrorCode(1_070_008_005, "提交人不能审批本人提交的单据");
    ErrorCode APPROVAL_NOT_SUBMITTER = new ErrorCode(1_070_008_006, "只有提交人可以撤回审批");
    ErrorCode APPROVAL_OPERATOR_REQUIRED = new ErrorCode(1_070_008_007, "操作人不能为空");
    ErrorCode APPROVAL_REJECT_REASON_TOO_LONG = new ErrorCode(1_070_008_008, "审批意见长度不能超过 500 个字符");
    ErrorCode APPROVAL_BIZ_TYPE_INVALID = new ErrorCode(1_070_008_009, "审批业务类型不合法");
    ErrorCode SALE_OUT_NOT_EXISTS = new ErrorCode(1_070_008_020, "销售出库单不存在");
    ErrorCode SALE_OUT_STATUS_INVALID = new ErrorCode(1_070_008_021, "销售出库单当前状态不允许审核");
    ErrorCode SALE_OUT_SELF_APPROVE_FORBIDDEN = new ErrorCode(1_070_008_022, "不能审核本人创建的单据");
    ErrorCode SALE_OUT_UNAPPROVE_RECEIPT_EXISTS = new ErrorCode(1_070_008_023, "销售出库单已收款，不能反审核");

    // ========== 销售订单扩展 / 跟踪 / 变更 1-070-009-000 ==========
    ErrorCode SALE_ORDER_EXT_ORDER_NOT_EXISTS = new ErrorCode(1_070_009_000, "销售订单不存在");
    ErrorCode SALE_ORDER_EXT_ITEM_NOT_IN_ORDER = new ErrorCode(1_070_009_001, "订单项[{}]不属于该销售订单");
    ErrorCode SALE_ORDER_EXT_ITEM_DUPLICATE = new ErrorCode(1_070_009_002, "订单项[{}]重复");
    ErrorCode SALE_ORDER_EXT_WAREHOUSE_NOT_EXISTS = new ErrorCode(1_070_009_003, "仓库[{}]不存在");
    ErrorCode SALE_ORDER_EXT_BOM_NOT_EXISTS = new ErrorCode(1_070_009_004, "BOM[{}]不存在");
    ErrorCode SALE_ORDER_EXT_PROJECT_NO_TOO_LONG = new ErrorCode(1_070_009_005, "项目号长度不能超过 64 个字符");
    ErrorCode SALE_ORDER_EXT_REMARK_TOO_LONG = new ErrorCode(1_070_009_006, "备注长度不能超过 500 个字符");
    ErrorCode SALE_ORDER_EXT_STATUS_INVALID = new ErrorCode(1_070_009_007, "销售订单当前状态不允许该操作");
    ErrorCode SALE_ORDER_EXT_REASON_TOO_LONG = new ErrorCode(1_070_009_008, "关闭/取消原因长度不能超过 500 个字符");
    ErrorCode SALE_ORDER_EXT_CANCEL_HAS_EXECUTION = new ErrorCode(1_070_009_009, "销售订单已有出库或退货记录，不能取消（可关闭未执行部分）");
    ErrorCode SALE_ORDER_EXT_CHANGE_REASON_REQUIRED = new ErrorCode(1_070_009_010, "变更原因不能为空");
    ErrorCode SALE_ORDER_EXT_CHANGE_REASON_TOO_LONG = new ErrorCode(1_070_009_011, "变更原因长度不能超过 500 个字符");
    ErrorCode SALE_ORDER_EXT_CHANGE_ITEM_EMPTY = new ErrorCode(1_070_009_012, "变更后订单明细不能为空");
    ErrorCode SALE_ORDER_EXT_CHANGE_BELOW_SHIPPED = new ErrorCode(1_070_009_013, "订单项[{}]数量不能低于已出库净数量[{}]");
    ErrorCode SALE_ORDER_EXT_CHANGE_SHIPPED_ITEM_CHANGED = new ErrorCode(1_070_009_014, "已出库订单项[{}]不能更换产品或删除");
    ErrorCode SALE_ORDER_EXT_CLOSED_OR_CANCELLED = new ErrorCode(1_070_009_015, "销售订单已关闭或已取消，不能继续操作");

    // ========== 应收应付 / 核销 / 发票 1-070-010-000 ==========
    ErrorCode FINANCE_OPERATOR_REQUIRED = new ErrorCode(1_070_010_000, "操作人不能为空");
    ErrorCode FINANCE_REMARK_TOO_LONG = new ErrorCode(1_070_010_001, "备注长度不能超过 500 个字符");
    ErrorCode FINANCE_PARAM_REQUIRED = new ErrorCode(1_070_010_002, "必填参数缺失");
    ErrorCode AR_BILL_NOT_EXISTS = new ErrorCode(1_070_010_010, "应收单不存在");
    ErrorCode AR_BILL_SOURCE_NOT_EXISTS = new ErrorCode(1_070_010_011, "应收来源单据不存在");
    ErrorCode AR_BILL_SOURCE_STATUS_INVALID = new ErrorCode(1_070_010_012, "应收来源单据未审核，不能生成/作废应收单");
    ErrorCode AR_BILL_SOURCE_AMOUNT_INVALID = new ErrorCode(1_070_010_013, "应收来源单据金额无效");
    ErrorCode AR_BILL_MANUAL_AMOUNT_INVALID = new ErrorCode(1_070_010_014, "手工应收金额不能为 0");
    ErrorCode AR_BILL_SOURCE_TYPE_INVALID = new ErrorCode(1_070_010_015, "应收单来源类型非法");
    ErrorCode AR_BILL_STATUS_INVALID = new ErrorCode(1_070_010_016, "应收单当前状态不允许该操作");
    ErrorCode AR_BILL_CUSTOMER_REQUIRED = new ErrorCode(1_070_010_017, "客户不能为空");
    ErrorCode AR_BILL_BIZ_DATE_REQUIRED = new ErrorCode(1_070_010_018, "业务日期不能为空");
    ErrorCode AP_BILL_NOT_EXISTS = new ErrorCode(1_070_010_030, "应付单不存在");
    ErrorCode AP_BILL_SOURCE_NOT_EXISTS = new ErrorCode(1_070_010_031, "应付来源单据不存在");
    ErrorCode AP_BILL_SOURCE_STATUS_INVALID = new ErrorCode(1_070_010_032, "应付来源单据未审核，不能生成/作废应付单");
    ErrorCode AP_BILL_SOURCE_AMOUNT_INVALID = new ErrorCode(1_070_010_033, "应付来源单据金额无效");
    ErrorCode AP_BILL_MANUAL_AMOUNT_INVALID = new ErrorCode(1_070_010_034, "手工应付金额不能为 0");
    ErrorCode AP_BILL_SOURCE_TYPE_INVALID = new ErrorCode(1_070_010_035, "应付单来源类型非法");
    ErrorCode AP_BILL_STATUS_INVALID = new ErrorCode(1_070_010_036, "应付单当前状态不允许该操作");
    ErrorCode AP_BILL_SUPPLIER_REQUIRED = new ErrorCode(1_070_010_037, "供应商不能为空");
    ErrorCode AP_BILL_BIZ_DATE_REQUIRED = new ErrorCode(1_070_010_038, "业务日期不能为空");
    ErrorCode BILL_SOURCE_HAS_SETTLED = new ErrorCode(1_070_010_040, "来源单据对应的应收/应付单已核销，不能反审核");
    ErrorCode BILL_SOURCE_HAS_INVOICE = new ErrorCode(1_070_010_041, "来源单据已登记发票，不能反审核");
    ErrorCode WRITEOFF_RECEIPT_NOT_EXISTS = new ErrorCode(1_070_010_050, "收付款单不存在");
    ErrorCode WRITEOFF_RECEIPT_STATUS_INVALID = new ErrorCode(1_070_010_051, "收付款单未审核，不能核销");
    ErrorCode WRITEOFF_AMOUNT_INVALID = new ErrorCode(1_070_010_052, "核销金额无效（不能为 0 或为空）");
    ErrorCode WRITEOFF_BILL_NOT_EXISTS = new ErrorCode(1_070_010_053, "应收/应付单不存在");
    ErrorCode WRITEOFF_BILL_STATUS_INVALID = new ErrorCode(1_070_010_054, "应收/应付单已结清或已作废，不能核销");
    ErrorCode WRITEOFF_PARTY_MISMATCH = new ErrorCode(1_070_010_055, "收付款单往来单位与应收/应付单不一致");
    ErrorCode WRITEOFF_SIGN_MISMATCH = new ErrorCode(1_070_010_056, "核销金额方向与单据未核销余额方向不一致");
    ErrorCode WRITEOFF_OVER_BILL = new ErrorCode(1_070_010_057, "核销金额超过应收/应付单未核销余额");
    ErrorCode WRITEOFF_OVER_RECEIPT = new ErrorCode(1_070_010_058, "核销金额超过收付款单可核销金额");
    ErrorCode WRITEOFF_RECEIPT_TYPE_INVALID = new ErrorCode(1_070_010_059, "收付款单类型非法");
    ErrorCode WRITEOFF_BILL_TYPE_INVALID = new ErrorCode(1_070_010_060, "应收/应付单类型非法");
    ErrorCode RECEIPT_ITEM_TYPE_INVALID = new ErrorCode(1_070_010_061, "收付款项业务类型不支持");
    ErrorCode RECEIPT_ITEM_SOURCE_NOT_APPROVED = new ErrorCode(1_070_010_062, "收付款项关联的来源单据不存在或未审核");
    ErrorCode RECEIPT_ITEM_PARTY_MISMATCH = new ErrorCode(1_070_010_063, "收付款项关联单据往来单位与收付款单不一致");
    ErrorCode RECEIPT_SELF_APPROVE_FORBIDDEN = new ErrorCode(1_070_010_064, "不能审核本人创建的收付款单");
    ErrorCode RECEIPT_STATUS_INVALID = new ErrorCode(1_070_010_065, "收付款单当前状态不允许该操作");
    ErrorCode ADVANCE_AMOUNT_INVALID = new ErrorCode(1_070_010_066, "预收/预付金额必须大于 0");
    ErrorCode ADVANCE_ACCOUNT_REQUIRED = new ErrorCode(1_070_010_067, "结算账户不能为空");
    ErrorCode ADVANCE_PARTY_REQUIRED = new ErrorCode(1_070_010_068, "客户/供应商不能为空");
    ErrorCode ADVANCE_TIME_REQUIRED = new ErrorCode(1_070_010_069, "收付款时间不能为空");
    ErrorCode INVOICE_NOT_EXISTS = new ErrorCode(1_070_010_080, "发票不存在");
    ErrorCode INVOICE_NO_REQUIRED = new ErrorCode(1_070_010_081, "发票号码不能为空");
    ErrorCode INVOICE_NO_TOO_LONG = new ErrorCode(1_070_010_082, "发票号码长度不能超过 64 个字符");
    ErrorCode INVOICE_NO_DUPLICATE = new ErrorCode(1_070_010_083, "同方向发票号码已登记");
    ErrorCode INVOICE_DATE_REQUIRED = new ErrorCode(1_070_010_084, "开票日期不能为空");
    ErrorCode INVOICE_PARTY_REQUIRED = new ErrorCode(1_070_010_085, "往来单位不能为空");
    ErrorCode INVOICE_DIRECTION_INVALID = new ErrorCode(1_070_010_086, "发票方向非法");
    ErrorCode INVOICE_AMOUNT_INVALID = new ErrorCode(1_070_010_087, "发票金额无效（金额不能为 0，税额不能为负且不能超过价税合计绝对值）");
    ErrorCode INVOICE_LINK_TYPE_INVALID = new ErrorCode(1_070_010_088, "发票关联单据类型非法或与发票方向不匹配");
    ErrorCode INVOICE_LINK_INVALID = new ErrorCode(1_070_010_089, "发票关联单据参数不完整或类型非法");
    ErrorCode INVOICE_LINK_NOT_EXISTS = new ErrorCode(1_070_010_090, "发票关联单据不存在或未审核");
    ErrorCode INVOICE_PARTY_MISMATCH = new ErrorCode(1_070_010_091, "发票往来单位与关联单据不一致");

}
