-- ============================================================
-- ERP 扩展模块 M2-2：销售订单扩展 / 明细扩展 / 变更记录（2026-12-15）
-- 对应设计：docs/m2-design.md §4.2 / §7；ADR-02（不改上游 erp_sale_order(_items) 表）
-- 用途：
--   erp_ext_sale_order_ext     订单头扩展：要求交期、项目号、ETO、关联 BOM、业务状态（正常/已关闭/已取消）
--   erp_ext_sale_order_item_ext 订单行扩展：承诺交期、发货仓库、ETO、关联 BOM
--   erp_ext_sale_order_change  订单变更记录：版本号、变更原因、变更前后快照
-- 唯一性：未删除记录由生成列 active_key + 唯一索引约束（逻辑删除后旧记录退出唯一约束）
-- 适用：MySQL 8.0+；可重复执行（CREATE TABLE IF NOT EXISTS）
-- ============================================================

CREATE TABLE IF NOT EXISTS `erp_ext_sale_order_ext` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `order_id` bigint NOT NULL COMMENT '销售订单编号（erp_sale_order.id）',
    `required_date` date DEFAULT NULL COMMENT '订单要求交期',
    `project_no` varchar(64) DEFAULT NULL COMMENT '项目号（ETO）',
    `is_eto` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否 ETO 按订单设计',
    `bom_id` bigint DEFAULT NULL COMMENT '关联 BOM 版本编号（erp_ext_bom.id）',
    `biz_status` tinyint NOT NULL DEFAULT 0 COMMENT '业务状态：0 正常 1 已关闭 2 已取消',
    `status_change_time` datetime DEFAULT NULL COMMENT '关闭/取消时间',
    `status_change_reason` varchar(500) DEFAULT NULL COMMENT '关闭/取消原因',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_key` bigint GENERATED ALWAYS AS (IF(`deleted` = 0, `order_id`, NULL)) STORED COMMENT '有效记录唯一键：未删除取 order_id，已删除为 NULL',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_sale_order_ext_active` (`active_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 扩展 - 销售订单扩展';

CREATE TABLE IF NOT EXISTS `erp_ext_sale_order_item_ext` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `order_id` bigint NOT NULL COMMENT '销售订单编号（erp_sale_order.id，冗余便于按单查询）',
    `order_item_id` bigint NOT NULL COMMENT '销售订单项编号（erp_sale_order_items.id）',
    `promised_date` date DEFAULT NULL COMMENT '承诺交期',
    `warehouse_id` bigint DEFAULT NULL COMMENT '发货仓库编号（erp_warehouse.id），优先于物料默认仓库',
    `is_eto` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否 ETO 行',
    `bom_id` bigint DEFAULT NULL COMMENT '关联 BOM 版本编号（erp_ext_bom.id）',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_key` bigint GENERATED ALWAYS AS (IF(`deleted` = 0, `order_item_id`, NULL)) STORED COMMENT '有效记录唯一键：未删除取 order_item_id，已删除为 NULL',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_sale_order_item_ext_active` (`active_key`),
    KEY `idx_erp_ext_sale_order_item_ext_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 扩展 - 销售订单项扩展';

CREATE TABLE IF NOT EXISTS `erp_ext_sale_order_change` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `order_id` bigint NOT NULL COMMENT '销售订单编号（erp_sale_order.id）',
    `version_no` int NOT NULL COMMENT '订单变更版本号（同一订单从 1 递增）',
    `change_reason` varchar(500) NOT NULL COMMENT '变更原因',
    `before_snapshot` mediumtext DEFAULT NULL COMMENT '变更前快照（JSON）',
    `after_snapshot` mediumtext DEFAULT NULL COMMENT '变更后快照（JSON）',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0, CONCAT(`order_id`, ':', `version_no`), NULL)) STORED COMMENT '有效记录唯一键：未删除取 order_id:version_no，已删除为 NULL',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_sale_order_change_active` (`active_key`),
    KEY `idx_erp_ext_sale_order_change_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 扩展 - 销售订单变更记录';
