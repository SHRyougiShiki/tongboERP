-- ============================================================
-- ERP 扩展模块 M1 第一批表结构（2026-12-15）
-- 对应设计：docs/m1-design.md §4；命名前缀 erp_ext_（ADR-02）
-- 适用：MySQL 8.0+；可重复执行（CREATE TABLE IF NOT EXISTS）
-- ============================================================

CREATE TABLE IF NOT EXISTS `erp_ext_product` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '扩展记录编号',
    `product_id` bigint NOT NULL COMMENT '物料编号（erp_product.id）',
    `material_type` tinyint NOT NULL DEFAULT 2 COMMENT '物料属性：1 自制 2 采购 3 委外 4 虚拟件',
    `default_warehouse_id` bigint DEFAULT NULL COMMENT '默认仓库编号（erp_warehouse.id）',
    `tax_rate` decimal(5, 2) NOT NULL DEFAULT 13.00 COMMENT '默认税率（%）',
    `safety_stock` decimal(24, 6) NOT NULL DEFAULT 0 COMMENT '安全库存下限',
    `max_stock` decimal(24, 6) DEFAULT NULL COMMENT '库存上限',
    `min_purchase_qty` decimal(24, 6) DEFAULT NULL COMMENT '最低采购量',
    `lead_time_days` int DEFAULT NULL COMMENT '采购提前期（天）',
    `batch_flag` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否启用批次管理',
    `shelf_life_days` int DEFAULT NULL COMMENT '效期天数',
    `inspection_required` tinyint(1) NOT NULL DEFAULT 0 COMMENT '来料是否必检',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_erp_ext_product_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 物料扩展表（1:1 erp_product）';

CREATE TABLE IF NOT EXISTS `erp_ext_stock_reserve` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录编号',
    `product_id` bigint NOT NULL COMMENT '物料编号（erp_product.id）',
    `warehouse_id` bigint NOT NULL COMMENT '仓库编号（erp_warehouse.id）',
    `biz_type` tinyint NOT NULL COMMENT '业务类型：1 销售占用 2 生产预留 3 其他占用',
    `biz_id` bigint NOT NULL COMMENT '来源单据编号',
    `biz_item_id` bigint NOT NULL COMMENT '来源单据行编号',
    `biz_no` varchar(64) DEFAULT NULL COMMENT '来源单号（冗余）',
    `count` decimal(24, 6) NOT NULL COMMENT '当前有效占用数量',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1 有效 2 已释放 3 已核销',
    `release_time` datetime DEFAULT NULL COMMENT '释放/核销完成时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_erp_ext_reserve_biz` (`biz_type`, `biz_id`),
    KEY `idx_erp_ext_reserve_item` (`biz_type`, `biz_item_id`, `warehouse_id`, `status`),
    KEY `idx_erp_ext_reserve_product` (`product_id`, `warehouse_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 库存占用/预留表（BR-06 可用量）';
