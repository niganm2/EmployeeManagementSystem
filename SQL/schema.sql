-- ============================================
-- 企业员工管理系统数据库初始化脚本
-- Database: MySQL 8.0+
-- 数据库名: tlias
-- ============================================

-- 创建数据库（如不存在）
-- CREATE DATABASE IF NOT EXISTS tlias DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE tlias;

-- ============================================
-- 1. 部门表 (dept)
-- ============================================
DROP TABLE IF EXISTS dept;
CREATE TABLE dept (
    id          INT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    name        VARCHAR(20) NOT NULL UNIQUE COMMENT '部门名称',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '修改时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ============================================
-- 2. 员工表 (emp)
-- ============================================
DROP TABLE IF EXISTS emp;
CREATE TABLE emp (
    id          INT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '员工ID',
    username    VARCHAR(20) NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(32) DEFAULT '123456' COMMENT '密码',
    name        VARCHAR(10) NOT NULL COMMENT '姓名',
    gender      TINYINT UNSIGNED NOT NULL COMMENT '性别, 1:男, 2:女',
    phone       VARCHAR(11) NOT NULL COMMENT '手机号',
    job         TINYINT UNSIGNED COMMENT '职位, 1:班主任, 2:讲师, 3:学工主管, 4:教研主管, 5:咨询师',
    salary      INT UNSIGNED COMMENT '薪资',
    image       VARCHAR(300) COMMENT '头像',
    entry_date  DATE COMMENT '入职日期',
    dept_id     INT UNSIGNED COMMENT '部门ID',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '修改时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- ============================================
-- 3. 员工工作经历表 (emp_expr)
-- ============================================
DROP TABLE IF EXISTS emp_expr;
CREATE TABLE emp_expr (
    id       INT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    emp_id   INT UNSIGNED NOT NULL COMMENT '员工ID',
    begin    DATE NOT NULL COMMENT '开始时间',
    end      DATE NOT NULL COMMENT '结束时间',
    company  VARCHAR(50) NOT NULL COMMENT '公司名称',
    job      VARCHAR(20) NOT NULL COMMENT '职位'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工工作经历表';

-- ============================================
-- 4. 操作日志表 (operate_log)
-- ============================================
DROP TABLE IF EXISTS operate_log;
CREATE TABLE operate_log (
    id            INT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    operate_emp_id INT UNSIGNED COMMENT '操作人ID',
    operate_time  DATETIME NOT NULL COMMENT '操作时间',
    class_name    VARCHAR(100) COMMENT '操作类名',
    method_name   VARCHAR(100) COMMENT '操作方法名',
    method_params TEXT COMMENT '操作方法参数',
    return_value  TEXT COMMENT '操作方法返回值',
    cost_time     BIGINT UNSIGNED COMMENT '操作耗时(毫秒)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================
-- 5. 员工日志表 (emp_log)
-- ============================================
DROP TABLE IF EXISTS emp_log;
CREATE TABLE emp_log (
    id           INT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    operate_time DATETIME NOT NULL COMMENT '操作时间',
    info         VARCHAR(500) COMMENT '详细信息'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工日志表';

-- ============================================
-- 6. 班级表 (clazz)
-- ============================================
DROP TABLE IF EXISTS clazz;
CREATE TABLE clazz (
    id          INT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '班级ID',
    name        VARCHAR(20) NOT NULL COMMENT '班级名称',
    room        VARCHAR(20) COMMENT '教室',
    teacher     VARCHAR(10) COMMENT '班主任',
    begin_time  DATE COMMENT '开课时间',
    end_time    DATE COMMENT '结课时间',
    status      VARCHAR(10) COMMENT '班级状态: 在读/结课/未开课',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '修改时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- ============================================
-- 7. 学生表 (stu)
-- ============================================
DROP TABLE IF EXISTS stu;
CREATE TABLE stu (
    id          INT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '学生ID',
    name        VARCHAR(10) NOT NULL COMMENT '姓名',
    gender      TINYINT UNSIGNED NOT NULL COMMENT '性别, 1:男, 2:女',
    phone       VARCHAR(11) COMMENT '手机号',
    id_card     VARCHAR(18) COMMENT '身份证号',
    address     VARCHAR(200) COMMENT '住址',
    birthday    DATE COMMENT '出生日期',
    clazz_id    INT UNSIGNED COMMENT '班级ID',
    enroll_date DATE COMMENT '入学日期',
    status      VARCHAR(10) COMMENT '状态: 在读/休学/毕业/结业',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '修改时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- ============================================
-- 初始化数据
-- ============================================

-- 部门初始数据
INSERT INTO dept (id, name, create_time, update_time) VALUES
(1, '学工部', NOW(), NOW()),
(2, '教研部', NOW(), NOW()),
(3, '咨询部', NOW(), NOW()),
(4, '就业部', NOW(), NOW()),
(5, '人事部', NOW(), NOW()),
(6, '财务部', NOW(), NOW());

-- 员工初始数据（示例）
INSERT INTO emp (id, username, password, name, gender, phone, job, salary, entry_date, dept_id, create_time, update_time) VALUES
(1, 'shinaian', '123456', '石爱念', 2, '13800138000', 1, 8000, '2020-01-01', 1, NOW(), NOW()),
(2, 'guomengyi', '123456', '郭梦怡', 2, '13800138001', 2, 10000, '2021-03-15', 2, NOW(), NOW()),
(3, 'zhangsan', '123456', '张三', 1, '13800138002', 5, 6000, '2022-05-20', 3, NOW(), NOW());

-- 班级初始数据
INSERT INTO clazz (id, name, room, teacher, begin_time, end_time, status, create_time, update_time) VALUES
(1, '计算机1班', '101', '李老师', '2023-03-01', '2024-06-30', '在读', NOW(), NOW()),
(2, '计算机2班', '102', '王老师', '2023-09-01', '2024-12-31', '在读', NOW(), NOW()),
(3, '英语1班', '201', '张老师', '2022-03-01', '2023-06-30', '结课', NOW(), NOW());

-- 学生初始数据（示例）
INSERT INTO stu (id, name, gender, phone, id_card, address, birthday, clazz_id, enroll_date, status, create_time, update_time) VALUES
(1, '小明', 1, '13900139001', '110101200501011234', '北京市朝阳区', '2005-01-01', 1, '2023-03-01', '在读', NOW(), NOW()),
(2, '小红', 2, '13900139002', '110101200502021234', '北京市海淀区', '2005-02-02', 1, '2023-03-01', '在读', NOW(), NOW()),
(3, '小刚', 1, '13900139003', '110101200403031234', '北京市西城区', '2004-03-03', 2, '2023-09-01', '在读', NOW(), NOW());
