-- Use your database (create it first if needed: CREATE DATABASE university;)
USE university;

-- 1) Students
CREATE TABLE IF NOT EXISTS students (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  first_name   VARCHAR(50)  NOT NULL,
  last_name    VARCHAR(50)  NOT NULL,
  email        VARCHAR(100) NOT NULL UNIQUE,
  enrollment_no VARCHAR(50) NOT NULL UNIQUE,  -- e.g., STU2026-001
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2) Courses
CREATE TABLE IF NOT EXISTS courses (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  code         VARCHAR(50)  NOT NULL UNIQUE,  -- e.g., CS101
  title        VARCHAR(150) NOT NULL,
  description  VARCHAR(500),
  credits      INT NOT NULL,                  -- keep it simple (e.g., 3 or 4)
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3) Assignments
-- An assignment belongs to a course.
CREATE TABLE IF NOT EXISTS assignments (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  course_id    INT NOT NULL,
  title        VARCHAR(150) NOT NULL,
  due_date     DATE,                           -- simple date is enough for CLI
  max_score    INT  NOT NULL,                  -- keep it simple (e.g., 100)
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT fk_assign_course
    FOREIGN KEY (course_id) REFERENCES courses(id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 4) Exams
-- An exam also belongs to a course.
CREATE TABLE IF NOT EXISTS exams (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  course_id    INT NOT NULL,
  name         VARCHAR(150) NOT NULL,          -- e.g., Midterm / Final
  exam_date    DATE,
  max_marks    INT NOT NULL,                   -- keep it simple (e.g., 100)
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT fk_exam_course
    FOREIGN KEY (course_id) REFERENCES courses(id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB;
