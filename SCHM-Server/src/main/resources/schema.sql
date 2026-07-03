-- 校园健康管理系统数据库初始化脚本

CREATE DATABASE IF NOT EXISTS schm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE schm;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    openid VARCHAR(100) UNIQUE COMMENT '微信openid',
    real_name VARCHAR(50),
    phone VARCHAR(20),
    student_no VARCHAR(20),
    gender INT DEFAULT 1 COMMENT '1:男 2:女',
    avatar VARCHAR(255) COMMENT '头像URL',
    height INT COMMENT '身高(cm)',
    weight INT COMMENT '体重(kg)',
    user_type VARCHAR(20) NOT NULL COMMENT 'STUDENT, DOCTOR, ADMIN',
    doctor_id BIGINT,
    status INT DEFAULT 1 COMMENT '1:启用 0:禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username_user_type (username, user_type),
    INDEX idx_user_type (user_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 科室表
CREATE TABLE IF NOT EXISTS department (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    status INT DEFAULT 1 COMMENT '1:启用 0:禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 医生表
CREATE TABLE IF NOT EXISTS doctor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    title VARCHAR(50) COMMENT '职称',
    department_id BIGINT NOT NULL,
    expertise VARCHAR(255) COMMENT '擅长领域',
    avatar VARCHAR(255) COMMENT '头像URL',
    status INT DEFAULT 1 COMMENT '1:启用 0:禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 排班表
CREATE TABLE IF NOT EXISTS schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    date DATE NOT NULL,
    time_slot VARCHAR(20) NOT NULL COMMENT 'MORNING, AFTERNOON, EVENING',
    total_slots INT NOT NULL DEFAULT 20,
    used_slots INT NOT NULL DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (doctor_id) REFERENCES doctor(id),
    UNIQUE KEY uk_doctor_date_slot (doctor_id, date, time_slot),
    INDEX idx_date (date),
    INDEX idx_doctor_date (doctor_id, date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 预约表
CREATE TABLE IF NOT EXISTS appointment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    schedule_id BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    appointment_date DATE NOT NULL,
    time_slot VARCHAR(20) NOT NULL,
    symptoms TEXT COMMENT '症状描述',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, CONFIRMED, TREATED, CANCELLED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES sys_user(id),
    FOREIGN KEY (doctor_id) REFERENCES doctor(id),
    FOREIGN KEY (schedule_id) REFERENCES schedule(id),
    FOREIGN KEY (department_id) REFERENCES department(id),
    INDEX idx_student (student_id),
    INDEX idx_doctor (doctor_id),
    INDEX idx_status (status),
    INDEX idx_date (appointment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 病历表
CREATE TABLE IF NOT EXISTS medical_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_id BIGINT NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    symptoms TEXT COMMENT '症状描述',
    diagnosis TEXT COMMENT '诊断结果',
    treatment TEXT COMMENT '处理意见',
    medication TEXT COMMENT '用药建议',
    prescription TEXT COMMENT '处方',
    advice TEXT COMMENT '医嘱',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (appointment_id) REFERENCES appointment(id),
    FOREIGN KEY (student_id) REFERENCES sys_user(id),
    FOREIGN KEY (doctor_id) REFERENCES doctor(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 健康资讯表
CREATE TABLE IF NOT EXISTS news (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    cover VARCHAR(255) COMMENT '封面图',
    category VARCHAR(30) NOT NULL COMMENT 'MENTAL_HEALTH, DIET, COMMON_ILLNESS, EXERCISE',
    content TEXT,
    status INT DEFAULT 1 COMMENT '1:上架 0:下架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 资讯收藏表
CREATE TABLE IF NOT EXISTS news_collect (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    news_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (news_id) REFERENCES news(id),
    UNIQUE KEY uk_user_news (user_id, news_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- AI聊天记录表
CREATE TABLE IF NOT EXISTS chat_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    user_type VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    response TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 反馈表
CREATE TABLE IF NOT EXISTS feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type INT DEFAULT 0 COMMENT '0:功能建议 1:体验问题 2:其他反馈',
    content TEXT NOT NULL,
    contact VARCHAR(100) COMMENT '联系方式',
    status INT DEFAULT 0 COMMENT '0:待处理 1:已处理',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 医院信息表
CREATE TABLE IF NOT EXISTS hospital_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL DEFAULT '校园健康管理中心',
    address VARCHAR(255),
    phone VARCHAR(20),
    description TEXT,
    work_time VARCHAR(100) COMMENT '上班时间',
    registration_rule INT DEFAULT 1 COMMENT '放号规则',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始化默认管理员账号 (密码: admin123)
INSERT INTO sys_user (username, password, real_name, user_type, status)
VALUES ('admin', '$2a$10$30jzTeLSUtCbIopDkmDvMuvm0XWScbDCKz9qnSuQpilFtZ0gwRfdu', '系统管理员', 'ADMIN', 1)
ON DUPLICATE KEY UPDATE password = VALUES(password), real_name = VALUES(real_name), status = VALUES(status);

-- 初始化默认学生测试账号 (密码: 123456)
INSERT INTO sys_user (username, password, real_name, phone, student_no, gender, user_type, status)
VALUES ('13800138000', '$2a$10$H.xp9UnIajDo1EEAaYNdSeok3KQInJ42.zIB/DEY5nzvODJydKT3a', '张三', '13800138000', '2024001', 1, 'STUDENT', 1)
ON DUPLICATE KEY UPDATE password = VALUES(password), real_name = VALUES(real_name), status = VALUES(status);

-- 初始化默认科室（去重）
INSERT INTO department (name, description, status) VALUES
('全科', '全科医学科', 1),
('内科', '内科门诊', 1),
('外科', '外科门诊', 1),
('心理咨询科', '心理健康咨询', 1),
('眼科', '眼科门诊', 1),
('口腔科', '口腔科门诊', 1),
('耳鼻喉科', '耳鼻喉科门诊', 1),
('皮肤科', '皮肤科门诊', 1)
ON DUPLICATE KEY UPDATE description = VALUES(description), status = VALUES(status);

-- 初始化默认医生
INSERT INTO doctor (name, title, department_id, expertise, status) VALUES
('张医生', '主任医师', 1, '常见病、多发病的诊断与治疗', 1),
('李医生', '副主任医师', 2, '消化系统疾病、呼吸系统疾病', 1),
('王医生', '主治医师', 3, '外伤处理、术后康复', 1),
('刘医生', '心理咨询师', 4, '心理健康辅导、压力管理', 1),
('陈医生', '主任医师', 5, '眼病诊治、视力矫正', 1);

-- 初始化默认排班（为每位医生创建今天起连续7天的上午和下午排班）
INSERT INTO schedule (doctor_id, date, time_slot, total_slots, used_slots)
SELECT d.id, a.date, a.time_slot, 30, 0
FROM doctor d
CROSS JOIN (
    SELECT CURDATE() + INTERVAL n DAY AS date, 'MORNING' AS time_slot FROM (SELECT 0 AS n UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6) days
    UNION ALL
    SELECT CURDATE() + INTERVAL n DAY, 'AFTERNOON' FROM (SELECT 0 AS n UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6) days
) a
WHERE NOT EXISTS (
    SELECT 1 FROM schedule s WHERE s.doctor_id = d.id AND s.date = a.date AND s.time_slot = a.time_slot
);

-- 初始化默认预约（为学生创建一条预约，状态为PENDING，可直接进管理后台确认）
INSERT INTO appointment (student_id, doctor_id, schedule_id, department_id, appointment_date, time_slot, symptoms, status)
SELECT
    (SELECT id FROM sys_user WHERE username = '13800138000'),
    (SELECT id FROM doctor LIMIT 1),
    (SELECT id FROM schedule LIMIT 1),
    (SELECT department_id FROM doctor LIMIT 1),
    CURDATE(),
    'MORNING',
    '最近有点头痛，想检查一下',
    'PENDING'
WHERE NOT EXISTS (SELECT 1 FROM appointment WHERE student_id = (SELECT id FROM sys_user WHERE username = '13800138000'));

-- 初始化默认医院信息
INSERT INTO hospital_info (name, address, phone, description, work_time, registration_rule)
VALUES ('校园健康管理中心', '大学生活动中心一楼', '010-12345678', '为全校师生提供便捷的医疗健康服务', '周一至周五 8:00-17:00', 1);

-- 初始化示例健康资讯
INSERT INTO news (title, cover, category, content, status) VALUES
('春季养生小常识', 'https://example.com/spring.jpg', 'DIET', '春季是养生的好时节，以下几点需要注意...', 1),
('如何缓解考试压力', 'https://example.com/stress.jpg', 'MENTAL_HEALTH', '考试季来临，很多同学感到压力山大...', 1),
('运动损伤的预防与处理', 'https://example.com/sports.jpg', 'EXERCISE', '运动时如何避免受伤，受伤后如何处理...', 1),
('感冒预防指南', 'https://example.com/cold.jpg', 'COMMON_ILLNESS', '季节交替，如何预防感冒...', 1),
('心理健康的重要性', 'https://example.com/mental.jpg', 'MENTAL_HEALTH', '大学生常见的心理健康问题及调适方法...', 1);
