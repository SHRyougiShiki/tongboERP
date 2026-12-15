-- ============================================================
-- 库存占用唯一性约束（2026-12-15）
-- 背景：同一（业务类型 + 单据行 + 仓库）只允许一条有效（status=1）占用记录；
--       逻辑删除/状态变化后旧记录不再参与唯一性，用生成列：
--       未删除且 status=1 时取 biz_type:biz_item_id:warehouse_id，否则 NULL
--       （MySQL 唯一索引允许多个 NULL）。
-- 对应设计：docs/m1-design.md §4.2/§4.3
-- 幂等：列/索引已存在时跳过（由 scripts/local-services.sh import 重复执行安全）
-- ============================================================

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'erp_ext_stock_reserve' AND COLUMN_NAME = 'active_reserve_key'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `erp_ext_stock_reserve` ADD COLUMN `active_reserve_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0 AND `status` = 1, CONCAT(`biz_type`, '':'', `biz_item_id`, '':'', `warehouse_id`), NULL)) STORED COMMENT ''有效占用唯一键：未删除且状态=1 时为 biz_type:biz_item_id:warehouse_id''',
    'SET @noop = 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'erp_ext_stock_reserve' AND INDEX_NAME = 'uk_erp_ext_reserve_active'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `erp_ext_stock_reserve` ADD UNIQUE KEY `uk_erp_ext_reserve_active` (`active_reserve_key`)',
    'SET @noop = 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
