-- 由 scripts/gen_ddl_from_do.py 生成：96 张上游测试 DDL 未覆盖的 mes_ 表

-- 自动生成自 DO（mes_cal_team）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_cal_team` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `calendar_type` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_cal_team_member）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_cal_team_member` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `team_id` bigint DEFAULT NULL,
    `user_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_check_plan）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_check_plan` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `start_date` datetime DEFAULT NULL,
    `end_date` datetime DEFAULT NULL,
    `cycle_type` int DEFAULT NULL,
    `cycle_count` int DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_check_plan_machinery）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_check_plan_machinery` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `plan_id` bigint DEFAULT NULL,
    `machinery_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_check_plan_subject）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_check_plan_subject` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `plan_id` bigint DEFAULT NULL,
    `subject_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_check_record）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_check_record` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `plan_id` bigint DEFAULT NULL,
    `machinery_id` bigint DEFAULT NULL,
    `check_time` datetime DEFAULT NULL,
    `user_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_check_record_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_check_record_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `record_id` bigint DEFAULT NULL,
    `subject_id` bigint DEFAULT NULL,
    `check_status` int DEFAULT NULL,
    `check_result` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_machinery）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_machinery` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `brand` varchar(255) DEFAULT NULL,
    `specification` varchar(255) DEFAULT NULL,
    `machinery_type_id` bigint DEFAULT NULL,
    `workshop_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `last_mainten_time` datetime DEFAULT NULL,
    `last_check_time` datetime DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_machinery_type）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_machinery_type` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `parent_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `sort` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_mainten_record）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_mainten_record` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `plan_id` bigint DEFAULT NULL,
    `machinery_id` bigint DEFAULT NULL,
    `mainten_time` datetime DEFAULT NULL,
    `user_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_mainten_record_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_mainten_record_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `record_id` bigint DEFAULT NULL,
    `subject_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `result` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_repair）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_repair` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `machinery_id` bigint DEFAULT NULL,
    `require_date` datetime DEFAULT NULL,
    `finish_date` datetime DEFAULT NULL,
    `confirm_date` datetime DEFAULT NULL,
    `result` int DEFAULT NULL,
    `accepted_user_id` bigint DEFAULT NULL,
    `confirm_user_id` bigint DEFAULT NULL,
    `source_doc_type` int DEFAULT NULL,
    `source_doc_id` bigint DEFAULT NULL,
    `source_doc_code` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_repair_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_repair_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `repair_id` bigint DEFAULT NULL,
    `subject_id` bigint DEFAULT NULL,
    `malfunction` varchar(255) DEFAULT NULL,
    `malfunction_url` varchar(255) DEFAULT NULL,
    `description` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_dv_subject）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_dv_subject` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `content` varchar(255) DEFAULT NULL,
    `standard` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_client）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_client` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `nickname` varchar(255) DEFAULT NULL,
    `english_name` varchar(255) DEFAULT NULL,
    `description` varchar(255) DEFAULT NULL,
    `logo` varchar(255) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `address` varchar(255) DEFAULT NULL,
    `website` varchar(255) DEFAULT NULL,
    `email` varchar(255) DEFAULT NULL,
    `telephone` varchar(255) DEFAULT NULL,
    `contact1_name` varchar(255) DEFAULT NULL,
    `contact1_telephone` varchar(255) DEFAULT NULL,
    `contact1_email` varchar(255) DEFAULT NULL,
    `contact2_name` varchar(255) DEFAULT NULL,
    `contact2_telephone` varchar(255) DEFAULT NULL,
    `contact2_email` varchar(255) DEFAULT NULL,
    `credit_code` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_item）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_item` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `specification` varchar(255) DEFAULT NULL,
    `unit_measure_id` bigint DEFAULT NULL,
    `item_type_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `safe_stock_flag` tinyint(1) DEFAULT NULL,
    `min_stock` decimal(24,6) DEFAULT NULL,
    `max_stock` decimal(24,6) DEFAULT NULL,
    `high_value` tinyint(1) DEFAULT NULL,
    `batch_flag` tinyint(1) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_item_batch_config）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_item_batch_config` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `item_id` bigint DEFAULT NULL,
    `produce_date_flag` tinyint(1) DEFAULT NULL,
    `expire_date_flag` tinyint(1) DEFAULT NULL,
    `receipt_date_flag` tinyint(1) DEFAULT NULL,
    `vendor_flag` tinyint(1) DEFAULT NULL,
    `client_flag` tinyint(1) DEFAULT NULL,
    `sales_order_code_flag` tinyint(1) DEFAULT NULL,
    `purchase_order_code_flag` tinyint(1) DEFAULT NULL,
    `work_order_flag` tinyint(1) DEFAULT NULL,
    `task_flag` tinyint(1) DEFAULT NULL,
    `workstation_flag` tinyint(1) DEFAULT NULL,
    `tool_flag` tinyint(1) DEFAULT NULL,
    `mold_flag` tinyint(1) DEFAULT NULL,
    `lot_number_flag` tinyint(1) DEFAULT NULL,
    `quality_status_flag` tinyint(1) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_item_type）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_item_type` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `parent_id` bigint DEFAULT NULL,
    `item_or_product` varchar(255) DEFAULT NULL,
    `sort` int DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_product_bom）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_product_bom` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `item_id` bigint DEFAULT NULL,
    `bom_item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_product_sip）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_product_sip` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `item_id` bigint DEFAULT NULL,
    `sort` int DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `title` varchar(255) DEFAULT NULL,
    `description` varchar(255) DEFAULT NULL,
    `url` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_product_sop）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_product_sop` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `item_id` bigint DEFAULT NULL,
    `sort` int DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `title` varchar(255) DEFAULT NULL,
    `description` varchar(255) DEFAULT NULL,
    `url` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_unit_measure）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_unit_measure` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `primary_flag` tinyint(1) DEFAULT NULL,
    `primary_id` bigint DEFAULT NULL,
    `change_rate` decimal(24,6) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_vendor）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_vendor` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `nickname` varchar(255) DEFAULT NULL,
    `english_name` varchar(255) DEFAULT NULL,
    `description` varchar(255) DEFAULT NULL,
    `logo` varchar(255) DEFAULT NULL,
    `level` varchar(255) DEFAULT NULL,
    `score` int DEFAULT NULL,
    `address` varchar(255) DEFAULT NULL,
    `website` varchar(255) DEFAULT NULL,
    `email` varchar(255) DEFAULT NULL,
    `telephone` varchar(255) DEFAULT NULL,
    `contact1_name` varchar(255) DEFAULT NULL,
    `contact1_telephone` varchar(255) DEFAULT NULL,
    `contact1_email` varchar(255) DEFAULT NULL,
    `contact2_name` varchar(255) DEFAULT NULL,
    `contact2_telephone` varchar(255) DEFAULT NULL,
    `contact2_email` varchar(255) DEFAULT NULL,
    `credit_code` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_workshop）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_workshop` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `area` decimal(24,6) DEFAULT NULL,
    `charge_user_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_workstation）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_workstation` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `address` varchar(255) DEFAULT NULL,
    `workshop_id` bigint DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_workstation_machine）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_workstation_machine` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `workstation_id` bigint DEFAULT NULL,
    `machinery_id` bigint DEFAULT NULL,
    `quantity` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_workstation_tool）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_workstation_tool` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `workstation_id` bigint DEFAULT NULL,
    `tool_type_id` bigint DEFAULT NULL,
    `quantity` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_md_workstation_worker）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_md_workstation_worker` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `workstation_id` bigint DEFAULT NULL,
    `post_id` bigint DEFAULT NULL,
    `quantity` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_andon_config）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_andon_config` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `reason` varchar(255) DEFAULT NULL,
    `level` int DEFAULT NULL,
    `handler_role_id` bigint DEFAULT NULL,
    `handler_user_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_andon_record）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_andon_record` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `config_id` bigint DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `user_id` bigint DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `reason` varchar(255) DEFAULT NULL,
    `level` int DEFAULT NULL,
    `status` int DEFAULT NULL,
    `handle_time` datetime DEFAULT NULL,
    `handler_user_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_card）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_card` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `transfered_quantity` decimal(24,6) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_card_process）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_card_process` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `card_id` bigint DEFAULT NULL,
    `sort` int DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `input_time` datetime DEFAULT NULL,
    `output_time` datetime DEFAULT NULL,
    `input_quantity` decimal(24,6) DEFAULT NULL,
    `output_quantity` decimal(24,6) DEFAULT NULL,
    `unqualified_quantity` decimal(24,6) DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `user_id` bigint DEFAULT NULL,
    `ipqc_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_process）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_process` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `attention` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_process_content）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_process_content` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `process_id` bigint DEFAULT NULL,
    `sort` int DEFAULT NULL,
    `content` varchar(255) DEFAULT NULL,
    `device` varchar(255) DEFAULT NULL,
    `material` varchar(255) DEFAULT NULL,
    `doc_url` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_route）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_route` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `description` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_route_product）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_route_product` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `route_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` int DEFAULT NULL,
    `production_time` decimal(24,6) DEFAULT NULL,
    `time_unit_type` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_route_product_bom）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_route_product_bom` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `route_id` bigint DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `product_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_task_issue）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_task_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `task_id` bigint DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `source_doc_type` varchar(255) DEFAULT NULL,
    `source_doc_id` bigint DEFAULT NULL,
    `source_line_id` bigint DEFAULT NULL,
    `source_doc_code` varchar(255) DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `unit_measure_id` bigint DEFAULT NULL,
    `issued_quantity` decimal(24,6) DEFAULT NULL,
    `available_quantity` decimal(24,6) DEFAULT NULL,
    `used_quantity` decimal(24,6) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_work_order_bom）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_work_order_bom` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `work_order_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_work_record）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_work_record` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `type` int DEFAULT NULL,
    `clock_in_time` datetime DEFAULT NULL,
    `clock_out_time` datetime DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_pro_work_record_log）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_pro_work_record_log` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `type` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_defect）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_defect` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `level` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_defect_record）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_defect_record` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `qc_type` int DEFAULT NULL,
    `qc_id` bigint DEFAULT NULL,
    `line_id` bigint DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `level` int DEFAULT NULL,
    `quantity` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_indicator）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_indicator` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `tool` varchar(255) DEFAULT NULL,
    `result_type` int DEFAULT NULL,
    `result_specification` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_indicator_result_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_indicator_result_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `result_id` bigint DEFAULT NULL,
    `indicator_id` bigint DEFAULT NULL,
    `value` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_ipqc_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_ipqc_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `ipqc_id` bigint DEFAULT NULL,
    `indicator_id` bigint DEFAULT NULL,
    `tool` varchar(255) DEFAULT NULL,
    `check_method` varchar(255) DEFAULT NULL,
    `standard_value` decimal(24,6) DEFAULT NULL,
    `unit_measure_id` bigint DEFAULT NULL,
    `max_threshold` decimal(24,6) DEFAULT NULL,
    `min_threshold` decimal(24,6) DEFAULT NULL,
    `critical_quantity` int DEFAULT NULL,
    `major_quantity` int DEFAULT NULL,
    `minor_quantity` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_iqc_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_iqc_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `iqc_id` bigint DEFAULT NULL,
    `indicator_id` bigint DEFAULT NULL,
    `tool` varchar(255) DEFAULT NULL,
    `check_method` varchar(255) DEFAULT NULL,
    `standard_value` decimal(24,6) DEFAULT NULL,
    `unit_measure_id` bigint DEFAULT NULL,
    `max_threshold` decimal(24,6) DEFAULT NULL,
    `min_threshold` decimal(24,6) DEFAULT NULL,
    `critical_quantity` int DEFAULT NULL,
    `major_quantity` int DEFAULT NULL,
    `minor_quantity` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_oqc_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_oqc_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `oqc_id` bigint DEFAULT NULL,
    `indicator_id` bigint DEFAULT NULL,
    `tool` varchar(255) DEFAULT NULL,
    `check_method` varchar(255) DEFAULT NULL,
    `standard_value` decimal(24,6) DEFAULT NULL,
    `unit_measure_id` bigint DEFAULT NULL,
    `max_threshold` decimal(24,6) DEFAULT NULL,
    `min_threshold` decimal(24,6) DEFAULT NULL,
    `critical_quantity` int DEFAULT NULL,
    `major_quantity` int DEFAULT NULL,
    `minor_quantity` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_rqc_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_rqc_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `rqc_id` bigint DEFAULT NULL,
    `indicator_id` bigint DEFAULT NULL,
    `tool` varchar(255) DEFAULT NULL,
    `check_method` varchar(255) DEFAULT NULL,
    `standard_value` decimal(24,6) DEFAULT NULL,
    `unit_measure_id` bigint DEFAULT NULL,
    `max_threshold` decimal(24,6) DEFAULT NULL,
    `min_threshold` decimal(24,6) DEFAULT NULL,
    `critical_quantity` int DEFAULT NULL,
    `major_quantity` int DEFAULT NULL,
    `minor_quantity` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_template_indicator）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_template_indicator` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `template_id` bigint DEFAULT NULL,
    `indicator_id` bigint DEFAULT NULL,
    `check_method` varchar(255) DEFAULT NULL,
    `standard_value` decimal(24,6) DEFAULT NULL,
    `unit_measure_id` bigint DEFAULT NULL,
    `threshold_max` decimal(24,6) DEFAULT NULL,
    `threshold_min` decimal(24,6) DEFAULT NULL,
    `doc_url` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_qc_template_item）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_qc_template_item` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `template_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity_check` int DEFAULT NULL,
    `quantity_unqualified` int DEFAULT NULL,
    `critical_rate` decimal(24,6) DEFAULT NULL,
    `major_rate` decimal(24,6) DEFAULT NULL,
    `minor_rate` decimal(24,6) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_tm_tool）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_tm_tool` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `brand` varchar(255) DEFAULT NULL,
    `specification` varchar(255) DEFAULT NULL,
    `tool_type_id` bigint DEFAULT NULL,
    `quantity` int DEFAULT NULL,
    `available_quantity` int DEFAULT NULL,
    `mainten_type` int DEFAULT NULL,
    `next_mainten_period` int DEFAULT NULL,
    `next_mainten_date` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_tm_tool_type）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_tm_tool_type` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `code_flag` tinyint(1) DEFAULT NULL,
    `mainten_type` int DEFAULT NULL,
    `mainten_period` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_arrival_notice_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_arrival_notice_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `notice_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `arrival_quantity` decimal(24,6) DEFAULT NULL,
    `qualified_quantity` decimal(24,6) DEFAULT NULL,
    `iqc_check_flag` tinyint(1) DEFAULT NULL,
    `iqc_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_barcode）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_barcode` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `config_id` bigint DEFAULT NULL,
    `format` int DEFAULT NULL,
    `biz_type` int DEFAULT NULL,
    `content` varchar(255) DEFAULT NULL,
    `biz_id` bigint DEFAULT NULL,
    `biz_code` varchar(255) DEFAULT NULL,
    `biz_name` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_misc_issue）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_misc_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `source_doc_type` varchar(255) DEFAULT NULL,
    `source_doc_id` bigint DEFAULT NULL,
    `source_doc_code` varchar(255) DEFAULT NULL,
    `issue_date` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_misc_issue_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_misc_issue_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `issue_id` bigint DEFAULT NULL,
    `line_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_misc_issue_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_misc_issue_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `issue_id` bigint DEFAULT NULL,
    `source_doc_line_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_misc_receipt）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_misc_receipt` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `source_doc_type` varchar(255) DEFAULT NULL,
    `source_doc_id` bigint DEFAULT NULL,
    `source_doc_code` varchar(255) DEFAULT NULL,
    `receipt_date` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_misc_receipt_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_misc_receipt_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `receipt_id` bigint DEFAULT NULL,
    `line_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_misc_receipt_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_misc_receipt_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `receipt_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_outsource_issue）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `vendor_id` bigint DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `issue_date` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_outsource_issue_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_issue_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `line_id` bigint DEFAULT NULL,
    `issue_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_outsource_issue_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_issue_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `issue_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_outsource_receipt_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_receipt_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `line_id` bigint DEFAULT NULL,
    `receipt_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_outsource_receipt_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_receipt_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `receipt_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `production_date` datetime DEFAULT NULL,
    `expire_date` datetime DEFAULT NULL,
    `lot_number` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `iqc_id` bigint DEFAULT NULL,
    `iqc_check_flag` tinyint(1) DEFAULT NULL,
    `quality_status` int DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_package）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_package` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `parent_id` bigint DEFAULT NULL,
    `package_date` datetime DEFAULT NULL,
    `sales_order_code` varchar(255) DEFAULT NULL,
    `invoice_code` varchar(255) DEFAULT NULL,
    `client_id` bigint DEFAULT NULL,
    `length` decimal(24,6) DEFAULT NULL,
    `width` decimal(24,6) DEFAULT NULL,
    `height` decimal(24,6) DEFAULT NULL,
    `size_unit_id` bigint DEFAULT NULL,
    `net_weight` decimal(24,6) DEFAULT NULL,
    `gross_weight` decimal(24,6) DEFAULT NULL,
    `weight_unit_id` bigint DEFAULT NULL,
    `inspector_user_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_package_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_package_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `package_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `expire_date` datetime DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_product_issue）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_product_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `task_id` bigint DEFAULT NULL,
    `issue_date` datetime DEFAULT NULL,
    `required_time` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_product_issue_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_product_issue_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `issue_id` bigint DEFAULT NULL,
    `line_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_product_issue_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_product_issue_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `issue_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_product_receipt）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_product_receipt` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `receipt_date` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_product_receipt_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_product_receipt_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `line_id` bigint DEFAULT NULL,
    `receipt_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_product_receipt_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_product_receipt_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `receipt_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_product_sales）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_product_sales` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `client_id` bigint DEFAULT NULL,
    `sales_order_code` varchar(255) DEFAULT NULL,
    `notice_id` bigint DEFAULT NULL,
    `sales_date` datetime DEFAULT NULL,
    `contact_name` varchar(255) DEFAULT NULL,
    `contact_telephone` varchar(255) DEFAULT NULL,
    `contact_address` varchar(255) DEFAULT NULL,
    `carrier` varchar(255) DEFAULT NULL,
    `shipping_number` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_return_issue）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_return_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `type` int DEFAULT NULL,
    `return_date` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_return_issue_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_return_issue_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `issue_id` bigint DEFAULT NULL,
    `line_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_return_sales）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_return_sales` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `sales_order_code` varchar(255) DEFAULT NULL,
    `client_id` bigint DEFAULT NULL,
    `return_date` datetime DEFAULT NULL,
    `return_reason` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_return_sales_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_return_sales_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `return_id` bigint DEFAULT NULL,
    `line_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_return_vendor）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_return_vendor` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `purchase_order_code` varchar(255) DEFAULT NULL,
    `vendor_id` bigint DEFAULT NULL,
    `return_date` datetime DEFAULT NULL,
    `return_reason` varchar(255) DEFAULT NULL,
    `transport_code` varchar(255) DEFAULT NULL,
    `transport_telephone` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_return_vendor_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_return_vendor_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `return_id` bigint DEFAULT NULL,
    `line_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_return_vendor_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_return_vendor_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `return_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_sales_notice）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_sales_notice` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `sales_order_code` varchar(255) DEFAULT NULL,
    `client_id` bigint DEFAULT NULL,
    `sales_date` datetime DEFAULT NULL,
    `recipient_name` varchar(255) DEFAULT NULL,
    `recipient_telephone` varchar(255) DEFAULT NULL,
    `recipient_address` varchar(255) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_sales_notice_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_sales_notice_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `notice_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `oqc_check_flag` tinyint(1) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_sn）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_sn` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `uuid` varchar(255) DEFAULT NULL,
    `code` varchar(255) DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_stock_taking_plan）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_plan` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `start_time` datetime DEFAULT NULL,
    `end_time` datetime DEFAULT NULL,
    `blind_flag` tinyint(1) DEFAULT NULL,
    `frozen` tinyint(1) DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_stock_taking_plan_param）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_plan_param` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `plan_id` bigint DEFAULT NULL,
    `type` int DEFAULT NULL,
    `value_id` bigint DEFAULT NULL,
    `value_code` varchar(255) DEFAULT NULL,
    `value_name` varchar(255) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_stock_taking_task）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_task` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `taking_date` datetime DEFAULT NULL,
    `type` int DEFAULT NULL,
    `user_id` bigint DEFAULT NULL,
    `plan_id` bigint DEFAULT NULL,
    `blind_flag` tinyint(1) DEFAULT NULL,
    `frozen` tinyint(1) DEFAULT NULL,
    `start_time` datetime DEFAULT NULL,
    `end_time` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_stock_taking_task_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_task_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `task_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `taking_quantity` decimal(24,6) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_stock_taking_task_result）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_task_result` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `task_id` bigint DEFAULT NULL,
    `line_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `taking_quantity` decimal(24,6) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_transfer）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_transfer` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `delivery_flag` tinyint(1) DEFAULT NULL,
    `recipient_name` varchar(255) DEFAULT NULL,
    `recipient_telephone` varchar(255) DEFAULT NULL,
    `destination_address` varchar(255) DEFAULT NULL,
    `carrier` varchar(255) DEFAULT NULL,
    `shipping_number` varchar(255) DEFAULT NULL,
    `confirm_flag` tinyint(1) DEFAULT NULL,
    `transfer_date` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_transfer_detail）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_transfer_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `line_id` bigint DEFAULT NULL,
    `transfer_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `to_warehouse_id` bigint DEFAULT NULL,
    `to_location_id` bigint DEFAULT NULL,
    `to_area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_transfer_line）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_transfer_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `transfer_id` bigint DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(24,6) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `from_warehouse_id` bigint DEFAULT NULL,
    `from_location_id` bigint DEFAULT NULL,
    `from_area_id` bigint DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_warehouse）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_warehouse` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `address` varchar(255) DEFAULT NULL,
    `area` decimal(24,6) DEFAULT NULL,
    `charge_user_id` bigint DEFAULT NULL,
    `frozen` tinyint(1) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_warehouse_area）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_warehouse_area` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area` decimal(24,6) DEFAULT NULL,
    `max_load` decimal(24,6) DEFAULT NULL,
    `position_x` int DEFAULT NULL,
    `position_y` int DEFAULT NULL,
    `position_z` int DEFAULT NULL,
    `status` int DEFAULT NULL,
    `frozen` tinyint(1) DEFAULT NULL,
    `allow_item_mixing` tinyint(1) DEFAULT NULL,
    `allow_batch_mixing` tinyint(1) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 自动生成自 DO（mes_wm_warehouse_location）：类型/长度为推断值
CREATE TABLE IF NOT EXISTS `mes_wm_warehouse_location` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(255) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `area` decimal(24,6) DEFAULT NULL,
    `frozen` tinyint(1) DEFAULT NULL,
    `remark` varchar(255) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint(1) NOT NULL DEFAULT 0,
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
