-- ================================================================
-- ThakurPlacer Placement Analysis Dashboard
-- Complete MySQL Database Schema - 46 Tables
-- Designed for MySQL 8.x + Java Servlets/JSP + JDBC + MVC
-- ================================================================
-- Source basis: project database table specification + table relations.
-- Important completion: users.role_id is included because the documented
-- relationship states users -> roles, while the table list omitted role_id.
-- ================================================================

CREATE DATABASE IF NOT EXISTS thakurplacer
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE thakurplacer;

-- ================================================================
-- OPTIONAL RESET SECTION
-- Uncomment ONLY when you intentionally want to remove all existing data
-- and recreate the complete schema from scratch.
-- ================================================================
/*
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS annual_report;
DROP TABLE IF EXISTS full_time_placement_data;
DROP TABLE IF EXISTS company_tracker;
DROP TABLE IF EXISTS resume_analysis_skills;
DROP TABLE IF EXISTS resume_analyses;
DROP TABLE IF EXISTS mock_interview_feedback;
DROP TABLE IF EXISTS mock_interviews;
DROP TABLE IF EXISTS mock_test_answers;
DROP TABLE IF EXISTS mock_test_attempts;
DROP TABLE IF EXISTS mock_questions;
DROP TABLE IF EXISTS mock_tests;
DROP TABLE IF EXISTS resources;
DROP TABLE IF EXISTS resource_categories;
DROP TABLE IF EXISTS event_registrations;
DROP TABLE IF EXISTS training_events;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS documents;
DROP TABLE IF EXISTS document_types;
DROP TABLE IF EXISTS offers;
DROP TABLE IF EXISTS interview_participants;
DROP TABLE IF EXISTS interview_rounds;
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS notice_approvals;
DROP TABLE IF EXISTS notices;
DROP TABLE IF EXISTS drive_departments;
DROP TABLE IF EXISTS drive_eligibility;
DROP TABLE IF EXISTS placement_drives;
DROP TABLE IF EXISTS company_interactions;
DROP TABLE IF EXISTS company_contacts;
DROP TABLE IF EXISTS companies;
DROP TABLE IF EXISTS student_internships;
DROP TABLE IF EXISTS student_certifications;
DROP TABLE IF EXISTS student_projects;
DROP TABLE IF EXISTS student_skills;
DROP TABLE IF EXISTS skills;
DROP TABLE IF EXISTS student_academic_records;
DROP TABLE IF EXISTS student_profiles;
DROP TABLE IF EXISTS academic_years;
DROP TABLE IF EXISTS departments;
DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS user_sessions;
DROP TABLE IF EXISTS password_reset_tokens;
DROP TABLE IF EXISTS role_permissions;
DROP TABLE IF EXISTS permissions;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;
SET FOREIGN_KEY_CHECKS = 1;
*/

SET NAMES utf8mb4;

-- ================================================================
-- 1. AUTHENTICATION & SECURITY
-- ================================================================

-- 2. roles
CREATE TABLE IF NOT EXISTS roles (
    role_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NULL,
    CONSTRAINT chk_roles_name CHECK (CHAR_LENGTH(TRIM(role_name)) > 0)
) ENGINE=InnoDB;

-- 3. permissions
CREATE TABLE IF NOT EXISTS permissions (
    permission_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    permission_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255) NULL,
    CONSTRAINT chk_permissions_name CHECK (CHAR_LENGTH(TRIM(permission_name)) > 0)
) ENGINE=InnoDB;

-- 1. users
-- role_id is included to enforce the documented users -> roles relation.
CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    role_id INT UNSIGNED NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id) REFERENCES roles(role_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE','INACTIVE','LOCKED','PENDING')),
    INDEX idx_users_role (role_id),
    INDEX idx_users_status (status),
    INDEX idx_users_name (full_name)
) ENGINE=InnoDB;

-- 4. role_permissions
CREATE TABLE IF NOT EXISTS role_permissions (
    role_id INT UNSIGNED NOT NULL,
    permission_id INT UNSIGNED NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role
        FOREIGN KEY (role_id) REFERENCES roles(role_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_role_permissions_permission
        FOREIGN KEY (permission_id) REFERENCES permissions(permission_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. password_reset_tokens
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    token_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    used_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_password_reset_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    INDEX idx_reset_user (user_id),
    INDEX idx_reset_expires (expires_at),
    INDEX idx_reset_active (user_id, used_at, expires_at)
) ENGINE=InnoDB;

-- 6. user_sessions
CREATE TABLE IF NOT EXISTS user_sessions (
    session_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    session_token VARCHAR(255) NOT NULL UNIQUE,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME NOT NULL,
    logout_at DATETIME NULL,
    CONSTRAINT fk_user_sessions_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    INDEX idx_sessions_user (user_id),
    INDEX idx_sessions_expires (expires_at),
    INDEX idx_sessions_active (user_id, logout_at, expires_at)
) ENGINE=InnoDB;

-- 7. audit_logs
CREATE TABLE IF NOT EXISTS audit_logs (
    audit_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    action VARCHAR(100) NOT NULL,
    table_name VARCHAR(100) NOT NULL,
    record_id BIGINT UNSIGNED NULL,
    old_value JSON NULL,
    new_value JSON NULL,
    ip_address VARCHAR(45) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_logs_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_audit_user (user_id),
    INDEX idx_audit_action (action),
    INDEX idx_audit_table_record (table_name, record_id),
    INDEX idx_audit_created (created_at)
) ENGINE=InnoDB;

-- ================================================================
-- 2. ACADEMIC & STUDENT
-- ================================================================

-- 8. departments
CREATE TABLE IF NOT EXISTS departments (
    department_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    department_code VARCHAR(20) NOT NULL UNIQUE,
    department_name VARCHAR(100) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT chk_departments_status CHECK (status IN ('ACTIVE','INACTIVE')),
    INDEX idx_departments_status (status)
) ENGINE=InnoDB;

-- 9. academic_years
CREATE TABLE IF NOT EXISTS academic_years (
    academic_year_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    year_name VARCHAR(20) NOT NULL UNIQUE,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT chk_academic_year_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_academic_year_status CHECK (status IN ('ACTIVE','INACTIVE','COMPLETED')),
    INDEX idx_academic_year_status (status),
    INDEX idx_academic_year_dates (start_date, end_date)
) ENGINE=InnoDB;

-- 10. student_profiles
CREATE TABLE IF NOT EXISTS student_profiles (
    student_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL UNIQUE,
    roll_number VARCHAR(30) NOT NULL UNIQUE,
    department_id INT UNSIGNED NOT NULL,
    date_of_birth DATE NULL,
    gender VARCHAR(20) NULL,
    address VARCHAR(500) NULL,
    graduation_year YEAR NOT NULL,
    profile_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_student_profiles_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_student_profiles_department
        FOREIGN KEY (department_id) REFERENCES departments(department_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_student_profile_status CHECK (profile_status IN ('ACTIVE','INACTIVE','COMPLETED','BLOCKED')),
    INDEX idx_student_department (department_id),
    INDEX idx_student_graduation_year (graduation_year),
    INDEX idx_student_profile_status (profile_status)
) ENGINE=InnoDB;

-- 11. student_academic_records
CREATE TABLE IF NOT EXISTS student_academic_records (
    academic_record_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT UNSIGNED NOT NULL,
    academic_year_id INT UNSIGNED NOT NULL,
    semester TINYINT UNSIGNED NOT NULL,
    cgpa DECIMAL(4,2) NOT NULL,
    percentage DECIMAL(5,2) NULL,
    active_backlogs TINYINT UNSIGNED NOT NULL DEFAULT 0,
    total_backlogs TINYINT UNSIGNED NOT NULL DEFAULT 0,
    verified TINYINT(1) NOT NULL DEFAULT 0,
    verified_by BIGINT UNSIGNED NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_academic_records_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_academic_records_year
        FOREIGN KEY (academic_year_id) REFERENCES academic_years(academic_year_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_academic_records_verified_by
        FOREIGN KEY (verified_by) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT chk_academic_semester CHECK (semester BETWEEN 1 AND 12),
    CONSTRAINT chk_academic_cgpa CHECK (cgpa BETWEEN 0.00 AND 10.00),
    CONSTRAINT chk_academic_percentage CHECK (percentage IS NULL OR percentage BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_academic_verified CHECK (verified IN (0,1)),
    INDEX idx_academic_student (student_id),
    INDEX idx_academic_year (academic_year_id),
    INDEX idx_academic_verified (verified)
) ENGINE=InnoDB;

-- 12. skills
CREATE TABLE IF NOT EXISTS skills (
    skill_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    skill_name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(100) NULL,
    description VARCHAR(255) NULL,
    INDEX idx_skills_category (category)
) ENGINE=InnoDB;

-- 13. student_skills
CREATE TABLE IF NOT EXISTS student_skills (
    student_id BIGINT UNSIGNED NOT NULL,
    skill_id INT UNSIGNED NOT NULL,
    proficiency_level VARCHAR(30) NOT NULL,
    years_experience DECIMAL(4,1) NULL,
    PRIMARY KEY (student_id, skill_id),
    CONSTRAINT fk_student_skills_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_student_skills_skill
        FOREIGN KEY (skill_id) REFERENCES skills(skill_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_student_skill_experience CHECK (years_experience IS NULL OR years_experience >= 0),
    INDEX idx_student_skills_skill (skill_id)
) ENGINE=InnoDB;

-- 14. student_projects
CREATE TABLE IF NOT EXISTS student_projects (
    project_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT UNSIGNED NOT NULL,
    project_title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    technologies VARCHAR(500) NOT NULL,
    project_url VARCHAR(500) NULL,
    start_date DATE NULL,
    end_date DATE NULL,
    CONSTRAINT fk_student_projects_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_student_project_dates CHECK (end_date IS NULL OR start_date IS NULL OR end_date >= start_date),
    INDEX idx_student_projects_student (student_id)
) ENGINE=InnoDB;

-- 15. student_certifications
CREATE TABLE IF NOT EXISTS student_certifications (
    certification_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT UNSIGNED NOT NULL,
    certificate_name VARCHAR(200) NOT NULL,
    issuing_organization VARCHAR(200) NOT NULL,
    issue_date DATE NULL,
    expiry_date DATE NULL,
    certificate_url VARCHAR(500) NULL,
    CONSTRAINT fk_student_certifications_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_certification_dates CHECK (expiry_date IS NULL OR issue_date IS NULL OR expiry_date >= issue_date),
    INDEX idx_student_certifications_student (student_id)
) ENGINE=InnoDB;

-- 16. student_internships
CREATE TABLE IF NOT EXISTS student_internships (
    internship_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT UNSIGNED NOT NULL,
    company_name VARCHAR(200) NOT NULL,
    role VARCHAR(150) NOT NULL,
    description TEXT NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    stipend DECIMAL(10,2) NULL,
    CONSTRAINT fk_student_internships_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_internship_dates CHECK (end_date IS NULL OR end_date >= start_date),
    CONSTRAINT chk_internship_stipend CHECK (stipend IS NULL OR stipend >= 0),
    INDEX idx_student_internships_student (student_id)
) ENGINE=InnoDB;

-- ================================================================
-- 3. COMPANY & CRM
-- ================================================================

-- 17. companies
CREATE TABLE IF NOT EXISTS companies (
    company_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(200) NOT NULL UNIQUE,
    industry VARCHAR(100) NOT NULL,
    website VARCHAR(255) NULL,
    company_email VARCHAR(150) NULL,
    company_phone VARCHAR(20) NULL,
    address VARCHAR(500) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_companies_status CHECK (status IN ('ACTIVE','INACTIVE','PROSPECT','BLACKLISTED')),
    INDEX idx_companies_status (status),
    INDEX idx_companies_industry (industry)
) ENGINE=InnoDB;

-- 18. company_contacts
CREATE TABLE IF NOT EXISTS company_contacts (
    contact_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT UNSIGNED NOT NULL,
    contact_name VARCHAR(100) NOT NULL,
    designation VARCHAR(100) NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NULL,
    is_primary TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_company_contacts_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_company_contact_primary CHECK (is_primary IN (0,1)),
    INDEX idx_company_contacts_company (company_id),
    INDEX idx_company_contacts_email (email)
) ENGINE=InnoDB;

-- 19. company_interactions
CREATE TABLE IF NOT EXISTS company_interactions (
    interaction_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT UNSIGNED NOT NULL,
    user_id BIGINT UNSIGNED NOT NULL,
    interaction_type VARCHAR(50) NOT NULL,
    interaction_date DATETIME NOT NULL,
    subject VARCHAR(200) NOT NULL,
    notes TEXT NULL,
    next_followup DATETIME NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    CONSTRAINT fk_company_interactions_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_company_interactions_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_company_interactions_company (company_id),
    INDEX idx_company_interactions_user (user_id),
    INDEX idx_company_interactions_followup (next_followup)
) ENGINE=InnoDB;

-- ================================================================
-- 4. PLACEMENT
-- ================================================================

-- 20. placement_drives
CREATE TABLE IF NOT EXISTS placement_drives (
    drive_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT UNSIGNED NOT NULL,
    academic_year_id INT UNSIGNED NOT NULL,
    created_by BIGINT UNSIGNED NOT NULL,
    job_title VARCHAR(200) NOT NULL,
    job_description TEXT NOT NULL,
    job_location VARCHAR(200) NOT NULL,
    employment_type VARCHAR(30) NOT NULL,
    ctc DECIMAL(10,2) NULL,
    stipend DECIMAL(10,2) NULL,
    bond_terms TEXT NULL,
    registration_start DATETIME NOT NULL,
    registration_deadline DATETIME NOT NULL,
    drive_date DATE NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_placement_drives_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_placement_drives_year
        FOREIGN KEY (academic_year_id) REFERENCES academic_years(academic_year_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_placement_drives_creator
        FOREIGN KEY (created_by) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_drive_dates CHECK (registration_deadline >= registration_start),
    CONSTRAINT chk_drive_ctc CHECK (ctc IS NULL OR ctc >= 0),
    CONSTRAINT chk_drive_stipend CHECK (stipend IS NULL OR stipend >= 0),
    INDEX idx_drives_company (company_id),
    INDEX idx_drives_year (academic_year_id),
    INDEX idx_drives_creator (created_by),
    INDEX idx_drives_status (status),
    INDEX idx_drives_deadline (registration_deadline)
) ENGINE=InnoDB;

-- 21. drive_eligibility
CREATE TABLE IF NOT EXISTS drive_eligibility (
    eligibility_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT UNSIGNED NOT NULL UNIQUE,
    min_cgpa DECIMAL(4,2) NULL,
    min_percentage DECIMAL(5,2) NULL,
    max_active_backlogs TINYINT UNSIGNED NOT NULL DEFAULT 0,
    max_total_backlogs TINYINT UNSIGNED NULL,
    min_10th_percentage DECIMAL(5,2) NULL,
    min_12th_percentage DECIMAL(5,2) NULL,
    graduation_year YEAR NULL,
    other_conditions TEXT NULL,
    CONSTRAINT fk_drive_eligibility_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_eligibility_cgpa CHECK (min_cgpa IS NULL OR min_cgpa BETWEEN 0.00 AND 10.00),
    CONSTRAINT chk_eligibility_percentage CHECK (min_percentage IS NULL OR min_percentage BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_eligibility_10th CHECK (min_10th_percentage IS NULL OR min_10th_percentage BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_eligibility_12th CHECK (min_12th_percentage IS NULL OR min_12th_percentage BETWEEN 0.00 AND 100.00),
    INDEX idx_drive_eligibility_drive (drive_id)
) ENGINE=InnoDB;

-- 22. drive_departments
CREATE TABLE IF NOT EXISTS drive_departments (
    drive_id BIGINT UNSIGNED NOT NULL,
    department_id INT UNSIGNED NOT NULL,
    PRIMARY KEY (drive_id, department_id),
    CONSTRAINT fk_drive_departments_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_drive_departments_department
        FOREIGN KEY (department_id) REFERENCES departments(department_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 23. notices
CREATE TABLE IF NOT EXISTS notices (
    notice_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT UNSIGNED NOT NULL,
    created_by BIGINT UNSIGNED NOT NULL,
    notice_title VARCHAR(250) NOT NULL,
    notice_content LONGTEXT NOT NULL,
    registration_link VARCHAR(500) NULL,
    whatsapp_link VARCHAR(500) NULL,
    assessment_url VARCHAR(500) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    published_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notices_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_notices_creator
        FOREIGN KEY (created_by) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_notices_drive (drive_id),
    INDEX idx_notices_creator (created_by),
    INDEX idx_notices_status (status)
) ENGINE=InnoDB;

-- 24. notice_approvals
CREATE TABLE IF NOT EXISTS notice_approvals (
    approval_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    notice_id BIGINT UNSIGNED NOT NULL,
    reviewer_id BIGINT UNSIGNED NOT NULL,
    action VARCHAR(30) NOT NULL,
    comments TEXT NULL,
    reviewed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notice_approvals_notice
        FOREIGN KEY (notice_id) REFERENCES notices(notice_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_notice_approvals_reviewer
        FOREIGN KEY (reviewer_id) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_notice_approvals_notice (notice_id),
    INDEX idx_notice_approvals_reviewer (reviewer_id),
    INDEX idx_notice_approvals_action (action)
) ENGINE=InnoDB;

-- 25. applications
CREATE TABLE IF NOT EXISTS applications (
    application_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT UNSIGNED NOT NULL,
    student_id BIGINT UNSIGNED NOT NULL,
    applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    eligibility_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    eligibility_reason TEXT NULL,
    application_status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_applications_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_applications_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT uq_application_student_drive UNIQUE (drive_id, student_id),
    INDEX idx_applications_drive (drive_id),
    INDEX idx_applications_student (student_id),
    INDEX idx_applications_status (application_status),
    INDEX idx_applications_eligibility (eligibility_status)
) ENGINE=InnoDB;

-- 26. interview_rounds
CREATE TABLE IF NOT EXISTS interview_rounds (
    round_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT UNSIGNED NOT NULL,
    round_number INT UNSIGNED NOT NULL,
    round_name VARCHAR(100) NOT NULL,
    round_type VARCHAR(50) NOT NULL,
    scheduled_start DATETIME NOT NULL,
    scheduled_end DATETIME NOT NULL,
    mode VARCHAR(20) NOT NULL,
    venue VARCHAR(255) NULL,
    meeting_link VARCHAR(500) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT fk_interview_rounds_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT uq_interview_round_number UNIQUE (drive_id, round_number),
    CONSTRAINT chk_interview_round_time CHECK (scheduled_end >= scheduled_start),
    INDEX idx_interview_rounds_drive (drive_id),
    INDEX idx_interview_rounds_status (status)
) ENGINE=InnoDB;

-- 27. interview_participants
CREATE TABLE IF NOT EXISTS interview_participants (
    participant_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    round_id BIGINT UNSIGNED NOT NULL,
    application_id BIGINT UNSIGNED NOT NULL,
    confirmation_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    attendance_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    result_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    confirmed_at DATETIME NULL,
    remarks TEXT NULL,
    CONSTRAINT fk_interview_participants_round
        FOREIGN KEY (round_id) REFERENCES interview_rounds(round_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_interview_participants_application
        FOREIGN KEY (application_id) REFERENCES applications(application_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT uq_interview_participant UNIQUE (round_id, application_id),
    INDEX idx_interview_participants_round (round_id),
    INDEX idx_interview_participants_application (application_id),
    INDEX idx_interview_participants_attendance (attendance_status)
) ENGINE=InnoDB;

-- 28. offers
CREATE TABLE IF NOT EXISTS offers (
    offer_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT UNSIGNED NOT NULL,
    student_id BIGINT UNSIGNED NOT NULL,
    company_id BIGINT UNSIGNED NOT NULL,
    drive_id BIGINT UNSIGNED NOT NULL,
    offer_type VARCHAR(30) NOT NULL,
    ctc DECIMAL(10,2) NULL,
    stipend DECIMAL(10,2) NULL,
    offer_date DATE NULL,
    joining_date DATE NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    is_accepted TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_offers_application
        FOREIGN KEY (application_id) REFERENCES applications(application_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_offers_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_offers_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_offers_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_offer_ctc CHECK (ctc IS NULL OR ctc >= 0),
    CONSTRAINT chk_offer_stipend CHECK (stipend IS NULL OR stipend >= 0),
    CONSTRAINT chk_offer_acceptance CHECK (is_accepted IN (0,1)),
    INDEX idx_offers_application (application_id),
    INDEX idx_offers_student (student_id),
    INDEX idx_offers_company (company_id),
    INDEX idx_offers_drive (drive_id),
    INDEX idx_offers_status (status)
) ENGINE=InnoDB;

-- ================================================================
-- 5. DOCUMENTS & COMMUNICATION
-- ================================================================

-- 29. document_types
CREATE TABLE IF NOT EXISTS document_types (
    document_type_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    type_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NULL
) ENGINE=InnoDB;

-- 30. documents
CREATE TABLE IF NOT EXISTS documents (
    document_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    document_type_id INT UNSIGNED NOT NULL,
    student_id BIGINT UNSIGNED NULL,
    company_id BIGINT UNSIGNED NULL,
    drive_id BIGINT UNSIGNED NULL,
    application_id BIGINT UNSIGNED NULL,
    offer_id BIGINT UNSIGNED NULL,
    uploaded_by BIGINT UNSIGNED NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    file_size BIGINT UNSIGNED NOT NULL,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_documents_type
        FOREIGN KEY (document_type_id) REFERENCES document_types(document_type_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_documents_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_documents_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_documents_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_documents_application
        FOREIGN KEY (application_id) REFERENCES applications(application_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_documents_offer
        FOREIGN KEY (offer_id) REFERENCES offers(offer_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_documents_uploader
        FOREIGN KEY (uploaded_by) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT uq_documents_stored_file UNIQUE (stored_file_name),
    CONSTRAINT chk_documents_file_size CHECK (file_size >= 0),
    INDEX idx_documents_student (student_id),
    INDEX idx_documents_company (company_id),
    INDEX idx_documents_drive (drive_id),
    INDEX idx_documents_application (application_id),
    INDEX idx_documents_offer (offer_id),
    INDEX idx_documents_type (document_type_id),
    INDEX idx_documents_uploader (uploaded_by)
) ENGINE=InnoDB;

-- 31. notifications
CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    scheduled_at DATETIME NULL,
    sent_at DATETIME NULL,
    read_at DATETIME NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    INDEX idx_notifications_user (user_id),
    INDEX idx_notifications_status (status),
    INDEX idx_notifications_scheduled (scheduled_at),
    INDEX idx_notifications_unread (user_id, read_at, status)
) ENGINE=InnoDB;

-- ================================================================
-- 6. TRAINING & SKILL DEVELOPMENT
-- ================================================================

-- 32. training_events
CREATE TABLE IF NOT EXISTS training_events (
    event_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    created_by BIGINT UNSIGNED NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    event_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    venue VARCHAR(255) NULL,
    meeting_link VARCHAR(500) NULL,
    capacity INT UNSIGNED NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT fk_training_events_creator
        FOREIGN KEY (created_by) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_training_event_time CHECK (end_time >= start_time),
    CONSTRAINT chk_training_capacity CHECK (capacity IS NULL OR capacity > 0),
    INDEX idx_training_events_creator (created_by),
    INDEX idx_training_events_date (event_date),
    INDEX idx_training_events_status (status)
) ENGINE=InnoDB;

-- 33. event_registrations
CREATE TABLE IF NOT EXISTS event_registrations (
    registration_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT UNSIGNED NOT NULL,
    student_id BIGINT UNSIGNED NOT NULL,
    registered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    attendance_status VARCHAR(30) NOT NULL DEFAULT 'REGISTERED',
    CONSTRAINT fk_event_registrations_event
        FOREIGN KEY (event_id) REFERENCES training_events(event_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_event_registrations_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT uq_event_registration UNIQUE (event_id, student_id),
    INDEX idx_event_registrations_event (event_id),
    INDEX idx_event_registrations_student (student_id),
    INDEX idx_event_registrations_attendance (attendance_status)
) ENGINE=InnoDB;

-- 34. resource_categories
CREATE TABLE IF NOT EXISTS resource_categories (
    category_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 35. resources
CREATE TABLE IF NOT EXISTS resources (
    resource_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    category_id INT UNSIGNED NOT NULL,
    uploaded_by BIGINT UNSIGNED NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NULL,
    file_path VARCHAR(500) NULL,
    resource_url VARCHAR(500) NULL,
    company_id BIGINT UNSIGNED NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resources_category
        FOREIGN KEY (category_id) REFERENCES resource_categories(category_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_resources_uploader
        FOREIGN KEY (uploaded_by) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_resources_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    INDEX idx_resources_category (category_id),
    INDEX idx_resources_uploader (uploaded_by),
    INDEX idx_resources_company (company_id),
    INDEX idx_resources_created (created_at)
) ENGINE=InnoDB;

-- 36. mock_tests
CREATE TABLE IF NOT EXISTS mock_tests (
    test_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    created_by BIGINT UNSIGNED NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NULL,
    category VARCHAR(100) NOT NULL,
    duration_minutes INT UNSIGNED NOT NULL,
    total_marks DECIMAL(6,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_mock_tests_creator
        FOREIGN KEY (created_by) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_mock_test_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_mock_test_marks CHECK (total_marks >= 0),
    INDEX idx_mock_tests_creator (created_by),
    INDEX idx_mock_tests_category (category),
    INDEX idx_mock_tests_status (status)
) ENGINE=InnoDB;

-- 37. mock_questions
CREATE TABLE IF NOT EXISTS mock_questions (
    question_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    test_id BIGINT UNSIGNED NOT NULL,
    question_text TEXT NOT NULL,
    option_a TEXT NOT NULL,
    option_b TEXT NOT NULL,
    option_c TEXT NOT NULL,
    option_d TEXT NOT NULL,
    correct_option CHAR(1) NOT NULL,
    marks DECIMAL(5,2) NOT NULL,
    CONSTRAINT fk_mock_questions_test
        FOREIGN KEY (test_id) REFERENCES mock_tests(test_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_mock_question_option CHECK (correct_option IN ('A','B','C','D')),
    CONSTRAINT chk_mock_question_marks CHECK (marks >= 0),
    INDEX idx_mock_questions_test (test_id)
) ENGINE=InnoDB;

-- 38. mock_test_attempts
CREATE TABLE IF NOT EXISTS mock_test_attempts (
    attempt_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    test_id BIGINT UNSIGNED NOT NULL,
    student_id BIGINT UNSIGNED NOT NULL,
    started_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at DATETIME NULL,
    score DECIMAL(6,2) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'IN_PROGRESS',
    CONSTRAINT fk_mock_attempts_test
        FOREIGN KEY (test_id) REFERENCES mock_tests(test_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_mock_attempts_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_mock_attempt_score CHECK (score IS NULL OR score >= 0),
    INDEX idx_mock_attempts_test (test_id),
    INDEX idx_mock_attempts_student (student_id),
    INDEX idx_mock_attempts_status (status)
) ENGINE=InnoDB;

-- 39. mock_test_answers
CREATE TABLE IF NOT EXISTS mock_test_answers (
    answer_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT UNSIGNED NOT NULL,
    question_id BIGINT UNSIGNED NOT NULL,
    selected_option CHAR(1) NULL,
    is_correct TINYINT(1) NOT NULL DEFAULT 0,
    marks_obtained DECIMAL(5,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_mock_answers_attempt
        FOREIGN KEY (attempt_id) REFERENCES mock_test_attempts(attempt_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_mock_answers_question
        FOREIGN KEY (question_id) REFERENCES mock_questions(question_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT uq_mock_answer UNIQUE (attempt_id, question_id),
    CONSTRAINT chk_mock_answer_option CHECK (selected_option IS NULL OR selected_option IN ('A','B','C','D')),
    CONSTRAINT chk_mock_answer_correct CHECK (is_correct IN (0,1)),
    CONSTRAINT chk_mock_answer_marks CHECK (marks_obtained >= 0),
    INDEX idx_mock_answers_attempt (attempt_id),
    INDEX idx_mock_answers_question (question_id)
) ENGINE=InnoDB;

-- 40. mock_interviews
CREATE TABLE IF NOT EXISTS mock_interviews (
    mock_interview_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT UNSIGNED NOT NULL,
    interviewer_id BIGINT UNSIGNED NOT NULL,
    scheduled_at DATETIME NOT NULL,
    mode VARCHAR(20) NOT NULL,
    venue VARCHAR(255) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT fk_mock_interviews_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_mock_interviews_interviewer
        FOREIGN KEY (interviewer_id) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_mock_interviews_student (student_id),
    INDEX idx_mock_interviews_interviewer (interviewer_id),
    INDEX idx_mock_interviews_scheduled (scheduled_at),
    INDEX idx_mock_interviews_status (status)
) ENGINE=InnoDB;

-- 41. mock_interview_feedback
CREATE TABLE IF NOT EXISTS mock_interview_feedback (
    feedback_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    mock_interview_id BIGINT UNSIGNED NOT NULL UNIQUE,
    technical_rating DECIMAL(3,1) NULL,
    communication_rating DECIMAL(3,1) NULL,
    confidence_rating DECIMAL(3,1) NULL,
    overall_rating DECIMAL(3,1) NULL,
    strengths TEXT NULL,
    weaknesses TEXT NULL,
    suggestions TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mock_feedback_interview
        FOREIGN KEY (mock_interview_id) REFERENCES mock_interviews(mock_interview_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_feedback_technical CHECK (technical_rating IS NULL OR technical_rating BETWEEN 0 AND 10),
    CONSTRAINT chk_feedback_communication CHECK (communication_rating IS NULL OR communication_rating BETWEEN 0 AND 10),
    CONSTRAINT chk_feedback_confidence CHECK (confidence_rating IS NULL OR confidence_rating BETWEEN 0 AND 10),
    CONSTRAINT chk_feedback_overall CHECK (overall_rating IS NULL OR overall_rating BETWEEN 0 AND 10),
    INDEX idx_mock_feedback_interview (mock_interview_id)
) ENGINE=InnoDB;

-- ================================================================
-- 7. AI
-- ================================================================

-- 42. resume_analyses
CREATE TABLE IF NOT EXISTS resume_analyses (
    analysis_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    document_id BIGINT UNSIGNED NOT NULL,
    student_id BIGINT UNSIGNED NOT NULL,
    drive_id BIGINT UNSIGNED NULL,
    extracted_text LONGTEXT NULL,
    analysis_score DECIMAL(5,2) NULL,
    formatting_feedback TEXT NULL,
    analysis_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    analyzed_at DATETIME NULL,
    CONSTRAINT fk_resume_analyses_document
        FOREIGN KEY (document_id) REFERENCES documents(document_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_resume_analyses_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_resume_analyses_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT chk_resume_analysis_score CHECK (analysis_score IS NULL OR analysis_score BETWEEN 0 AND 100),
    INDEX idx_resume_analyses_document (document_id),
    INDEX idx_resume_analyses_student (student_id),
    INDEX idx_resume_analyses_drive (drive_id),
    INDEX idx_resume_analyses_status (analysis_status)
) ENGINE=InnoDB;

-- 43. resume_analysis_skills
CREATE TABLE IF NOT EXISTS resume_analysis_skills (
    analysis_skill_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    analysis_id BIGINT UNSIGNED NOT NULL,
    skill_id INT UNSIGNED NOT NULL,
    skill_status VARCHAR(20) NOT NULL,
    confidence_score DECIMAL(5,2) NULL,
    CONSTRAINT fk_resume_analysis_skills_analysis
        FOREIGN KEY (analysis_id) REFERENCES resume_analyses(analysis_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_resume_analysis_skills_skill
        FOREIGN KEY (skill_id) REFERENCES skills(skill_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT uq_resume_analysis_skill UNIQUE (analysis_id, skill_id),
    CONSTRAINT chk_resume_skill_confidence CHECK (confidence_score IS NULL OR confidence_score BETWEEN 0 AND 100),
    INDEX idx_resume_analysis_skills_analysis (analysis_id),
    INDEX idx_resume_analysis_skills_skill (skill_id)
) ENGINE=InnoDB;

-- ================================================================
-- 8. COLLEGE EXECUTIVE / REPORTING
-- ================================================================

-- 44. company_tracker
CREATE TABLE IF NOT EXISTS company_tracker (
    tracker_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    serial_no INT UNSIGNED NOT NULL,
    entry_date DATE NOT NULL,
    deadline DATETIME NOT NULL,
    reference_no VARCHAR(50) NOT NULL UNIQUE,
    employment_type VARCHAR(30) NOT NULL,
    batch VARCHAR(30) NOT NULL,
    company_id BIGINT UNSIGNED NOT NULL,
    event_coordinator_id BIGINT UNSIGNED NOT NULL,
    drive_id BIGINT UNSIGNED NULL,
    students_registered INT UNSIGNED NOT NULL DEFAULT 0,
    students_appeared INT UNSIGNED NOT NULL DEFAULT 0,
    drive_date DATE NOT NULL,
    students_selected INT UNSIGNED NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    remarks TEXT NULL,
    designation_offered VARCHAR(150) NOT NULL,
    pay_package_offered DECIMAL(12,2) NULL,
    company_address VARCHAR(500) NULL,
    organization_type VARCHAR(100) NULL,
    salary DECIMAL(12,2) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_company_tracker_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_company_tracker_coordinator
        FOREIGN KEY (event_coordinator_id) REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_company_tracker_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT chk_company_tracker_counts CHECK (
        students_appeared <= students_registered
        AND students_selected <= students_appeared
    ),
    CONSTRAINT chk_company_tracker_pay CHECK (pay_package_offered IS NULL OR pay_package_offered >= 0),
    CONSTRAINT chk_company_tracker_salary CHECK (salary IS NULL OR salary >= 0),
    INDEX idx_company_tracker_company (company_id),
    INDEX idx_company_tracker_coordinator (event_coordinator_id),
    INDEX idx_company_tracker_drive (drive_id),
    INDEX idx_company_tracker_deadline (deadline),
    INDEX idx_company_tracker_status (status)
) ENGINE=InnoDB;

-- 45. full_time_placement_data
CREATE TABLE IF NOT EXISTS full_time_placement_data (
    placement_data_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT UNSIGNED NOT NULL,
    offer_id BIGINT UNSIGNED NULL,
    company_id BIGINT UNSIGNED NOT NULL,
    department_id INT UNSIGNED NOT NULL,
    candidate_name VARCHAR(150) NOT NULL,
    course VARCHAR(100) NOT NULL,
    contact_no VARCHAR(20) NOT NULL,
    email_id VARCHAR(150) NOT NULL,
    company_name VARCHAR(200) NOT NULL,
    designation_offered VARCHAR(150) NOT NULL,
    pay_package DECIMAL(12,2) NULL,
    year_of_passing YEAR NOT NULL,
    placement_status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_full_time_student
        FOREIGN KEY (student_id) REFERENCES student_profiles(student_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_full_time_offer
        FOREIGN KEY (offer_id) REFERENCES offers(offer_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_full_time_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_full_time_department
        FOREIGN KEY (department_id) REFERENCES departments(department_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_full_time_pay_package CHECK (pay_package IS NULL OR pay_package >= 0),
    INDEX idx_full_time_student (student_id),
    INDEX idx_full_time_offer (offer_id),
    INDEX idx_full_time_company (company_id),
    INDEX idx_full_time_department (department_id),
    INDEX idx_full_time_year (year_of_passing),
    INDEX idx_full_time_status (placement_status)
) ENGINE=InnoDB;

-- 46. annual_report
CREATE TABLE IF NOT EXISTS annual_report (
    annual_report_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    serial_no INT UNSIGNED NOT NULL,
    academic_year_id INT UNSIGNED NOT NULL,
    company_id BIGINT UNSIGNED NOT NULL,
    drive_id BIGINT UNSIGNED NULL,
    department_id INT UNSIGNED NULL,
    date_of_drive DATE NOT NULL,
    course VARCHAR(100) NOT NULL,
    students_placed INT UNSIGNED NOT NULL DEFAULT 0,
    pay_package DECIMAL(12,2) NULL,
    remarks TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_annual_report_year
        FOREIGN KEY (academic_year_id) REFERENCES academic_years(academic_year_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_annual_report_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_annual_report_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_annual_report_department
        FOREIGN KEY (department_id) REFERENCES departments(department_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT chk_annual_report_placed CHECK (students_placed >= 0),
    CONSTRAINT chk_annual_report_package CHECK (pay_package IS NULL OR pay_package >= 0),
    INDEX idx_annual_report_year (academic_year_id),
    INDEX idx_annual_report_company (company_id),
    INDEX idx_annual_report_drive (drive_id),
    INDEX idx_annual_report_department (department_id),
    INDEX idx_annual_report_date (date_of_drive)
) ENGINE=InnoDB;

-- ================================================================
-- MASTER DATA / SEED DATA
-- ================================================================

-- Roles from the project specification.
INSERT INTO roles (role_id, role_name, description) VALUES
(1, 'STUDENT', 'Student user'),
(2, 'PLACEMENT_EXECUTIVE', 'Placement Executive user'),
(3, 'PLACEMENT_COORDINATOR', 'Placement Coordinator user'),
(4, 'COMMITTEE_MEMBER', 'Placement Committee Member user'),
(5, 'HOD', 'Head of Department user'),
(6, 'CONSULTANT', 'Consultant user')
ON DUPLICATE KEY UPDATE
    role_name = VALUES(role_name),
    description = VALUES(description);

-- Permission catalogue used by RBAC.
INSERT INTO permissions (permission_name, description) VALUES
('VIEW_PROFILE', 'View profile information'),
('EDIT_PROFILE', 'Edit own profile information'),
('VIEW_DRIVES', 'View placement drives'),
('APPLY_DRIVE', 'Apply for placement drives'),
('VIEW_APPLICATIONS', 'View application records'),
('MANAGE_USERS', 'Create and manage user accounts'),
('MANAGE_COMPANIES', 'Create and manage company records'),
('MANAGE_DRIVES', 'Create and manage placement drives'),
('MANAGE_NOTICES', 'Create and manage placement notices'),
('APPROVE_NOTICES', 'Approve or reject placement notices'),
('VIEW_ANALYTICS', 'View placement analytics'),
('GENERATE_REPORTS', 'Generate institutional reports'),
('MANAGE_TRAINING', 'Manage training events and resources'),
('UPLOAD_DOCUMENTS', 'Upload documents'),
('VIEW_DOCUMENTS', 'View documents'),
('MANAGE_INTERVIEWS', 'Manage interview rounds and participants'),
('VIEW_AUDIT_LOGS', 'View audit logs')
ON DUPLICATE KEY UPDATE
    permission_name = VALUES(permission_name),
    description = VALUES(description);

-- Student permissions.
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM roles r
CROSS JOIN permissions p
WHERE r.role_name = 'STUDENT'
  AND p.permission_name IN (
      'VIEW_PROFILE', 'EDIT_PROFILE', 'VIEW_DRIVES', 'APPLY_DRIVE',
      'VIEW_APPLICATIONS', 'UPLOAD_DOCUMENTS', 'VIEW_DOCUMENTS', 'VIEW_ANALYTICS'
  );

-- Placement Executive permissions.
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM roles r
CROSS JOIN permissions p
WHERE r.role_name = 'PLACEMENT_EXECUTIVE'
  AND p.permission_name IN (
      'VIEW_PROFILE', 'EDIT_PROFILE', 'VIEW_DRIVES', 'VIEW_APPLICATIONS',
      'MANAGE_USERS', 'MANAGE_COMPANIES', 'MANAGE_DRIVES', 'MANAGE_NOTICES',
      'MANAGE_INTERVIEWS', 'VIEW_ANALYTICS', 'GENERATE_REPORTS',
      'MANAGE_TRAINING', 'UPLOAD_DOCUMENTS', 'VIEW_DOCUMENTS'
  );

-- Placement Coordinator permissions.
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM roles r
CROSS JOIN permissions p
WHERE r.role_name = 'PLACEMENT_COORDINATOR'
  AND p.permission_name IN (
      'VIEW_PROFILE', 'VIEW_DRIVES', 'VIEW_APPLICATIONS', 'MANAGE_DRIVES',
      'MANAGE_NOTICES', 'APPROVE_NOTICES', 'MANAGE_INTERVIEWS',
      'VIEW_ANALYTICS', 'GENERATE_REPORTS', 'VIEW_DOCUMENTS'
  );

-- Committee Member permissions.
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM roles r
CROSS JOIN permissions p
WHERE r.role_name = 'COMMITTEE_MEMBER'
  AND p.permission_name IN (
      'VIEW_PROFILE', 'VIEW_DRIVES', 'VIEW_APPLICATIONS',
      'MANAGE_TRAINING', 'MANAGE_INTERVIEWS', 'VIEW_DOCUMENTS'
  );

-- HOD permissions.
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM roles r
CROSS JOIN permissions p
WHERE r.role_name = 'HOD'
  AND p.permission_name IN (
      'VIEW_PROFILE', 'VIEW_DRIVES', 'VIEW_APPLICATIONS',
      'VIEW_ANALYTICS', 'GENERATE_REPORTS', 'VIEW_DOCUMENTS', 'VIEW_AUDIT_LOGS'
  );

-- Consultant permissions.
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM roles r
CROSS JOIN permissions p
WHERE r.role_name = 'CONSULTANT'
  AND p.permission_name IN (
      'VIEW_PROFILE', 'VIEW_DRIVES', 'VIEW_APPLICATIONS',
      'MANAGE_COMPANIES', 'MANAGE_DRIVES', 'MANAGE_INTERVIEWS',
      'VIEW_DOCUMENTS'
  );

-- Useful department seed rows. Modify codes/names to match the final college list.
INSERT INTO departments (department_code, department_name, status) VALUES
('BSCIT', 'Bachelor of Science in Information Technology', 'ACTIVE'),
('BCS', 'Bachelor of Computer Science', 'ACTIVE'),
('BMS', 'Bachelor of Management Studies', 'ACTIVE')
ON DUPLICATE KEY UPDATE
    department_name = VALUES(department_name),
    status = VALUES(status);

-- Academic year used by the project.
INSERT INTO academic_years (year_name, start_date, end_date, status) VALUES
('2026-27', '2026-06-01', '2027-05-31', 'ACTIVE')
ON DUPLICATE KEY UPDATE
    start_date = VALUES(start_date),
    end_date = VALUES(end_date),
    status = VALUES(status);

-- Document type master data.
INSERT INTO document_types (type_name, description) VALUES
('RESUME', 'Student resume'),
('MARKSHEET', 'Academic marksheet'),
('CERTIFICATE', 'Academic or professional certificate'),
('OFFER_LETTER', 'Company offer letter'),
('SELECTION_LIST', 'Company selection list'),
('JOB_DESCRIPTION', 'Company job description'),
('IDENTITY_DOCUMENT', 'Student identity document'),
('OTHER', 'Other placement-related document')
ON DUPLICATE KEY UPDATE
    description = VALUES(description);

-- Training/resource category master data.
INSERT INTO resource_categories (category_name) VALUES
('PLACEMENT_PREPARATION'),
('APTITUDE'),
('TECHNICAL'),
('INTERVIEW_PREPARATION'),
('RESUME'),
('COMPANY_SPECIFIC'),
('GENERAL')
ON DUPLICATE KEY UPDATE
    category_name = VALUES(category_name);

-- ================================================================
-- BASIC VERIFICATION QUERIES
-- These are SELECT statements only; they do not modify data.
-- ================================================================

SELECT COUNT(*) AS total_tables
FROM information_schema.tables
WHERE table_schema = DATABASE();

SELECT table_name
FROM information_schema.tables
WHERE table_schema = DATABASE()
ORDER BY table_name;

SELECT
    r.role_name,
    p.permission_name
FROM role_permissions rp
JOIN roles r ON r.role_id = rp.role_id
JOIN permissions p ON p.permission_id = rp.permission_id
ORDER BY r.role_id, p.permission_name;

-- ================================================================
-- END OF SCHEMA
-- ================================================================
