-- 仅初始化专用实验库 course_system；重复执行会将实验表重置为统一数据。
CREATE DATABASE IF NOT EXISTS course_system CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs;
USE course_system;
CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(32) COLLATE utf8mb4_0900_as_cs PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    password VARCHAR(128) COLLATE utf8mb4_0900_as_cs NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
CREATE TABLE IF NOT EXISTS courses (
    course_id VARCHAR(32) COLLATE utf8mb4_0900_as_cs PRIMARY KEY,
    course_name VARCHAR(200) NOT NULL,
    teacher_name VARCHAR(100) NOT NULL,
    credits INT NOT NULL,
    capacity INT NOT NULL,
    remaining INT NOT NULL,
    CONSTRAINT chk_capacity CHECK (capacity >= 0),
    CONSTRAINT chk_remaining CHECK (remaining >= 0 AND remaining <= capacity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
START TRANSACTION;
DELETE FROM courses;
DELETE FROM students;
INSERT INTO students VALUES ('20260001','张三','demo123'),('20260002','李四','demo456');
INSERT INTO courses VALUES
('CS001','Web应用开发','王老师',3,40,15),
('CS002','计算机网络','李老师',4,50,8),
('CS003','数据库原理','张老师',3,40,0),
('CS004','操作系统','刘老师',4,60,20);
COMMIT;
