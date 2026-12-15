package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务参数注册表（PRD FR-FND-08 / BR-05）
 *
 * <p>默认值以本枚举为准，数据库表 erp_ext_biz_param 只存「覆盖值」：
 * 有记录则覆盖默认，删除记录恢复默认。这样表为空或新环境未导入种子数据时也有确定默认值。
 *
 * <p>阈值类比较语义：严格大于阈值（{@code >}）才触发审批，等于阈值不触发。
 */
@Getter
@AllArgsConstructor
public enum ErpExtBizParamEnum {

    SALE_ORDER_AMOUNT_THRESHOLD("sd.order.amount.threshold", "销售订单金额审批阈值", "SD",
            ErpExtBizParamValueTypeEnum.DECIMAL, "100000.00",
            "销售订单含税总额超过该阈值（元）时触发审批", null),
    SALE_ORDER_DISCOUNT_THRESHOLD("sd.order.discount.threshold", "销售折扣率审批阈值（%）", "SD",
            ErpExtBizParamValueTypeEnum.DECIMAL, "10.00",
            "整单优惠比例（%）超过该阈值时触发审批", null),
    CREDIT_LIMIT_ENABLE("sd.credit.limit.enable", "客户信用额度启用开关", "SD",
            ErpExtBizParamValueTypeEnum.BOOLEAN, "false",
            "是否校验客户信用额度", null),
    PURCHASE_ORDER_AMOUNT_THRESHOLD("mm.order.amount.threshold", "采购订单金额审批阈值", "MM",
            ErpExtBizParamValueTypeEnum.DECIMAL, "50000.00",
            "采购订单含税总额超过该阈值（元）时触发审批", null),
    OVER_ISSUE_RATIO_THRESHOLD("mfg.over.issue.ratio.threshold", "生产超领比例阈值（%）", "MFG",
            ErpExtBizParamValueTypeEnum.DECIMAL, "5.00",
            "超领比例（%）超过该阈值时需审批", null),
    WORK_ORDER_RESERVE_ENABLE("mfg.work.order.reserve.enable", "工单下达按 BOM 预留开关", "MFG",
            ErpExtBizParamValueTypeEnum.BOOLEAN, "false",
            "工单下达时是否按 BOM 预留库存；默认仅提示不预留", null),
    STOCK_CHECK_LOSS_AMOUNT_THRESHOLD("inv.stock.check.loss.amount.threshold", "盘亏金额审批阈值", "INV",
            ErpExtBizParamValueTypeEnum.DECIMAL, "1000.00",
            "盘亏金额（元）超过该阈值时需审批", null),
    STOCK_CHECK_BLIND_ENABLE("inv.stock.check.blind.enable", "盘点盲盘开关", "INV",
            ErpExtBizParamValueTypeEnum.BOOLEAN, "false",
            "盘点是否启用盲盘", null),
    REVENUE_CONFIRM_TIMING("fi.revenue.confirm.timing", "收入确认时点", "FI",
            ErpExtBizParamValueTypeEnum.STRING, "OUT",
            "OUT=出库确认收入，INVOICE=开票确认收入", "OUT,INVOICE"),
    DEFAULT_TAX_RATE("mdm.default.tax.rate", "默认税率（%）", "MDM",
            ErpExtBizParamValueTypeEnum.DECIMAL, "13.00",
            "物料扩展未传税率时的默认值（0-100）", null),
    BOM_APPROVAL_ENABLE("mdm.bom.approval.enable", "BOM 生效需审批开关", "MDM",
            ErpExtBizParamValueTypeEnum.BOOLEAN, "false",
            "BOM 生效是否需要审批；M1 默认关闭，接入审批流后生效", null);

    /** 参数键 */
    private final String key;
    /** 参数名称 */
    private final String name;
    /** 分组：SD / MM / MFG / INV / FI / MDM */
    private final String group;
    /** 值类型 */
    private final ErpExtBizParamValueTypeEnum valueType;
    /** 默认值（字符串形式） */
    private final String defaultValue;
    /** 说明 */
    private final String description;
    /** 可选值（逗号分隔；仅对 STRING 类型生效，null/空表示不限） */
    private final String allowedValues;

    public static ErpExtBizParamEnum valueOfKey(String key) {
        if (key == null) {
            return null;
        }
        for (ErpExtBizParamEnum e : values()) {
            if (e.key.equals(key)) {
                return e;
            }
        }
        return null;
    }

}
