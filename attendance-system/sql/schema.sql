-- ============================================================
-- 基于Docker和人脸识别的企业考勤签到系统 数据库脚本
-- 数据库：attendance_db   字符集：utf8mb4
-- 说明：首次部署后调用 POST /api/auth/init-admin 创建管理员账号，
--       其余账号由管理员/人事在系统内新增（密码使用 BCrypt 加密）。
-- ============================================================

CREATE DATABASE IF NOT EXISTS attendance_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE attendance_db;

-- 用户表：员工 / 部门主管 / 人事管理员 / 系统管理员
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    real_name   VARCHAR(50)  NOT NULL COMMENT '姓名',
    role        VARCHAR(20)  NOT NULL DEFAULT 'employee' COMMENT 'employee/supervisor/hr/admin',
    dept_id     BIGINT       NULL COMMENT '所属部门',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '用户表';

-- 部门表
CREATE TABLE IF NOT EXISTS department (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    name          VARCHAR(50) NOT NULL COMMENT '部门名称',
    supervisor_id BIGINT      NULL COMMENT '部门主管用户id',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '部门表';

-- 人脸信息表
CREATE TABLE IF NOT EXISTS face_info (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL COMMENT '用户id',
    feature     LONGTEXT    NOT NULL COMMENT '128维人脸特征向量(JSON数组)',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '0待审核 1已通过 2已驳回',
    remark      VARCHAR(200) NULL COMMENT '审核意见',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '人脸信息表';

-- 考勤记录表：一人一天一条
CREATE TABLE IF NOT EXISTS attendance_record (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL COMMENT '用户id',
    work_date     DATE         NOT NULL COMMENT '考勤日期',
    check_in_time DATETIME     NULL COMMENT '签到时间',
    check_out_time DATETIME    NULL COMMENT '签退时间',
    status        VARCHAR(20)  NULL COMMENT 'NORMAL/LATE/EARLY/LATE_EARLY/MISS',
    source        VARCHAR(20)  NULL COMMENT 'FACE人脸打卡 MANUAL补卡',
    similarity    DECIMAL(5,4) NULL COMMENT '本次人脸比对相似度',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_date (user_id, work_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '考勤记录表';

-- 申请单表：请假 / 加班 / 补卡
CREATE TABLE IF NOT EXISTS leave_apply (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    user_id        BIGINT       NOT NULL COMMENT '申请人',
    type           VARCHAR(20)  NOT NULL COMMENT 'LEAVE请假 OVERTIME加班 FIX补卡',
    start_time     DATETIME     NULL,
    end_time       DATETIME     NULL,
    reason         VARCHAR(500) NULL COMMENT '申请理由',
    status         VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
    approver_id    BIGINT       NULL COMMENT '审批人',
    approve_remark VARCHAR(200) NULL COMMENT '审批意见',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '申请单表';

-- 初始化部门
INSERT INTO department (name) VALUES ('研发部'), ('人事部'), ('行政部');
