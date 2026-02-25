-- 学生管理系统数据库初始化脚本
-- 编码: UTF-8

CREATE DATABASE IF NOT EXISTS student_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE student_db;

-- 系统用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 班级信息表
DROP TABLE IF EXISTS class_info;
CREATE TABLE class_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    class_name VARCHAR(50) NOT NULL UNIQUE COMMENT '班级名称',
    grade VARCHAR(20) COMMENT '年级',
    teacher VARCHAR(50) COMMENT '班主任',
    student_count INT DEFAULT 0 COMMENT '学生人数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级信息表';

-- 学生表
DROP TABLE IF EXISTS student;
CREATE TABLE student (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT DEFAULT 1 COMMENT '性别: 1-男 2-女',
    birth_date DATE COMMENT '出生日期',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    class_id BIGINT COMMENT '班级ID',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-休学 1-在读 2-毕业',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_class_id (class_id),
    INDEX idx_student_no (student_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

-- 操作日志表
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    module VARCHAR(50) COMMENT '模块',
    action VARCHAR(100) COMMENT '操作',
    method VARCHAR(200) COMMENT '方法',
    params TEXT COMMENT '参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    cost_time INT COMMENT '耗时(ms)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 初始化管理员账号 (密码: admin123)
-- BCrypt hash generated for 'admin123'
INSERT INTO sys_user (username, password, nickname, role, status) VALUES 
('admin', '$2a$10$pTQxPFPJp2f20J4GPpTj2usqx5JYvJfO0tMNXeAlX15p2kv3zFVh.', '系统管理员', 'ADMIN', 1),
('zhangwei', '$2a$10$pTQxPFPJp2f20J4GPpTj2usqx5JYvJfO0tMNXeAlX15p2kv3zFVh.', '张伟', 'USER', 1),
('liming', '$2a$10$pTQxPFPJp2f20J4GPpTj2usqx5JYvJfO0tMNXeAlX15p2kv3zFVh.', '李明', 'USER', 1);

-- 初始化班级数据
INSERT INTO class_info (class_name, grade, teacher) VALUES 
('计算机科学1班', '2024级', '张老师'),
('计算机科学2班', '2024级', '李老师'),
('软件工程1班', '2024级', '王老师'),
('软件工程2班', '2024级', '陈老师'),
('数据科学1班', '2023级', '刘老师'),
('人工智能1班', '2023级', '赵老师');

-- 初始化学生数据
INSERT INTO student (student_no, name, gender, birth_date, phone, email, class_id, status) VALUES 
('2024001', '张三', 1, '2005-03-15', '13800138001', 'zhangsan@example.com', 1, 1),
('2024002', '李四', 1, '2005-06-20', '13800138002', 'lisi@example.com', 1, 1),
('2024003', '王芳', 2, '2005-09-10', '13800138003', 'wangfang@example.com', 1, 1),
('2024004', '赵明', 1, '2005-01-25', '13800138004', 'zhaoming@example.com', 2, 1),
('2024005', '陈华', 2, '2005-04-18', '13800138005', 'chenhua@example.com', 2, 1),
('2024006', '刘洋', 1, '2005-07-22', '13800138006', 'liuyang@example.com', 2, 1),
('2024007', '孙磊', 1, '2005-02-14', '13800138007', 'sunlei@example.com', 3, 1),
('2024008', '周静', 2, '2005-05-30', '13800138008', 'zhoujing@example.com', 3, 1),
('2024009', '吴浩', 1, '2005-08-08', '13800138009', 'wuhao@example.com', 3, 1),
('2024010', '郑美', 2, '2005-11-12', '13800138010', 'zhengmei@example.com', 4, 1),
('2024011', '黄涛', 1, '2005-12-05', '13800138011', 'huangtao@example.com', 4, 1),
('2024012', '林娜', 2, '2005-10-20', '13800138012', 'linna@example.com', 4, 1),
('2023001', '高鹏', 1, '2004-03-08', '13800138013', 'gaopeng@example.com', 5, 1),
('2023002', '徐颖', 2, '2004-06-15', '13800138014', 'xuying@example.com', 5, 1),
('2023003', '马俊', 1, '2004-09-22', '13800138015', 'majun@example.com', 6, 1),
('2023004', '胡丽', 2, '2004-01-18', '13800138016', 'huli@example.com', 6, 1);

-- 更新班级学生人数
UPDATE class_info SET student_count = (SELECT COUNT(*) FROM student WHERE class_id = class_info.id);
