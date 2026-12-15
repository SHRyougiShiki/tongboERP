-- ============================================================
-- ERP 扩展模块 M2-1：单据审批记录表（2026-12-15）
-- 对应设计：docs/m2-design.md §4.1 / §7；ADR-02（不改上游 erp_* 表）
-- 用途：记录销售订单、采购订单的提交/审批/驳回/撤回；同一单据同时只允许一条待审批（status=10）记录，
--       用生成列 active_pending_key + 唯一索引保证（MySQL 唯一索引允许多个 NULL）。
-- 适用：MySQL 8.0+；可重复执行（CREATE TABLE IF NOT EXISTS）
-- ============================================================

CREATE TABLE IF NOT EXISTS `erp_ext_approval` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `biz_type` tinyint NOT NULL COMMENT '业务类型：1 销售订单 2 采购订单',
    `biz_id` bigint NOT NULL COMMENT '业务单据编号（erp_sale_order.id / erp_purchase_order.id）',
    `biz_no` varchar(64) NOT NULL DEFAULT '' COMMENT '业务单号（冗余展示）',
    `status` tinyint NOT NULL COMMENT '审批状态：10 审批中 20 已通过 30 已驳回 40 已撤回',
    `submitter_id` bigint NOT NULL COMMENT '提交人用户编号',
    `submit_time` datetime NOT NULL COMMENT '提交时间',
    `approver_id` bigint DEFAULT NULL COMMENT '审批人用户编号（阈值内自动通过时为空）',
    `approve_time` datetime DEFAULT NULL COMMENT '审批/驳回/撤回时间',
    `auto_approved` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否阈值内自动通过',
    `reject_reason` varchar(500) DEFAULT NULL COMMENT '驳回/撤回原因',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    `active_pending_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = 0 AND `status` = 10, CONCAT(`biz_type`, ':', `biz_id`), NULL)) STORED COMMENT '有效待审批唯一键：未删除且审批中时为 biz_type:biz_id',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_erp_ext_approval_pending` (`active_pending_key`),
    KEY `idx_erp_ext_approval_biz` (`biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='ERP 扩展 - 单据审批记录';
