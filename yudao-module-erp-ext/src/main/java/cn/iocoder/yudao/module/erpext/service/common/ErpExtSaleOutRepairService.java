package cn.iocoder.yudao.module.erpext.service.common;

/**
 * 销售出库单上游可空字段修复 Service（绕上游缺陷，见 docs/upstream-patches.md #2）
 *
 * <p>上游 {@code erp_sale_out.receipt_price} 建表可空且创建出库单时未写默认值，
 * 上游 {@code ErpSaleOutServiceImpl.updateSaleOutStatus} 反审核时直接
 * {@code saleOut.getReceiptPrice().compareTo(BigDecimal.ZERO)} 导致 NPE。
 *
 * <p>绕过方式：不改上游源码，在 ext 调用上游反审核前把为 NULL 的 receiptPrice 补为 0。
 */
public interface ErpExtSaleOutRepairService {

    /** 把销售出库单头的 receiptPrice 中的 NULL 补为 0（已收款金额保持原值） */
    void repairSaleOutReceiptPrice(Long outId);

}
