-- =============================================================================
-- ERP 扩展（yudao-module-erp-ext）菜单与权限初始化脚本（M2-1 订单审批）
--
-- 说明：
--   1. 使用固定主键段 26031–26035（延续 M1 的 26000–26030），脚本可重复执行。
--   2. 菜单挂在「ERP 扩展」(id=26000) 下；前端页面暂停开发，component 为约定占位。
--   3. 权限与 Controller 中 @PreAuthorize('erp-ext:*') 一一对应。
--   4. 授予 super_admin / tenant_admin 角色。
-- =============================================================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(26031, '订单审批', '', 2, 70, 26000, 'order-approval', 'ep:stamp', 'erp-ext/order/approval/index', 'ErpExtOrderApproval', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26032, '订单审批查询', 'erp-ext:order-approval:query', 3, 1, 26031, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26033, '订单提交审批', 'erp-ext:order-approval:submit', 3, 2, 26031, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26034, '订单审批通过/驳回', 'erp-ext:order-approval:approve', 3, 3, 26031, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26035, '销售出库审核', 'erp-ext:sale-out:approve', 3, 4, 26031, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0')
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
JOIN `system_menu` m ON m.`id` BETWEEN 26031 AND 26035
WHERE r.`code` IN ('super_admin', 'tenant_admin')
  AND r.`deleted` = b'0'
  AND m.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id`
      AND rm.`tenant_id` = r.`tenant_id` AND rm.`deleted` = b'0'
  );
