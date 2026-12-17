-- =============================================================
-- City Hospital (Java) - database schema (MySQL)
--
-- You do NOT need to run this file: Spring Boot creates these
-- tables automatically from the @Entity classes
-- (spring.jpa.hibernate.ddl-auto=update), and DataSeeder.java adds
-- the demo data. It is included as the "Database schema" deliverable.
-- =============================================================

CREATE DATABASE IF NOT EXISTS hospital_java;
USE hospital_java;

-- Every account: admins, doctors and patients (role tells them apart)
CREATE TABLE users (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  full_name     VARCHAR(100) NOT NULL,
  email         VARCHAR(100) NOT NULL UNIQUE,
  password      VARCHAR(255) NOT NULL,          -- BCrypt hash
  phone         VARCHAR(20)  DEFAULT NULL,
  gender        VARCHAR(10)  DEFAULT NULL,      -- male / female
  date_of_birth DATE         DEFAULT NULL,
  role          VARCHAR(10)  NOT NULL,          -- admin / doctor / patient
  created_at    DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE departments (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  name        VARCHAR(100) NOT NULL UNIQUE,
  description VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (id)
);

-- Extra details for users with role = 'doctor'
CREATE TABLE doctors (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  user_id        BIGINT       NOT NULL UNIQUE,
  department_id  BIGINT       DEFAULT NULL,
  specialization VARCHAR(100) DEFAULT NULL,
  PRIMARY KEY (id),
  FOREIGN KEY (user_id)       REFERENCES users (id)       ON DELETE CASCADE,
  FOREIGN KEY (department_id) REFERENCES departments (id) ON DELETE SET NULL
);

CREATE TABLE appointments (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  patient_id       BIGINT        NOT NULL,
  doctor_id        BIGINT        NOT NULL,
  appointment_date DATE          NOT NULL,
  appointment_time TIME          NOT NULL,
  reason           VARCHAR(255)  NOT NULL,
  status           VARCHAR(10)   NOT NULL,      -- pending / confirmed / completed / cancelled
  doctor_notes     VARCHAR(1000) DEFAULT NULL,
  created_at       DATETIME(6)   DEFAULT NULL,
  PRIMARY KEY (id),
  FOREIGN KEY (patient_id) REFERENCES users (id)   ON DELETE CASCADE,
  FOREIGN KEY (doctor_id)  REFERENCES doctors (id) ON DELETE CASCADE
);

-- Operations / transactions history
CREATE TABLE activity_log (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  user_id    BIGINT       NOT NULL,
  action     VARCHAR(255) NOT NULL,
  created_at DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id),
  FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
