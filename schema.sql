-- Create database if not exists
CREATE DATABASE IF NOT EXISTS hostelease_db;
USE hostelease_db;

-- Students Table
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    reg_no VARCHAR(50) NOT NULL UNIQUE,
    department VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    parent_phone VARCHAR(20) NOT NULL,
    room_no VARCHAR(20),
    hostel_block VARCHAR(50)
);

-- Outpasses Table
CREATE TABLE IF NOT EXISTS outpasses (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    reg_no VARCHAR(50) NOT NULL,
    type VARCHAR(50) NOT NULL,
    reason TEXT NOT NULL,
    departure_date DATETIME NOT NULL,
    return_date DATETIME NOT NULL,
    parent_phone VARCHAR(20) NOT NULL,
    status VARCHAR(50) NOT NULL,
    otp VARCHAR(10),
    checkout_time DATETIME,
    checkin_time DATETIME,
    reject_reason TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_student_reg FOREIGN KEY (reg_no) REFERENCES students(reg_no) ON DELETE CASCADE
);

-- Gate Logs Table
CREATE TABLE IF NOT EXISTS gate_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    outpass_id VARCHAR(50),
    student_name VARCHAR(100) NOT NULL,
    reg_no VARCHAR(50),
    scan_type VARCHAR(20) NOT NULL, -- EXIT or ENTRY
    message TEXT NOT NULL,
    logged_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
