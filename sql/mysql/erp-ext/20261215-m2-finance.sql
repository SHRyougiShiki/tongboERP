-- =============================================================================
-- ERP 扩展（yudao-module-erp-ext）M2-3：应收/应付台账、核销记录、发票登记
--
-- 说明：
--   1. 不改上游表结构（ADR-02），新表统一 erp_ext_ 前缀、BaseDO 审计列 + tenant_id。
--   2. 逻辑删除安全唯一性：使用 STORED 生成列 + 唯一索引（MySQL 唯一索引允许多个 NULL）。
--      - 应收/应付单：bill_no 唯一；来源单据唯一（status<>4 已作废才参与唯一）；
--      - 发票：direction + invoice_no 唯一。
--   3. 金额 decimal(24,2)（PRD BR-04）；应收/应付单 total_amount 为带符号金额：
--      销售出库/采购入库为正，销售退货/采购退货为负，手工调整与采购发票差异调整可正可负。
--   4. 脚本可重复执行（CREATE TABLE IF NOT EXISTS）。
-- =============================================================================

CREATE TABLE IF NOT EXISTS `erp_ext_ar_bill` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `bill_no` varchar(64) NOT NULL COMMENT '应收单号',
    `customer_id` bigint NOT NULL COMMENT '客户编号（erp_customer.id）',
    `source_type` tinyint NOT NULL COMMENT '来源类型：1 销售出库 2 销售退货 3 手工调整 4 销项发票',
    `source_id` bigint DEFAULT NULL COMMENT '来源单据编号（手工调整为空）',
    `source_no` varchar(64) DEFAULT NULL COMMENT '来源单号（冗余展示）',
    `biz_date` date NOT NULL COMMENT '业务日期（账龄起算日）',
    `total_amount` decimal(24, 2) NOT NULL COMMENT '应收金额（带符号）',
    `settled_amount` decimal(24, 2) NOT NULL DEFAULT 0.00 COMMENT '已核销金额（带符号，与 total_amount 同向）',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1 未核销 2 部分核销 3 已结清 4 已作废',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_bill_no` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0, `bill_no`, NULL)) STORED COMMENT '未删除单号（唯一键用）',
    `active_source_key` varchar(64) GENERATED ALWAYS AS (
        IF(`deleted` = 0 AND `status` <> 4 AND `source_type` IN (1, 2, 4) AND `source_id` IS NOT NULL,
           CONCAT(`source_type`, ':', `source_id`), NULL)
    ) STORED COMMENT '有效来源单据（唯一键用，已作废不占用）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_ar_bill_no` (`active_bill_no`),
    UNIQUE KEY `uk_erp_ext_ar_bill_source` (`active_source_key`),
    KEY `idx_erp_ext_ar_bill_customer` (`customer_id`),
    KEY `idx_erp_ext_ar_bill_date` (`biz_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 扩展-应收单';

CREATE TABLE IF NOT EXISTS `erp_ext_ap_bill` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `bill_no` varchar(64) NOT NULL COMMENT '应付单号',
    `supplier_id` bigint NOT NULL COMMENT '供应商编号（erp_supplier.id）',
    `source_type` tinyint NOT NULL COMMENT '来源类型：1 采购入库 2 采购退货 3 手工调整 4 采购发票差异调整',
    `source_id` bigint DEFAULT NULL COMMENT '来源单据编号（手工调整为空）',
    `source_no` varchar(64) DEFAULT NULL COMMENT '来源单号（冗余展示）',
    `biz_date` date NOT NULL COMMENT '业务日期（账龄起算日）',
    `total_amount` decimal(24, 2) NOT NULL COMMENT '应付金额（带符号）',
    `settled_amount` decimal(24, 2) NOT NULL DEFAULT 0.00 COMMENT '已核销金额（带符号，与 total_amount 同向）',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1 未核销 2 部分核销 3 已结清 4 已作废',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_bill_no` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0, `bill_no`, NULL)) STORED COMMENT '未删除单号（唯一键用）',
    `active_source_key` varchar(64) GENERATED ALWAYS AS (
        IF(`deleted` = 0 AND `status` <> 4 AND `source_type` IN (1, 2, 4) AND `source_id` IS NOT NULL,
           CONCAT(`source_type`, ':', `source_id`), NULL)
    ) STORED COMMENT '有效来源单据（唯一键用，已作废不占用）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_ap_bill_no` (`active_bill_no`),
    UNIQUE KEY `uk_erp_ext_ap_bill_source` (`active_source_key`),
    KEY `idx_erp_ext_ap_bill_supplier` (`supplier_id`),
    KEY `idx_erp_ext_ap_bill_date` (`biz_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 扩展-应付单';

CREATE TABLE IF NOT EXISTS `erp_ext_writeoff_item` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `receipt_type` tinyint NOT NULL COMMENT '收付款单类型：1 收款单 2 付款单',
    `receipt_id` bigint NOT NULL COMMENT '收付款单编号（erp_finance_receipt.id / erp_finance_payment.id）',
    `receipt_no` varchar(64) DEFAULT NULL COMMENT '收付款单号（冗余展示）',
    `bill_type` tinyint NOT NULL COMMENT '应收应付单类型：1 应收单 2 应付单',
    `bill_id` bigint NOT NULL COMMENT '应收/应付单编号',
    `bill_no` varchar(64) DEFAULT NULL COMMENT '应收/应付单号（冗余展示）',
    `amount` decimal(24, 2) NOT NULL COMMENT '核销金额（带符号：正=收款/正向单据，负=退款/红字单据）',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1 有效 2 已冲销',
    `writeoff_date` date NOT NULL COMMENT '核销日期',
    `reverse_time` datetime DEFAULT NULL COMMENT '冲销时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_erp_ext_writeoff_receipt` (`receipt_type`, `receipt_id`),
    KEY `idx_erp_ext_writeoff_bill` (`bill_type`, `bill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 扩展-收付款核销明细';

CREATE TABLE IF NOT EXISTS `erp_ext_invoice` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `invoice_no` varchar(64) NOT NULL COMMENT '发票号码',
    `direction` tinyint NOT NULL COMMENT '方向：1 销项 2 进项',
    `invoice_date` date NOT NULL COMMENT '开票日期',
    `party_id` bigint NOT NULL COMMENT '往来单位编号（销项为客户 erp_customer.id，进项为供应商 erp_supplier.id）',
    `amount` decimal(24, 2) NOT NULL COMMENT '价税合计',
    `tax_amount` decimal(24, 2) NOT NULL DEFAULT 0.00 COMMENT '税额',
    `link_type` tinyint NOT NULL DEFAULT 0 COMMENT '关联单据类型：0 无 1 销售订单 2 销售出库 3 销售退货 4 采购订单 5 采购入库 6 采购退货 7 收款单 8 付款单',
    `link_id` bigint DEFAULT NULL COMMENT '关联单据编号',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_invoice_key` varchar(128) GENERATED ALWAYS AS (
        IF(`deleted` = 0, CONCAT(`direction`, ':', `invoice_no`), NULL)
    ) STORED COMMENT '方向+发票号（唯一键用）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_invoice_no` (`active_invoice_key`),
    KEY `idx_erp_ext_invoice_link` (`link_type`, `link_id`),
    KEY `idx_erp_ext_invoice_party` (`party_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 扩展-发票登记';
