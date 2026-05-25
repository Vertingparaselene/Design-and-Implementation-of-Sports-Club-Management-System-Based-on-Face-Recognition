-- ============================================
-- 运动俱乐部管理系统 - 数据库初始化脚本
-- Database: MySQL 8.0
-- ============================================

CREATE DATABASE IF NOT EXISTS sports_club
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE sports_club;

-- 用户表
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(255) NOT NULL       COMMENT '密码(bcrypt)',
    real_name   VARCHAR(50)                COMMENT '真实姓名',
    phone       VARCHAR(20)                COMMENT '手机号',
    email       VARCHAR(100)               COMMENT '邮箱',
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/COACH/USER',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    avatar_url  VARCHAR(255)               COMMENT '头像URL',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '系统用户表';

-- 俱乐部会员表
CREATE TABLE club_member (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT       NOT NULL COMMENT '关联用户ID',
    member_no      VARCHAR(20)  NOT NULL UNIQUE COMMENT '会员编号',
    gender         VARCHAR(5)             COMMENT '性别',
    birthday       DATE                   COMMENT '出生日期',
    membership_type VARCHAR(20) NOT NULL DEFAULT 'MONTHLY' COMMENT '会员类型: MONTHLY/QUARTERLY/YEARLY/LIFETIME',
    start_date     DATE         NOT NULL  COMMENT '会员开始日期',
    end_date       DATE         NOT NULL  COMMENT '会员到期日期',
    face_registered TINYINT     NOT NULL DEFAULT 0 COMMENT '是否已注册人脸: 0-否 1-是',
    face_id        VARCHAR(100)           COMMENT 'facemind人脸ID',
    emergency_contact VARCHAR(50)         COMMENT '紧急联系人',
    emergency_phone   VARCHAR(20)         COMMENT '紧急联系电话',
    remark         VARCHAR(500)           COMMENT '备注',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_member_no (member_no)
) COMMENT '俱乐部会员表';

-- 运动场馆表
CREATE TABLE sports_venue (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL COMMENT '场馆名称',
    sport_type  VARCHAR(30)  NOT NULL COMMENT '运动类型: BASKETBALL/FOOTBALL/SWIMMING/TENNIS/BADMINTON/GYM/YOGA/OTHER',
    capacity    INT                    COMMENT '容纳人数',
    location    VARCHAR(200)           COMMENT '场馆位置',
    open_time   TIME                   COMMENT '开放时间',
    close_time  TIME                   COMMENT '关闭时间',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0-维护 1-正常',
    description VARCHAR(500)           COMMENT '场馆描述',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '运动场馆表';

-- 课程/活动表
CREATE TABLE sports_activity (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL COMMENT '活动名称',
    venue_id      BIGINT                COMMENT '场馆ID',
    coach_id      BIGINT                COMMENT '教练ID(关联sys_user)',
    sport_type    VARCHAR(30)  NOT NULL COMMENT '运动类型',
    max_participants INT       NOT NULL DEFAULT 20 COMMENT '最大参与人数',
    current_participants INT   NOT NULL DEFAULT 0 COMMENT '当前报名人数',
    start_time    DATETIME     NOT NULL COMMENT '开始时间',
    end_time      DATETIME     NOT NULL COMMENT '结束时间',
    registration_deadline DATETIME      COMMENT '报名截止时间',
    status        VARCHAR(20)  NOT NULL DEFAULT 'UPCOMING' COMMENT '状态: UPCOMING/ONGOING/CANCELLED/FINISHED',
    description   TEXT                   COMMENT '活动描述',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_start_time (start_time),
    INDEX idx_sport_type (sport_type)
) COMMENT '运动活动表';

-- 活动报名表
CREATE TABLE activity_registration (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT       NOT NULL COMMENT '活动ID',
    member_id   BIGINT       NOT NULL COMMENT '会员ID',
    status      VARCHAR(20)  NOT NULL DEFAULT 'REGISTERED' COMMENT '状态: REGISTERED/CANCELLED/ATTENDED',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_activity_member (activity_id, member_id)
) COMMENT '活动报名表';

-- 签到记录表 (人脸识别签到)
CREATE TABLE check_in_record (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id   BIGINT       NOT NULL COMMENT '会员ID',
    activity_id BIGINT                COMMENT '活动ID(可为空,日常签到)',
    venue_id    BIGINT                COMMENT '场馆ID',
    check_in_time  DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
    check_type  VARCHAR(20)  NOT NULL DEFAULT 'FACE' COMMENT '签到方式: FACE/MANUAL/QR',
    face_score  DECIMAL(5,4)          COMMENT '人脸识别置信度',
    face_image_url VARCHAR(255)       COMMENT '签到抓拍图片URL',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_member_id (member_id),
    INDEX idx_check_in_time (check_in_time)
) COMMENT '签到记录表';

-- 人脸信息表
CREATE TABLE face_info (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id   BIGINT       NOT NULL COMMENT '会员ID',
    face_id     VARCHAR(100) NOT NULL COMMENT 'facemind人脸唯一ID',
    face_encoding  LONGTEXT  NOT NULL COMMENT '人脸编码数据(JSON)',
    image_url   VARCHAR(255)          COMMENT '注册时的人脸图片URL',
    quality_score DECIMAL(5,4)        COMMENT '人脸质量评分',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0-失效 1-有效',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_member_id (member_id),
    UNIQUE KEY uk_face_id (face_id)
) COMMENT '人脸信息表';

-- 系统操作日志表
CREATE TABLE sys_operation_log (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT                COMMENT '操作用户ID',
    username    VARCHAR(50)           COMMENT '操作用户名',
    module      VARCHAR(50)           COMMENT '操作模块',
    operation   VARCHAR(50)           COMMENT '操作类型',
    description VARCHAR(500)          COMMENT '操作描述',
    ip_address  VARCHAR(50)           COMMENT 'IP地址',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) COMMENT '系统操作日志表';

-- 插入默认管理员账号 (密码: admin123, bcrypt加密)
INSERT INTO sys_user (username, password, real_name, role, status)
VALUES ('admin', '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '系统管理员', 'ADMIN', 1);
