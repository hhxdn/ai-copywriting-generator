-- AI文案生成小程序数据库设计
-- 数据库名: ai_copywriting

CREATE DATABASE IF NOT EXISTS ai_copywriting DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_copywriting;

-- 1. 用户表
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `openid` VARCHAR(64) NOT NULL COMMENT '微信openid',
  `nickname` VARCHAR(64) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `user_type` TINYINT DEFAULT 0 COMMENT '用户类型:0-免费用户,1-月度会员,2-季度会员,3-年度会员',
  `vip_expire_time` DATETIME DEFAULT NULL COMMENT '会员到期时间',
  `daily_limit` INT DEFAULT 5 COMMENT '每日生成次数限制',
  `daily_used` INT DEFAULT 0 COMMENT '今日已使用次数',
  `total_used` INT DEFAULT 0 COMMENT '累计使用次数',
  `bonus_count` INT DEFAULT 0 COMMENT '赠送次数余额',
  `ad_count_today` INT DEFAULT 0 COMMENT '今日看广告次数',
  `last_ad_time` DATETIME DEFAULT NULL COMMENT '最后看广告时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
  `register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`),
  KEY `idx_user_type` (`user_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 2. 场景分类表
CREATE TABLE `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(32) NOT NULL COMMENT '分类名称',
  `icon` VARCHAR(255) DEFAULT NULL COMMENT '分类图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场景分类表';

-- 3. 文案模板表
CREATE TABLE `template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `title` VARCHAR(128) NOT NULL COMMENT '模板标题',
  `description` VARCHAR(512) DEFAULT NULL COMMENT '模板描述',
  `prompt` TEXT NOT NULL COMMENT 'AI提示词模板',
  `params` JSON DEFAULT NULL COMMENT '模板参数配置(JSON)',
  `example` TEXT DEFAULT NULL COMMENT '示例文案',
  `is_vip` TINYINT DEFAULT 0 COMMENT '是否会员专属:0-否,1-是',
  `use_count` INT DEFAULT 0 COMMENT '使用次数',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_is_vip` (`is_vip`),
  KEY `idx_use_count` (`use_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文案模板表';

-- 4. 生成记录表
CREATE TABLE `generation_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `template_id` BIGINT DEFAULT NULL COMMENT '模板ID(自定义生成为NULL)',
  `generation_type` TINYINT NOT NULL COMMENT '生成类型:1-模板生成,2-自定义生成,3-AI工具',
  `tool_type` VARCHAR(32) DEFAULT NULL COMMENT 'AI工具类型(generation_type=3时)',
  `input_content` TEXT NOT NULL COMMENT '输入内容',
  `output_content` TEXT DEFAULT NULL COMMENT '输出内容',
  `word_count` INT DEFAULT 0 COMMENT '字数',
  `style` VARCHAR(32) DEFAULT NULL COMMENT '文案风格',
  `cost_tokens` INT DEFAULT 0 COMMENT '消耗tokens',
  `cost_time` INT DEFAULT 0 COMMENT '生成耗时(毫秒)',
  `is_favorite` TINYINT DEFAULT 0 COMMENT '是否收藏:0-否,1-是',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0-失败,1-成功',
  `error_msg` VARCHAR(512) DEFAULT NULL COMMENT '错误信息',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_template_id` (`template_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_is_favorite` (`is_favorite`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='生成记录表';

-- 5. 会员订单表
CREATE TABLE `vip_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `plan_type` TINYINT NOT NULL COMMENT '套餐类型:1-月度,2-季度,3-年度',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
  `pay_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '实付金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
  `pay_type` TINYINT DEFAULT NULL COMMENT '支付方式:1-微信支付',
  `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '微信支付交易号',
  `start_time` DATETIME DEFAULT NULL COMMENT '会员开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '会员结束时间',
  `status` TINYINT DEFAULT 0 COMMENT '订单状态:0-待支付,1-已支付,2-已取消,3-已退款',
  `refund_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '退款金额',
  `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间',
  `refund_reason` VARCHAR(512) DEFAULT NULL COMMENT '退款原因',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员订单表';

-- 6. 敏感词表
CREATE TABLE `sensitive_word` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `word` VARCHAR(128) NOT NULL COMMENT '敏感词',
  `category` VARCHAR(32) DEFAULT NULL COMMENT '分类:政治/色情/暴力/违法/广告',
  `level` TINYINT DEFAULT 1 COMMENT '级别:1-低,2-中,3-高',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_word` (`word`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='敏感词表';

-- 7. 系统配置表
CREATE TABLE `system_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `config_key` VARCHAR(64) NOT NULL COMMENT '配置键',
  `config_value` TEXT NOT NULL COMMENT '配置值',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 8. 管理员表
CREATE TABLE `admin` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `username` VARCHAR(64) NOT NULL COMMENT '用户名',
  `password` VARCHAR(128) NOT NULL COMMENT '密码(加密)',
  `real_name` VARCHAR(64) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  `role` VARCHAR(32) DEFAULT 'operator' COMMENT '角色:super_admin/operator/customer_service/analyst',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(64) DEFAULT NULL COMMENT '最后登录IP',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 9. 操作日志表
CREATE TABLE `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `admin_id` BIGINT DEFAULT NULL COMMENT '管理员ID',
  `module` VARCHAR(64) DEFAULT NULL COMMENT '操作模块',
  `operation` VARCHAR(128) DEFAULT NULL COMMENT '操作类型',
  `method` VARCHAR(255) DEFAULT NULL COMMENT '请求方法',
  `params` TEXT DEFAULT NULL COMMENT '请求参数',
  `ip` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
  `cost_time` INT DEFAULT 0 COMMENT '耗时(毫秒)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_admin_id` (`admin_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 初始化数据

-- 插入场景分类
INSERT INTO `category` (`name`, `icon`, `sort`) VALUES
('自媒体', 'icon-media', 1),
('电商', 'icon-shop', 2),
('办公', 'icon-office', 3),
('生活', 'icon-life', 4),
('职场', 'icon-work', 5),
('探店', 'icon-explore', 6);

-- 插入默认管理员(密码: admin123)
INSERT INTO `admin` (`username`, `password`, `real_name`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', 'super_admin');

-- 插入系统配置
INSERT INTO `system_config` (`config_key`, `config_value`, `description`) VALUES
('free_daily_limit', '5', '免费用户每日次数'),
('new_user_bonus', '10', '新用户赠送次数'),
('vip_daily_limit', '200', '会员每日次数'),
('ad_reward_count', '3', '看广告获得次数'),
('ad_daily_limit', '5', '每日看广告上限'),
('vip_month_price', '29.9', '月度会员价格'),
('vip_quarter_price', '68', '季度会员价格'),
('vip_year_price', '198', '年度会员价格');
