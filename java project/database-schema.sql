-- ===================================================
-- Healthcare Management System - MySQL Database Setup
-- ===================================================
-- This script creates the database and optionally the tables
-- Run this in MySQL Workbench
-- ===================================================

-- STEP 1: Create Database
CREATE DATABASE IF NOT EXISTS healthcare_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- STEP 2: Use the database
USE healthcare_db;

-- ===================================================
-- OPTIONAL: Manual Table Creation
-- (Only needed if NOT using spring.jpa.hibernate.ddl-auto=update)
-- ===================================================

-- Table: users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(50) NOT NULL,
    user_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: doctors
CREATE TABLE IF NOT EXISTS doctors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    specialization VARCHAR(255) NOT NULL,
    experience INT NOT NULL,
    contact_number VARCHAR(20) NOT NULL,
    qualification VARCHAR(255) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: patients
CREATE TABLE IF NOT EXISTS patients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(10) NOT NULL,
    contact_number VARCHAR(20) NOT NULL,
    address VARCHAR(500) NOT NULL,
    medical_history TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: appointments
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT,
    appointment_date DATETIME NOT NULL,
    status VARCHAR(50) NOT NULL,
    symptoms TEXT,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE SET NULL,
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_appointment_date (appointment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: prescriptions
CREATE TABLE IF NOT EXISTS prescriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    prescription_date DATE NOT NULL,
    diagnosis VARCHAR(500) NOT NULL,
    notes TEXT,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE,
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: medicines
CREATE TABLE IF NOT EXISTS medicines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    prescription_id BIGINT NOT NULL,
    medicine_name VARCHAR(255) NOT NULL,
    dosage VARCHAR(100) NOT NULL,
    duration VARCHAR(100) NOT NULL,
    instructions VARCHAR(500),
    FOREIGN KEY (prescription_id) REFERENCES prescriptions(id) ON DELETE CASCADE,
    INDEX idx_prescription_id (prescription_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: lab_tests
CREATE TABLE IF NOT EXISTS lab_tests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    test_name VARCHAR(255) NOT NULL,
    request_date DATE NOT NULL,
    completion_date DATE,
    status VARCHAR(50) NOT NULL,
    results_file_path VARCHAR(500),
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE,
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: bills
CREATE TABLE IF NOT EXISTS bills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    bill_type VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    bill_date DATE NOT NULL,
    pdf_file_path VARCHAR(500),
    status VARCHAR(50) NOT NULL,
    appointment_id BIGINT,
    lab_test_id BIGINT,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE SET NULL,
    FOREIGN KEY (lab_test_id) REFERENCES lab_tests(id) ON DELETE SET NULL,
    INDEX idx_patient_id (patient_id),
    INDEX idx_bill_type (bill_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===================================================
-- Verify Tables Created
-- ===================================================
SHOW TABLES;

-- ===================================================
-- View Table Structure (Optional)
-- ===================================================
-- DESCRIBE users;
-- DESCRIBE doctors;
-- DESCRIBE patients;
-- DESCRIBE appointments;
-- DESCRIBE prescriptions;
-- DESCRIBE medicines;
-- DESCRIBE lab_tests;
-- DESCRIBE bills;

-- ===================================================
-- Sample Data for Testing (Optional)
-- ===================================================

-- Create a sample admin user (password: admin123)
-- Note: This password is hashed with BCrypt (you'll need to generate this using the application)
-- INSERT INTO users (username, password, email, role, user_type) 
-- VALUES ('admin', '$2a$10$...', 'admin@healthcare.com', 'ADMIN', 'STAFF');

-- You should create users through the application's signup page for proper password hashing

-- ===================================================
-- Useful Queries for Monitoring
-- ===================================================

-- Count total users
-- SELECT role, user_type, COUNT(*) as count FROM users GROUP BY role, user_type;

-- Count appointments by status
-- SELECT status, COUNT(*) as count FROM appointments GROUP BY status;

-- Count lab tests by status
-- SELECT status, COUNT(*) as count FROM lab_tests GROUP BY status;

-- View all bills with patient names
-- SELECT b.id, CONCAT(p.first_name, ' ', p.last_name) as patient_name, 
--        b.bill_type, b.amount, b.bill_date, b.status
-- FROM bills b
-- JOIN patients p ON b.patient_id = p.id
-- ORDER BY b.bill_date DESC;

-- ===================================================
-- Cleanup (Use with caution!)
-- ===================================================
-- DROP DATABASE IF EXISTS healthcare_db;
