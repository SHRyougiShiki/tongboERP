-- =============================================================================
-- ERP 扩展（yudao-module-erp-ext）菜单与权限初始化脚本（M2-3 应收应付/核销/发票）
--
-- 说明：
--   1. 使用固定主键段 26041–26058（延续 M1/M2-1/M2-2 的 26000–26040），脚本可重复执行。
--   2. 菜单挂在「ERP 扩展」(id=26000) 下；前端页面暂停开发，component 为约定占位。
--   3. 权限与 Controller 中 @PreAuthorize('erp-ext:*') 一一对应：
--      应收 ar-bill:query/manual/generate；应付 ap-bill:query/manual/generate；
--      发票 invoice:query/save；收付款 finance-receipt|finance-payment:save/approve；
--      核销 writeoff:query/apply。应收/应付账龄复用 ar-bill:query / ap-bill:query。
--   4. 授予 super_admin / tenant_admin 角色。
-- =============================================================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(26041, '应收管理', '', 2, 80, 26000, 'ar-bill', 'ep:money', 'erp-ext/finance/ar-bill/index', 'ErpExtArBill', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26042, '应收单查询', 'erp-ext:ar-bill:query', 3, 1, 26041, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26043, '手工应收', 'erp-ext:ar-bill:manual', 3, 2, 26041, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26044, '生成应收', 'erp-ext:ar-bill:generate', 3, 3, 26041, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26045, '应付管理', '', 2, 85, 26000, 'ap-bill', 'ep:wallet', 'erp-ext/finance/ap-bill/index', 'ErpExtApBill', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26046, '应付单查询', 'erp-ext:ap-bill:query', 3, 1, 26045, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26047, '手工应付', 'erp-ext:ap-bill:manual', 3, 2, 26045, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26048, '生成应付', 'erp-ext:ap-bill:generate', 3, 3, 26045, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26049, '发票登记', '', 2, 90, 26000, 'invoice', 'ep:tickets', 'erp-ext/finance/invoice/index', 'ErpExtInvoice', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26050, '发票查询', 'erp-ext:invoice:query', 3, 1, 26049, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26051, '发票登记保存', 'erp-ext:invoice:save', 3, 2, 26049, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26052, '收付款管理', '', 2, 95, 26000, 'finance-settlement', 'ep:credit-card', 'erp-ext/finance/settlement/index', 'ErpExtFinanceSettlement', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26053, '收款单保存', 'erp-ext:finance-receipt:save', 3, 1, 26052, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26054, '收款单审核', 'erp-ext:finance-receipt:approve', 3, 2, 26052, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26055, '付款单保存', 'erp-ext:finance-payment:save', 3, 3, 26052, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26056, '付款单审核', 'erp-ext:finance-payment:approve', 3, 4, 26052, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26057, '核销记录查询', 'erp-ext:writeoff:query', 3, 5, 26052, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26058, '手工核销', 'erp-ext:writeoff:apply', 3, 6, 26052, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`), `permission` = VALUES(`permission`), `type` = VALUES(`type`), `sort` = VALUES(`sort`),
  `parent_id` = VALUES(`parent_id`), `path` = VALUES(`path`), `icon` = VALUES(`icon`),
  `component` = VALUES(`component`), `component_name` = VALUES(`component_name`),
  `status` = VALUES(`status`), `visible` = VALUES(`visible`), `keep_alive` = VALUES(`keep_alive`),
  `always_show` = VALUES(`always_show`), `updater` = VALUES(`updater`), `update_time` = NOW(),
  `deleted` = b'0';

-- 角色授权：超级管理员 + 各租户的租户管理员（幂等：按 role_id+menu_id+tenant_id 已存在则跳过）
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, 'admin', NOW(), 'admin', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
JOIN `system_menu` m ON m.`id` BETWEEN 26041 AND 26058
WHERE r.`code` IN ('super_admin', 'tenant_admin')
  AND r.`deleted` = b'0'
  AND m.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id`
      AND rm.`tenant_id` = r.`tenant_id` AND rm.`deleted` = b'0'
  );
