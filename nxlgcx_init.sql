CREATE DATABASE IF NOT EXISTS nxlgcx
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE nxlgcx;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS biz_notice;
DROP TABLE IF EXISTS biz_attachment;
DROP TABLE IF EXISTS biz_project_review;
DROP TABLE IF EXISTS biz_project;
DROP TABLE IF EXISTS biz_activity_registration;
DROP TABLE IF EXISTS biz_activity;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  real_name VARCHAR(50) NOT NULL,
  email VARCHAR(100) DEFAULT NULL,
  phone VARCHAR(20) DEFAULT NULL,
  college VARCHAR(100) DEFAULT NULL,
  major VARCHAR(100) DEFAULT NULL,
  class_name VARCHAR(50) DEFAULT NULL,
  teacher_title VARCHAR(50) DEFAULT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_code VARCHAR(50) NOT NULL UNIQUE,
  role_name VARCHAR(50) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_permission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  perm_code VARCHAR(100) NOT NULL UNIQUE,
  perm_name VARCHAR(100) NOT NULL,
  perm_type VARCHAR(20) NOT NULL DEFAULT 'API',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_user_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_role (user_id, role_id),
  CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_role_permission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_role_perm (role_id, permission_id),
  CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role(id),
  CONSTRAINT fk_rp_perm FOREIGN KEY (permission_id) REFERENCES sys_permission(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE biz_activity (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  activity_type VARCHAR(50) NOT NULL,
  organizer VARCHAR(100) NOT NULL,
  publish_user_id BIGINT NOT NULL,
  signup_start DATETIME NOT NULL,
  signup_end DATETIME NOT NULL,
  activity_start DATETIME DEFAULT NULL,
  activity_end DATETIME DEFAULT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  description TEXT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_activity_pub_user FOREIGN KEY (publish_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE biz_activity_registration (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  activity_id BIGINT NOT NULL,
  student_user_id BIGINT NOT NULL,
  apply_reason VARCHAR(500) DEFAULT NULL,
  review_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  review_user_id BIGINT DEFAULT NULL,
  review_comment VARCHAR(500) DEFAULT NULL,
  reviewed_at DATETIME DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_activity_student (activity_id, student_user_id),
  CONSTRAINT fk_reg_activity FOREIGN KEY (activity_id) REFERENCES biz_activity(id),
  CONSTRAINT fk_reg_student FOREIGN KEY (student_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_reg_reviewer FOREIGN KEY (review_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE biz_project (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_name VARCHAR(200) NOT NULL,
  project_type VARCHAR(50) NOT NULL,
  student_user_id BIGINT NOT NULL,
  teacher_user_id BIGINT DEFAULT NULL,
  college VARCHAR(100) DEFAULT NULL,
  summary TEXT,
  current_stage VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED',
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_project_student FOREIGN KEY (student_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_project_teacher FOREIGN KEY (teacher_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE biz_project_review (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id BIGINT NOT NULL,
  reviewer_user_id BIGINT NOT NULL,
  review_stage VARCHAR(20) NOT NULL,
  review_result VARCHAR(20) NOT NULL,
  review_comment VARCHAR(1000) DEFAULT NULL,
  reviewed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pr_project FOREIGN KEY (project_id) REFERENCES biz_project(id),
  CONSTRAINT fk_pr_reviewer FOREIGN KEY (reviewer_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE biz_attachment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  biz_type VARCHAR(30) NOT NULL,
  biz_id BIGINT NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  file_url VARCHAR(500) NOT NULL,
  file_size BIGINT DEFAULT NULL,
  uploader_user_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_att_uploader FOREIGN KEY (uploader_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE biz_notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  content TEXT NOT NULL,
  notice_type VARCHAR(30) NOT NULL DEFAULT 'SYSTEM',
  target_role VARCHAR(30) DEFAULT NULL,
  created_by BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notice_creator FOREIGN KEY (created_by) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO sys_role (role_code, role_name, status) VALUES
('STUDENT', '学生', 1),
('TEACHER', '教师', 1),
('ADMIN', '管理员', 1);

INSERT INTO sys_user (username, password_hash, real_name, college, status) VALUES
('admin', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHi8f5XQ5e8siJmq9hw3rroWAtxEvsC6', '系统管理员', '信息工程学院', 1),
('teacher1', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHi8f5XQ5e8siJmq9hw3rroWAtxEvsC6', '张老师', '信息工程学院', 1),
('student1', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHi8f5XQ5e8siJmq9hw3rroWAtxEvsC6', '李同学', '信息工程学院', 1);

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r
WHERE u.username='admin' AND r.role_code='ADMIN';

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r
WHERE u.username='teacher1' AND r.role_code='TEACHER';

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r
WHERE u.username='student1' AND r.role_code='STUDENT';

SET FOREIGN_KEY_CHECKS = 1;
