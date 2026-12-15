-- ============================================================
-- ERP 扩展模块 M1 第二批：业务参数表（2026-12-15）
-- 对应设计：docs/m1-design.md §10.1；命名前缀 erp_ext_（ADR-02）
-- 说明：表只保存「覆盖值」，默认值在代码注册表 ErpExtBizParamEnum 中；
--       删除覆盖记录即恢复默认值。
-- 适用：MySQL 8.0+；可重复执行（CREATE TABLE IF NOT EXISTS）
-- ============================================================

CREATE TABLE IF NOT EXISTS `erp_ext_biz_param` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '参数编号',
    `param_key` varchar(100) NOT NULL COMMENT '参数键（对应 ErpExtBizParamEnum.key）',
    `param_name` varchar(100) NOT NULL COMMENT '参数名称',
    `param_group` varchar(32) NOT NULL DEFAULT '' COMMENT '分组：SD/MM/MFG/INV/FI/MDM',
    `param_value` varchar(500) NOT NULL COMMENT '覆盖值（统一字符串存储，按 value_type 解析）',
    `value_type` tinyint NOT NULL COMMENT '值类型：1 字符串 2 整数 3 小数 4 布尔',
    `description` varchar(500) DEFAULT NULL COMMENT '说明',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_param_key` varchar(100) GENERATED ALWAYS AS (IF(`deleted` = 0, `param_key`, NULL)) STORED COMMENT '有效记录唯一键：未删除取 param_key，已删除为 NULL',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_biz_param_active` (`active_param_key`),
    KEY `idx_erp_ext_biz_param_group` (`param_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 业务参数表（仅存覆盖值，默认值见 ErpExtBizParamEnum）';
