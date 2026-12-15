-- ============================================================
-- 物料扩展唯一性约束（2026-12-15）
-- 背景：erp_ext_product 与 erp_product 1:1。逻辑删除下无法直接对 (product_id, deleted)
--       建唯一索引（多条 deleted=1 的记录会冲突），因此使用生成列：
--       未删除取 product_id，已删除取 NULL（MySQL 唯一索引允许多个 NULL）。
-- 对应设计：docs/m1-design.md §4.1
-- 幂等：列/索引已存在时跳过（由 scripts/local-services.sh import 重复执行安全）
-- ============================================================

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'erp_ext_product' AND COLUMN_NAME = 'active_product_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `erp_ext_product` ADD COLUMN `active_product_id` bigint GENERATED ALWAYS AS (IF(`deleted` = 0, `product_id`, NULL)) STORED COMMENT ''有效记录唯一键：未删除取 product_id，已删除为 NULL''',
    'SET @noop = 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'erp_ext_product' AND INDEX_NAME = 'uk_erp_ext_product_active'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `erp_ext_product` ADD UNIQUE KEY `uk_erp_ext_product_active` (`active_product_id`)',
    'SET @noop = 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
