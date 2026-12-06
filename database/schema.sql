-- SkillConnect database script (MySQL 8)
-- Optional: the services create these tables automatically (spring.jpa.hibernate.ddl-auto=update).
-- Run this script if you want to create the schema yourself or show it in the demo.

CREATE DATABASE IF NOT EXISTS skillconnect CHARACTER SET utf8mb4;
USE skillconnect;

-- Owned by auth-service. The admin account is created by the app on first start
-- (admin@skillconnect.com / Admin@123) because the password is stored as a BCrypt hash.
CREATE TABLE IF NOT EXISTS users (
  id       BIGINT AUTO_INCREMENT PRIMARY KEY,
  name     VARCHAR(255) NOT NULL,
  email    VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role     VARCHAR(20)  NOT NULL            -- STUDENT or ADMIN
);

-- Owned by course-service
CREATE TABLE IF NOT EXISTS courses (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  title       VARCHAR(150)  NOT NULL,
  category    VARCHAR(80)   NOT NULL,
  description VARCHAR(2000) NOT NULL,
  duration    VARCHAR(50)   NOT NULL,
  trainer     VARCHAR(100)  NOT NULL,
  fee         DECIMAL(10,2) NOT NULL
);

-- Owned by enrollment-service. course_id refers to courses.id, but there is no foreign key:
-- each microservice owns its own table and checks the course through the Course Service API.
CREATE TABLE IF NOT EXISTS enrollments (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id      BIGINT       NOT NULL,
  course_id       BIGINT       NOT NULL,
  course_title    VARCHAR(150) NOT NULL,
  enrollment_date DATETIME(6)  NOT NULL,
  status          VARCHAR(20)  NOT NULL,
  CONSTRAINT uk_student_course UNIQUE (student_id, course_id)
);

-- Sample courses (course-service adds the same ones on first start if the table is empty)
INSERT INTO courses (title, category, description, duration, trainer, fee)
SELECT * FROM (
  SELECT 'Java Fundamentals' AS title, 'Programming' AS category, 'Syntax, OOP, collections and exceptions with hands-on exercises.' AS description, '6 weeks' AS duration, 'Anita Rao' AS trainer, 4999.00 AS fee
  UNION ALL SELECT 'Spring Boot Microservices', 'Backend', 'Build REST APIs with Spring Boot, JPA and service-to-service calls.', '8 weeks', 'Vikram Shah', 7999.00
  UNION ALL SELECT 'React for Beginners', 'Frontend', 'Components, state, routing and API calls by building a small app.', '5 weeks', 'Neha Kulkarni', 5499.00
  UNION ALL SELECT 'SQL and Database Design', 'Database', 'Joins, indexes, normalisation and schema design on MySQL.', '4 weeks', 'Rahul Verma', 3999.00
) AS sample
WHERE NOT EXISTS (SELECT 1 FROM courses);
