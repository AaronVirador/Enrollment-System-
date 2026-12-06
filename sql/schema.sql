CREATE DATABASE IF NOT EXISTS enrollment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE enrollment_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    salt VARCHAR(64) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role ENUM('ENROLLEE','ADMIN','ADVISER','REGISTRAR') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS school_years (
    id INT AUTO_INCREMENT PRIMARY KEY,
    label VARCHAR(20) NOT NULL UNIQUE,
    is_active TINYINT(1) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS programs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS tracks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    program_id INT NOT NULL,
    name VARCHAR(80) NOT NULL,
    UNIQUE (program_id, name),
    FOREIGN KEY (program_id) REFERENCES programs(id)
);

CREATE TABLE IF NOT EXISTS electives (
    id INT AUTO_INCREMENT PRIMARY KEY,
    track_id INT NOT NULL,
    name VARCHAR(80) NOT NULL,
    UNIQUE (track_id, name),
    FOREIGN KEY (track_id) REFERENCES tracks(id)
);

CREATE TABLE IF NOT EXISTS sections (
    id INT AUTO_INCREMENT PRIMARY KEY,
    grade_level TINYINT NOT NULL CHECK (grade_level IN (11, 12)),
    track_id INT NOT NULL,
    section_name VARCHAR(50) NOT NULL,
    adviser_id INT NULL,
    school_year_id INT NOT NULL,
    capacity INT NOT NULL DEFAULT 40,
    FOREIGN KEY (track_id) REFERENCES tracks(id),
    FOREIGN KEY (adviser_id) REFERENCES users(id),
    FOREIGN KEY (school_year_id) REFERENCES school_years(id)
);

CREATE TABLE IF NOT EXISTS enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    school_year_id INT NOT NULL,
    grade_level TINYINT NOT NULL CHECK (grade_level IN (11, 12)),
    track_id INT NOT NULL,
    elective_id INT NULL,
    section_id INT NULL,
    status ENUM('INCOMPLETE','PENDING','ENROLLED') NOT NULL DEFAULT 'INCOMPLETE',
    reference_no VARCHAR(20) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE (user_id, school_year_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (school_year_id) REFERENCES school_years(id),
    FOREIGN KEY (track_id) REFERENCES tracks(id),
    FOREIGN KEY (elective_id) REFERENCES electives(id),
    FOREIGN KEY (section_id) REFERENCES sections(id)
);

CREATE TABLE IF NOT EXISTS documents (
    id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    doc_type VARCHAR(20) NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    uploaded_by INT NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(id),
    FOREIGN KEY (uploaded_by) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sender_id INT NOT NULL,
    receiver_id INT NOT NULL,
    body TEXT NOT NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (sender_id) REFERENCES users(id),
    FOREIGN KEY (receiver_id) REFERENCES users(id)
);

-- Reference data
INSERT IGNORE INTO school_years (label, is_active) VALUES ('2026-2027', 1);
INSERT IGNORE INTO programs (name) VALUES ('Academic'), ('TechPro');

INSERT IGNORE INTO tracks (program_id, name) VALUES
    ((SELECT id FROM programs WHERE name='Academic'), 'STEM'),
    ((SELECT id FROM programs WHERE name='Academic'), 'ABM'),
    ((SELECT id FROM programs WHERE name='TechPro'), 'Computer Programming'),
    ((SELECT id FROM programs WHERE name='TechPro'), 'Computer Systems Servicing'),
    ((SELECT id FROM programs WHERE name='TechPro'), 'Cookery'),
    ((SELECT id FROM programs WHERE name='TechPro'), 'Drafting');

INSERT IGNORE INTO electives (track_id, name) VALUES
    ((SELECT id FROM tracks WHERE name='STEM'), 'Biology'),
    ((SELECT id FROM tracks WHERE name='STEM'), 'Chemistry');
