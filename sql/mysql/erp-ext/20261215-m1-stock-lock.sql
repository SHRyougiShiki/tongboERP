-- ============================================================
-- ERP 扩展模块 M1 补充：库存占用锁锚点表（2026-12-15）
-- 对应设计：docs/m1-design.md §9.1/§4.2；ADR-01（不改 erp_stock）
-- 用途：reserve 事务内先确保并 SELECT ... FOR UPDATE 锁定 (product_id, warehouse_id) 锚点行，
--       使同物料同仓库的并发占用串行执行（避免在可能为空的有效占用范围上加间隙锁导致死锁/失效）。
-- 适用：MySQL 8.0+；可重复执行（CREATE TABLE IF NOT EXISTS）
-- ============================================================

CREATE TABLE IF NOT EXISTS `erp_ext_stock_lock` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '锁编号',
    `product_id` bigint NOT NULL COMMENT '物料编号（erp_product.id）',
    `warehouse_id` bigint NOT NULL COMMENT '仓库编号（erp_warehouse.id）',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除（不使用，仅与 BaseDO 对齐）',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_stock_lock` (`product_id`, `warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 库存占用锁锚点表（每物料+仓库一行，只增不删）';
