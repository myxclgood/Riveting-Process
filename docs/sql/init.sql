-- 铆接工艺编辑与ITP质量计划控制系统 - 数据库初始化脚本
-- Author: Riveting System
-- Date: 2024-01-01

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 工艺卡表
-- ----------------------------
DROP TABLE IF EXISTS `process_card`;
CREATE TABLE `process_card` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `card_code` VARCHAR(50) NOT NULL COMMENT '工艺卡编号',
  `card_name` VARCHAR(200) NOT NULL COMMENT '工艺卡名称',
  `version` VARCHAR(20) NOT NULL DEFAULT 'V1.0' COMMENT '版本号',
  `product_model` VARCHAR(100) COMMENT '产品型号',
  `product_name` VARCHAR(200) COMMENT '产品名称',
  `applicable_scope` VARCHAR(500) COMMENT '适用范围',
  `applicable_workshop` VARCHAR(200) COMMENT '适用车间',
  `process_type` TINYINT(2) DEFAULT 1 COMMENT '工艺类型(1-铆接 2-焊接 3-装配)',
  `status` TINYINT(2) DEFAULT 0 COMMENT '状态(0-草稿 1-待审核 2-已审核 3-已发布 4-已作废)',
  `compiler` VARCHAR(50) COMMENT '编制人',
  `compile_date` VARCHAR(20) COMMENT '编制日期',
  `reviewer` VARCHAR(50) COMMENT '审核人',
  `review_date` VARCHAR(20) COMMENT '审核日期',
  `approver` VARCHAR(50) COMMENT '批准人',
  `approve_date` VARCHAR(20) COMMENT '批准日期',
  `locked` TINYINT(1) DEFAULT 0 COMMENT '是否锁定(0-否 1-是)',
  `lock_by` VARCHAR(50) COMMENT '锁定人',
  `lock_time` VARCHAR(30) COMMENT '锁定时间',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_card_code` (`card_code`),
  KEY `idx_product_model` (`product_model`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工艺卡表';

-- ----------------------------
-- 2. 工序表
-- ----------------------------
DROP TABLE IF EXISTS `process_step`;
CREATE TABLE `process_step` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `card_id` BIGINT(20) NOT NULL COMMENT '工艺卡ID',
  `step_code` VARCHAR(50) NOT NULL COMMENT '工序编号',
  `step_name` VARCHAR(200) NOT NULL COMMENT '工序名称',
  `step_type` VARCHAR(50) COMMENT '工序类型',
  `step_order` INT(5) NOT NULL COMMENT '工序序号',
  `step_description` TEXT COMMENT '工序描述',
  `operation_requirement` TEXT COMMENT '操作要求',
  `pre_step_id` BIGINT(20) COMMENT '前置工序ID',
  `is_key_step` TINYINT(1) DEFAULT 0 COMMENT '是否关键工序(0-否 1-是)',
  `is_parallel` TINYINT(1) DEFAULT 0 COMMENT '是否并行工序(0-否 1-是)',
  `standard_time` DECIMAL(10,2) COMMENT '单件工时(分钟)',
  `prepare_time` DECIMAL(10,2) COMMENT '准备时间(分钟)',
  `skill_requirement` VARCHAR(500) COMMENT '技能要求',
  `personnel_count` INT(3) COMMENT '人数要求',
  `status` TINYINT(2) DEFAULT 0 COMMENT '状态(0-草稿 1-生效)',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_card_id` (`card_id`),
  KEY `idx_step_code` (`step_code`),
  KEY `idx_step_order` (`step_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工序表';

-- ----------------------------
-- 3. 工序参数表
-- ----------------------------
DROP TABLE IF EXISTS `step_parameter`;
CREATE TABLE `step_parameter` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `step_id` BIGINT(20) NOT NULL COMMENT '工序ID',
  `param_type` TINYINT(2) NOT NULL COMMENT '参数类型(1-铆接参数 2-工艺参数 3-质量要求)',
  `param_name` VARCHAR(100) NOT NULL COMMENT '参数名称',
  `param_code` VARCHAR(50) COMMENT '参数编码',
  `param_value` VARCHAR(200) COMMENT '参数值',
  `param_unit` VARCHAR(20) COMMENT '参数单位',
  `standard_value` VARCHAR(100) COMMENT '标准值',
  `upper_limit` VARCHAR(100) COMMENT '上限值',
  `lower_limit` VARCHAR(100) COMMENT '下限值',
  `required` TINYINT(1) DEFAULT 0 COMMENT '是否必填(0-否 1-是)',
  `param_description` VARCHAR(500) COMMENT '参数说明',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_step_id` (`step_id`),
  KEY `idx_param_type` (`param_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工序参数表';

-- ----------------------------
-- 4. ITP质量计划表
-- ----------------------------
DROP TABLE IF EXISTS `itp_plan`;
CREATE TABLE `itp_plan` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `itp_code` VARCHAR(50) NOT NULL COMMENT 'ITP编号',
  `itp_name` VARCHAR(200) NOT NULL COMMENT 'ITP名称',
  `version` VARCHAR(20) NOT NULL DEFAULT 'V1.0' COMMENT '版本号',
  `card_id` BIGINT(20) COMMENT '关联工艺卡ID',
  `card_code` VARCHAR(50) COMMENT '关联工艺卡编号',
  `product_model` VARCHAR(100) COMMENT '产品型号',
  `product_name` VARCHAR(200) COMMENT '产品名称',
  `applicable_scope` VARCHAR(500) COMMENT '适用范围',
  `quality_standard` VARCHAR(500) COMMENT '质量标准',
  `status` TINYINT(2) DEFAULT 0 COMMENT '状态(0-草稿 1-待审核 2-已审核 3-已发布 4-已作废)',
  `compiler` VARCHAR(50) COMMENT '编制人',
  `compile_date` VARCHAR(20) COMMENT '编制日期',
  `reviewer` VARCHAR(50) COMMENT '审核人',
  `review_date` VARCHAR(20) COMMENT '审核日期',
  `approver` VARCHAR(50) COMMENT '批准人',
  `approve_date` VARCHAR(20) COMMENT '批准日期',
  `locked` TINYINT(1) DEFAULT 0 COMMENT '是否锁定(0-否 1-是)',
  `lock_by` VARCHAR(50) COMMENT '锁定人',
  `lock_time` VARCHAR(30) COMMENT '锁定时间',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_itp_code` (`itp_code`),
  KEY `idx_card_id` (`card_id`),
  KEY `idx_product_model` (`product_model`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ITP质量计划表';

-- ----------------------------
-- 5. 检验点表
-- ----------------------------
DROP TABLE IF EXISTS `inspection_point`;
CREATE TABLE `inspection_point` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `itp_id` BIGINT(20) NOT NULL COMMENT 'ITP计划ID',
  `step_id` BIGINT(20) COMMENT '关联工序ID',
  `point_code` VARCHAR(50) NOT NULL COMMENT '检验点编号',
  `point_name` VARCHAR(200) NOT NULL COMMENT '检验点名称',
  `inspection_stage` VARCHAR(10) NOT NULL COMMENT '检验阶段(H-停工待检 W-见证点 R-常规检验)',
  `inspection_timing` TINYINT(2) NOT NULL COMMENT '检验时机(1-工序前 2-工序中 3-工序后)',
  `inspection_type` TINYINT(2) NOT NULL COMMENT '检验类型(1-首件检验 2-过程检验 3-末件检验)',
  `inspection_frequency` VARCHAR(100) COMMENT '检验频次',
  `inspection_method` VARCHAR(500) COMMENT '检验方法',
  `inspection_requirement` TEXT COMMENT '检验要求',
  `self_inspection` TINYINT(1) DEFAULT 0 COMMENT '操作者自检(0-否 1-是)',
  `inspector_check` TINYINT(1) DEFAULT 0 COMMENT '检验员专检(0-否 1-是)',
  `qe_check` TINYINT(1) DEFAULT 0 COMMENT '质量工程师检验(0-否 1-是)',
  `customer_witness` TINYINT(1) DEFAULT 0 COMMENT '客户见证(0-否 1-是)',
  `point_order` INT(5) NOT NULL COMMENT '检验点序号',
  `status` TINYINT(2) DEFAULT 0 COMMENT '状态(0-草稿 1-生效)',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_itp_id` (`itp_id`),
  KEY `idx_step_id` (`step_id`),
  KEY `idx_point_order` (`point_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验点表';

-- ----------------------------
-- 6. 检验项目表
-- ----------------------------
DROP TABLE IF EXISTS `inspection_item`;
CREATE TABLE `inspection_item` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `point_id` BIGINT(20) NOT NULL COMMENT '检验点ID',
  `item_code` VARCHAR(50) NOT NULL COMMENT '检验项目编号',
  `item_name` VARCHAR(200) NOT NULL COMMENT '检验项目名称',
  `item_content` TEXT COMMENT '检验内容',
  `inspection_method` VARCHAR(500) COMMENT '检验方法',
  `inspection_standard` VARCHAR(500) COMMENT '检验标准',
  `technical_requirement` TEXT COMMENT '技术要求',
  `acceptance_criteria` TEXT COMMENT '合格标准',
  `rejection_criteria` TEXT COMMENT '不合格判定',
  `inspection_equipment` VARCHAR(200) COMMENT '检验设备',
  `sampling_plan` VARCHAR(200) COMMENT '抽样方案',
  `item_order` INT(5) NOT NULL COMMENT '项目序号',
  `is_key_item` TINYINT(1) DEFAULT 0 COMMENT '是否关键项(0-否 1-是)',
  `status` TINYINT(2) DEFAULT 0 COMMENT '状态(0-草稿 1-生效)',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_point_id` (`point_id`),
  KEY `idx_item_order` (`item_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验项目表';

-- ----------------------------
-- 7. 生产任务表
-- ----------------------------
DROP TABLE IF EXISTS `production_task`;
CREATE TABLE `production_task` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_code` VARCHAR(50) NOT NULL COMMENT '任务编号',
  `task_name` VARCHAR(200) NOT NULL COMMENT '任务名称',
  `card_id` BIGINT(20) NOT NULL COMMENT '关联工艺卡ID',
  `card_code` VARCHAR(50) COMMENT '关联工艺卡编号',
  `itp_id` BIGINT(20) COMMENT '关联ITP计划ID',
  `itp_code` VARCHAR(50) COMMENT '关联ITP计划编号',
  `product_model` VARCHAR(100) COMMENT '产品型号',
  `product_name` VARCHAR(200) COMMENT '产品名称',
  `quantity` INT(10) NOT NULL COMMENT '生产数量',
  `completed_quantity` INT(10) DEFAULT 0 COMMENT '已完成数量',
  `qualified_quantity` INT(10) DEFAULT 0 COMMENT '合格数量',
  `unqualified_quantity` INT(10) DEFAULT 0 COMMENT '不合格数量',
  `plan_start_time` DATETIME COMMENT '计划开始时间',
  `plan_end_time` DATETIME COMMENT '计划完成时间',
  `actual_start_time` DATETIME COMMENT '实际开始时间',
  `actual_end_time` DATETIME COMMENT '实际完成时间',
  `workshop` VARCHAR(100) COMMENT '分配车间',
  `team` VARCHAR(100) COMMENT '分配班组',
  `leader` VARCHAR(50) COMMENT '负责人',
  `status` TINYINT(2) DEFAULT 0 COMMENT '状态(0-未开始 1-进行中 2-已暂停 3-已完成 4-已取消)',
  `priority` TINYINT(2) DEFAULT 2 COMMENT '优先级(1-低 2-中 3-高)',
  `progress` INT(3) DEFAULT 0 COMMENT '完成进度(%)',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_code` (`task_code`),
  KEY `idx_card_id` (`card_id`),
  KEY `idx_itp_id` (`itp_id`),
  KEY `idx_status` (`status`),
  KEY `idx_plan_start_time` (`plan_start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产任务表';

-- ----------------------------
-- 8. 执行记录表
-- ----------------------------
DROP TABLE IF EXISTS `execution_record`;
CREATE TABLE `execution_record` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` BIGINT(20) NOT NULL COMMENT '生产任务ID',
  `step_id` BIGINT(20) NOT NULL COMMENT '工序ID',
  `step_code` VARCHAR(50) COMMENT '工序编号',
  `step_name` VARCHAR(200) COMMENT '工序名称',
  `executor` VARCHAR(50) COMMENT '执行人',
  `executor_id` BIGINT(20) COMMENT '执行人员ID',
  `start_time` DATETIME COMMENT '开始时间',
  `end_time` DATETIME COMMENT '结束时间',
  `actual_time` INT(10) COMMENT '实际用时(分钟)',
  `equipment` VARCHAR(200) COMMENT '使用设备',
  `tools` VARCHAR(500) COMMENT '使用工具',
  `parameter_data` TEXT COMMENT '工艺参数记录(JSON)',
  `quantity` INT(10) COMMENT '执行数量',
  `qualified_quantity` INT(10) COMMENT '合格数量',
  `unqualified_quantity` INT(10) COMMENT '不合格数量',
  `result` TINYINT(2) COMMENT '执行结果(1-合格 2-不合格)',
  `abnormal_situation` TEXT COMMENT '异常情况',
  `status` TINYINT(2) DEFAULT 1 COMMENT '状态(1-进行中 2-已完成)',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_step_id` (`step_id`),
  KEY `idx_executor_id` (`executor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='执行记录表';

-- ----------------------------
-- 9. 检验记录表
-- ----------------------------
DROP TABLE IF EXISTS `inspection_record`;
CREATE TABLE `inspection_record` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` BIGINT(20) NOT NULL COMMENT '生产任务ID',
  `execution_id` BIGINT(20) COMMENT '执行记录ID',
  `point_id` BIGINT(20) NOT NULL COMMENT '检验点ID',
  `item_id` BIGINT(20) NOT NULL COMMENT '检验项目ID',
  `point_code` VARCHAR(50) COMMENT '检验点编号',
  `item_code` VARCHAR(50) COMMENT '检验项目编号',
  `inspector` VARCHAR(50) COMMENT '检验人',
  `inspector_id` BIGINT(20) COMMENT '检验人员ID',
  `inspection_time` DATETIME COMMENT '检验时间',
  `inspection_quantity` INT(10) COMMENT '检验数量',
  `qualified_quantity` INT(10) COMMENT '合格数量',
  `unqualified_quantity` INT(10) COMMENT '不合格数量',
  `inspection_data` TEXT COMMENT '检验数据(JSON)',
  `result` TINYINT(2) COMMENT '检验结果(1-合格 2-不合格 3-让步接收)',
  `defect_description` TEXT COMMENT '不合格描述',
  `handle_method` TINYINT(2) COMMENT '处理方式(1-返工 2-返修 3-让步接收 4-报废)',
  `handle_description` TEXT COMMENT '处理说明',
  `inspection_equipment` VARCHAR(200) COMMENT '检验设备',
  `witness` VARCHAR(50) COMMENT '见证人',
  `reviewer` VARCHAR(50) COMMENT '审核人',
  `review_time` DATETIME COMMENT '审核时间',
  `status` TINYINT(2) DEFAULT 1 COMMENT '状态(1-待检验 2-已检验 3-已审核)',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_execution_id` (`execution_id`),
  KEY `idx_point_id` (`point_id`),
  KEY `idx_item_id` (`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验记录表';

-- ----------------------------
-- 10. 审批流程表
-- ----------------------------
DROP TABLE IF EXISTS `approval_flow`;
CREATE TABLE `approval_flow` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `flow_code` VARCHAR(50) NOT NULL COMMENT '流程编号',
  `flow_name` VARCHAR(200) NOT NULL COMMENT '流程名称',
  `flow_type` TINYINT(2) NOT NULL COMMENT '流程类型(1-工艺卡审批 2-ITP审批 3-规程审批)',
  `business_id` BIGINT(20) NOT NULL COMMENT '业务ID',
  `business_code` VARCHAR(50) COMMENT '业务编号',
  `current_node` INT(5) DEFAULT 1 COMMENT '当前节点',
  `total_node` INT(5) COMMENT '总节点数',
  `status` TINYINT(2) DEFAULT 1 COMMENT '状态(1-审批中 2-已通过 3-已驳回 4-已撤回)',
  `submit_by` VARCHAR(50) COMMENT '提交人',
  `submit_time` DATETIME COMMENT '提交时间',
  `complete_time` DATETIME COMMENT '完成时间',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_business_id` (`business_id`),
  KEY `idx_flow_type` (`flow_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程表';

-- ----------------------------
-- 11. 审批节点表
-- ----------------------------
DROP TABLE IF EXISTS `approval_node`;
CREATE TABLE `approval_node` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `flow_id` BIGINT(20) NOT NULL COMMENT '流程ID',
  `node_order` INT(5) NOT NULL COMMENT '节点顺序',
  `node_name` VARCHAR(100) NOT NULL COMMENT '节点名称',
  `approver` VARCHAR(50) COMMENT '审批人',
  `approver_id` BIGINT(20) COMMENT '审批人ID',
  `approve_time` DATETIME COMMENT '审批时间',
  `approve_result` TINYINT(2) COMMENT '审批结果(1-通过 2-驳回)',
  `approve_opinion` TEXT COMMENT '审批意见',
  `status` TINYINT(2) DEFAULT 1 COMMENT '状态(1-待审批 2-已审批 3-已跳过)',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_flow_id` (`flow_id`),
  KEY `idx_approver_id` (`approver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点表';

-- ----------------------------
-- 12. 集成事件表
-- ----------------------------
DROP TABLE IF EXISTS `integration_event`;
CREATE TABLE `integration_event` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `event_type` VARCHAR(50) NOT NULL COMMENT '事件类型(PROCESS_CARD_PUBLISH, ITP_PLAN_PUBLISH)',
  `business_id` BIGINT(20) NOT NULL COMMENT '业务ID(工艺卡ID或ITP计划ID)',
  `business_code` VARCHAR(50) COMMENT '业务编号',
  `payload` TEXT COMMENT '推送数据载荷(JSON)',
  `target_system` VARCHAR(50) DEFAULT 'PRODUCTION_SYSTEM' COMMENT '目标系统',
  `status` TINYINT(2) DEFAULT 0 COMMENT '状态(0-待推送 1-推送中 2-推送成功 3-推送失败)',
  `retry_count` INT(5) DEFAULT 0 COMMENT '重试次数',
  `max_retry` INT(5) DEFAULT 3 COMMENT '最大重试次数',
  `last_retry_time` DATETIME COMMENT '最后重试时间',
  `next_retry_time` DATETIME COMMENT '下次重试时间',
  `success_time` DATETIME COMMENT '成功时间',
  `error_message` TEXT COMMENT '错误信息',
  `request_url` VARCHAR(500) COMMENT '请求URL',
  `response_code` INT(10) COMMENT '响应状态码',
  `response_body` TEXT COMMENT '响应内容',
  `create_by` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标识(0-未删除 1-已删除)',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_business_id` (`business_id`),
  KEY `idx_event_type` (`event_type`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='集成事件表';

-- ----------------------------
-- 插入示例数据
-- ----------------------------

-- 工艺卡示例数据
INSERT INTO `process_card` (`card_code`, `card_name`, `version`, `product_model`, `product_name`, `applicable_scope`, `applicable_workshop`, `process_type`, `status`, `compiler`, `compile_date`, `create_by`) VALUES
('PC-2024-001', '机身蒙皮铆接工艺卡', 'V1.0', 'C919-01', 'C919客机机身蒙皮', '机身前段蒙皮铆接', '铆接车间一', 1, 0, '张工', '2024-01-01', 'system');

-- ITP计划示例数据
INSERT INTO `itp_plan` (`itp_code`, `itp_name`, `version`, `card_id`, `card_code`, `product_model`, `product_name`, `quality_standard`, `status`, `compiler`, `compile_date`, `create_by`) VALUES
('ITP-2024-001', '机身蒙皮铆接质量检验计划', 'V1.0', 1, 'PC-2024-001', 'C919-01', 'C919客机机身蒙皮', 'GB/T 3190-2020', 0, '李工', '2024-01-01', 'system');

SET FOREIGN_KEY_CHECKS = 1;

-- 初始化完成
SELECT '数据库初始化完成！' AS message;
