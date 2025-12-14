-- 创建数据库
CREATE DATABASE IF NOT EXISTS meeting_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE meeting_db;

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密后）',
    `role` VARCHAR(20) DEFAULT 'user' COMMENT '角色：admin-管理员，user-普通用户',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    INDEX `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入默认管理员账号（用户名：admin，密码：admin123）
INSERT INTO `user` (`username`, `password`, `role`) 
VALUES ('admin', '$2a$10$70vW7ui.TEpTmgSlPW24mee7tyl1Pa5.FIDXQA8PgApuLjQ1igslC', 'admin')
ON DUPLICATE KEY UPDATE `username`=`username`;

-- 创建会议室表
CREATE TABLE IF NOT EXISTS `meeting_room` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(100) NOT NULL COMMENT '会议室名称',
    `location` VARCHAR(255) COMMENT '房号',
    `capacity` INT NOT NULL COMMENT '容纳人数',
    `area` DECIMAL(10,2) COMMENT '面积（平方米）',
    `purpose` VARCHAR(500) COMMENT '用途',
    `equipment` VARCHAR(500) COMMENT '设备（投影仪、白板等）',
    `description` TEXT COMMENT '描述',
    `status` INT DEFAULT 0 COMMENT '状态：0-可用，1-维护中',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室表';

-- 创建会议表
CREATE TABLE IF NOT EXISTS `meeting` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(255) NOT NULL COMMENT '会议主题',
    `description` TEXT COMMENT '会议描述',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `room_id` BIGINT COMMENT '会议室ID',
    `location` VARCHAR(255) COMMENT '会议地点（兼容字段）',
    `organizer` VARCHAR(100) COMMENT '组织者',
    `attendee_count` INT COMMENT '参会人数',
    `status` INT DEFAULT 0 COMMENT '状态：0-待审批，1-已批准，2-已拒绝，3-已取消',
    `applicant_id` BIGINT COMMENT '申请人ID',
    `approver_id` BIGINT COMMENT '审批人ID（管理员）',
    `reject_reason` VARCHAR(500) COMMENT '拒绝原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_start_time` (`start_time`),
    INDEX `idx_status` (`status`),
    INDEX `idx_room_id` (`room_id`),
    INDEX `idx_applicant_id` (`applicant_id`),
    FOREIGN KEY (`room_id`) REFERENCES `meeting_room`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议表';

