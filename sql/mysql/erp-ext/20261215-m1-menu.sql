-- =============================================================================
-- ERP 扩展（yudao-module-erp-ext）菜单与权限初始化脚本（M1 第二批）
--
-- 说明：
--   1. 使用固定主键段 26000–26030，脚本可重复执行（ON DUPLICATE KEY UPDATE / NOT EXISTS）。
--   2. 菜单挂在「ERP 系统」(id=597) 下的「ERP 扩展」目录；前端页面暂停开发，component 路径为约定占位。
--   3. 权限与 Controller 中 @PreAuthorize('erp-ext:*') 一一对应；PermissionServiceImpl 为严格模式，
--      没有 system_menu 行时任何人（除超管兜底）都没有该权限。
--   4. 授予 super_admin / tenant_admin 角色（各租户的租户管理员）；其他角色请在「角色管理」按需勾选。
-- =============================================================================

-- 目录：ERP 扩展（parent_id=597 为「ERP 系统」）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(26000, 'ERP 扩展', '', 1, 90, 597, 'erp-ext', 'ep:grid', NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
-- 菜单：物料扩展
(26001, '物料扩展', '', 2, 10, 26000, 'product-ext', 'ep:goods', 'erp-ext/product/index', 'ErpExtProduct', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26002, '物料扩展查询', 'erp-ext:product-ext:query', 3, 1, 26001, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26003, '物料扩展保存', 'erp-ext:product-ext:save', 3, 2, 26001, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26004, '物料扩展删除', 'erp-ext:product-ext:delete', 3, 3, 26001, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26005, '物料扩展导入', 'erp-ext:product-ext:import', 3, 4, 26001, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
-- 菜单：库存占用
(26006, '库存占用', '', 2, 20, 26000, 'stock-reserve', 'ep:lock', 'erp-ext/stock/reserve/index', 'ErpExtStockReserve', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26007, '库存占用查询', 'erp-ext:stock-reserve:query', 3, 1, 26006, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26008, '库存占用预留', 'erp-ext:stock-reserve:reserve', 3, 2, 26006, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26009, '库存占用释放', 'erp-ext:stock-reserve:release', 3, 3, 26006, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26010, '库存占用消耗', 'erp-ext:stock-reserve:consume', 3, 4, 26006, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
-- 菜单：业务参数
(26011, '业务参数', '', 2, 30, 26000, 'biz-param', 'ep:setting', 'erp-ext/param/index', 'ErpExtBizParam', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26012, '业务参数查询', 'erp-ext:biz-param:query', 3, 1, 26011, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26013, '业务参数保存', 'erp-ext:biz-param:save', 3, 2, 26011, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26014, '业务参数删除', 'erp-ext:biz-param:delete', 3, 3, 26011, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
-- 菜单：工作中心
(26015, '工作中心', '', 2, 40, 26000, 'work-center', 'ep:office-building', 'erp-ext/workcenter/index', 'ErpExtWorkCenter', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26016, '工作中心查询', 'erp-ext:work-center:query', 3, 1, 26015, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26017, '工作中心创建', 'erp-ext:work-center:create', 3, 2, 26015, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26018, '工作中心更新', 'erp-ext:work-center:update', 3, 3, 26015, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26019, '工作中心删除', 'erp-ext:work-center:delete', 3, 4, 26015, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
-- 菜单：BOM 管理
(26020, 'BOM 管理', '', 2, 50, 26000, 'bom', 'ep:connection', 'erp-ext/bom/index', 'ErpExtBom', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26021, 'BOM 查询', 'erp-ext:bom:query', 3, 1, 26020, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26022, 'BOM 保存', 'erp-ext:bom:save', 3, 2, 26020, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26023, 'BOM 更新', 'erp-ext:bom:update', 3, 3, 26020, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26024, 'BOM 删除', 'erp-ext:bom:delete', 3, 4, 26020, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26025, 'BOM 导入', 'erp-ext:bom:import', 3, 5, 26020, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
-- 菜单：工艺路线
(26026, '工艺路线', '', 2, 60, 26000, 'routing', 'ep:guide', 'erp-ext/routing/index', 'ErpExtRouting', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26027, '工艺路线查询', 'erp-ext:routing:query', 3, 1, 26026, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26028, '工艺路线保存', 'erp-ext:routing:save', 3, 2, 26026, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26029, '工艺路线更新', 'erp-ext:routing:update', 3, 3, 26026, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(26030, '工艺路线删除', 'erp-ext:routing:delete', 3, 4, 26026, NULL, NULL, NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0')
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
JOIN `system_menu` m ON m.`id` BETWEEN 26000 AND 26030
WHERE r.`code` IN ('super_admin', 'tenant_admin')
  AND r.`deleted` = b'0'
  AND m.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id`
      AND rm.`tenant_id` = r.`tenant_id` AND rm.`deleted` = b'0'
  );
