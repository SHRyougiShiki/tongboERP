-- 由 scripts/convert_test_ddl.py 从 yudao-module-bpm/src/test/resources/sql/create_tables.sql 转换而来
-- 仅做语法层转换（标识符/自增/datetime/bit/引擎/索引），导入后需用应用接口回归验证

CREATE TABLE IF NOT EXISTS `bpm_user_group` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(63) NOT NULL,
    `description` varchar(255) NOT NULL,
    `status` tinyint NOT NULL,
    `user_ids` varchar(255) NOT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户组';

CREATE TABLE IF NOT EXISTS `bpm_category` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(63) NOT NULL,
    `code` varchar(63) NOT NULL,
    `description` varchar(255) NOT NULL,
    `status` tinyint NOT NULL,
    `sort` int NOT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分类';

CREATE TABLE IF NOT EXISTS `bpm_form` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(63) NOT NULL,
    `status` tinyint NOT NULL,
    `fields` varchar(255) NOT NULL,
    `conf` varchar(255) NOT NULL,
    `remark` varchar(255),
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='动态表单';

CREATE TABLE IF NOT EXISTS `bpm_process_expression` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(63) NOT NULL,
    `status` tinyint NOT NULL,
    `expression` varchar(255) NOT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程表达式';

CREATE TABLE IF NOT EXISTS `bpm_process_listener` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(63) NOT NULL,
    `status` tinyint NOT NULL,
    `type` varchar(30) NOT NULL,
    `event` varchar(30) NOT NULL,
    `value_type` varchar(30) NOT NULL,
    `value` varchar(255) NOT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程监听器';

CREATE TABLE IF NOT EXISTS `bpm_oa_leave` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `type` tinyint NOT NULL,
    `reason` varchar(255) NOT NULL,
    `start_time` datetime NOT NULL,
    `end_time` datetime NOT NULL,
    `day` bigint NOT NULL,
    `status` tinyint NOT NULL,
    `process_instance_id` varchar(64) DEFAULT '',
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='OA 请假申请';
