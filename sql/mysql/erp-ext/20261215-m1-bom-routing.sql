-- ============================================================
-- ERP 扩展模块 M1 第二批：BOM / 工艺路线 / 工作中心（2026-12-15）
-- 对应设计：docs/m1-design.md §10.2；命名前缀 erp_ext_（ADR-02）
-- 适用：MySQL 8.0+；可重复执行（CREATE TABLE IF NOT EXISTS）
-- 说明：版本唯一/子件唯一/工序号唯一/编码唯一均通过 STORED 生成列 + 唯一索引在
--       「未删除记录」范围内保证（deleted=1 时生成列为 NULL，MySQL 唯一索引允许多个 NULL）。
-- ============================================================

CREATE TABLE IF NOT EXISTS `erp_ext_work_center` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '工作中心编号',
    `code` varchar(64) NOT NULL COMMENT '工作中心编码',
    `name` varchar(100) NOT NULL COMMENT '工作中心名称',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0 启用 1 停用',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_code` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0, `code`, NULL)) STORED COMMENT '有效记录唯一键：未删除取 code，已删除为 NULL',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_work_center_code` (`active_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 工作中心表（FR-MDM-09）';

CREATE TABLE IF NOT EXISTS `erp_ext_bom` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'BOM 编号',
    `product_id` bigint NOT NULL COMMENT '父件产品编号（erp_product.id）',
    `version` varchar(32) NOT NULL COMMENT '版本号',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1 草稿 2 已生效 3 已停用',
    `is_default` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否默认版本',
    `effective_date` date NOT NULL COMMENT '生效日期（含当天）',
    `expire_date` date DEFAULT NULL COMMENT '失效日期（含当天，空=长期有效）',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0, CONCAT(`product_id`, ':', `version`), NULL)) STORED COMMENT '有效记录唯一键：未删除为 product_id:version',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_bom_active` (`active_key`),
    KEY `idx_erp_ext_bom_product` (`product_id`, `status`, `is_default`),
    KEY `idx_erp_ext_bom_effective` (`effective_date`, `expire_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP BOM 头表（FR-MDM-07）';

CREATE TABLE IF NOT EXISTS `erp_ext_bom_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'BOM 明细行编号',
    `bom_id` bigint NOT NULL COMMENT 'BOM 头编号（erp_ext_bom.id）',
    `line_no` int NOT NULL COMMENT '行号',
    `component_product_id` bigint NOT NULL COMMENT '子件产品编号（erp_product.id）',
    `quantity` decimal(24, 6) NOT NULL COMMENT '单位用量（每 1 父件所需数量）',
    `loss_rate` decimal(9, 4) NOT NULL DEFAULT 0 COMMENT '损耗率（%）',
    `supply_type` tinyint NOT NULL COMMENT '供应类型：1 自制 2 采购 3 委外',
    `process_no` int DEFAULT NULL COMMENT '可选工序号（对应工艺路线 step_no）',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0, CONCAT(`bom_id`, ':', `component_product_id`), NULL)) STORED COMMENT '有效记录唯一键：未删除为 bom_id:component_product_id',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_bom_line_active` (`active_key`),
    KEY `idx_erp_ext_bom_line_bom` (`bom_id`, `line_no`),
    KEY `idx_erp_ext_bom_line_component` (`component_product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP BOM 明细行表（FR-MDM-07）';

CREATE TABLE IF NOT EXISTS `erp_ext_routing` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '工艺路线编号',
    `product_id` bigint NOT NULL COMMENT '产品编号（erp_product.id）',
    `version` varchar(32) NOT NULL COMMENT '版本号',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1 草稿 2 已生效 3 已停用',
    `is_default` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否默认版本',
    `effective_date` date NOT NULL COMMENT '生效日期（含当天）',
    `expire_date` date DEFAULT NULL COMMENT '失效日期（含当天，空=长期有效）',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0, CONCAT(`product_id`, ':', `version`), NULL)) STORED COMMENT '有效记录唯一键：未删除为 product_id:version',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_routing_active` (`active_key`),
    KEY `idx_erp_ext_routing_product` (`product_id`, `status`, `is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 工艺路线头表（FR-MDM-08）';

CREATE TABLE IF NOT EXISTS `erp_ext_routing_step` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '工艺路线工序行编号',
    `routing_id` bigint NOT NULL COMMENT '工艺路线头编号（erp_ext_routing.id）',
    `step_no` int NOT NULL COMMENT '工序号',
    `step_name` varchar(100) NOT NULL COMMENT '工序名称',
    `work_center_id` bigint NOT NULL COMMENT '工作中心编号（erp_ext_work_center.id）',
    `standard_hours` decimal(12, 4) NOT NULL DEFAULT 0 COMMENT '标准工时（小时）',
    `subcontract_flag` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否委外工序',
    `inspection_flag` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否检验点',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0, CONCAT(`routing_id`, ':', `step_no`), NULL)) STORED COMMENT '有效记录唯一键：未删除为 routing_id:step_no',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_routing_step_active` (`active_key`),
    KEY `idx_erp_ext_routing_step_routing` (`routing_id`, `step_no`),
    KEY `idx_erp_ext_routing_step_wc` (`work_center_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 工艺路线工序行表（FR-MDM-08 / FR-SUB-05）';
