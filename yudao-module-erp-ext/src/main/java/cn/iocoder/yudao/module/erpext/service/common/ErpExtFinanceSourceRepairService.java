package cn.iocoder.yudao.module.erpext.service.common;

/**
 * 财务收付款来源单据可空金额修复 Service（绕上游缺陷，见 docs/upstream-patches.md #4）
 *
 * <p>上游创建/修改收付款单时会立即回写来源单据的已收/已付/退款金额（如
 * {@code ErpSaleOutServiceImpl.updateSaleOutReceiptPrice} 直接 {@code saleOut.getReceiptPrice().compareTo(...)}），
 * 而这些字段建表可空、首次创建来源单据后为 NULL，导致首次创建收付款单 NPE。
 *
 * <p>绕过方式：不改上游源码，ext 的收付款创建/修改包装在调用上游 Service 前把来源单据为 NULL 的对应字段补为 0。
 */
public interface ErpExtFinanceSourceRepairService {

    /** 修复收款单明细引用来源单据（销售出库 receiptPrice / 销售退货 refundPrice）的 NULL 为 0 */
    void repairReceiptSource(Integer bizType, Long bizId);

    /** 修复付款单明细引用来源单据（采购入库 paymentPrice / 采购退货 refundPrice）的 NULL 为 0 */
    void repairPaymentSource(Integer bizType, Long bizId);

}
