-- Seed data for ThakurPlacer - Test Users
-- Run this AFTER the main schema is created
-- Password for all users: "password123" (BCrypt hashed)

USE thakurplacer;

-- Clear existing test data (optional - comment out if you want to keep)
-- DELETE FROM user_sessions;
-- DELETE FROM password_reset_tokens;
-- DELETE FROM audit_logs;
-- DELETE FROM users;

-- Insert Roles (already in schema, but ensuring they exist)
INSERT IGNORE INTO roles (role_id, role_name, description) VALUES
(1, 'STUDENT', 'Student user'),
(2, 'PLACEMENT_EXECUTIVE', 'Placement Executive user'),
(3, 'PLACEMENT_COORDINATOR', 'Placement Coordinator user'),
(4, 'COMMITTEE_MEMBER', 'Placement Committee Member user'),
(5, 'HOD', 'Head of Department user'),
(6, 'CONSULTANT', 'Consultant user');

-- Password hash for "password123" with BCrypt cost 12
-- Generated: BCrypt.hashpw("password123", BCrypt.gensalt(12))
SET @pwd_hash = '$2a$12$BFxBvCMmOv0FmSJAhlqyeOKYd.I0OWDE9x1xX49bTBY00Om3Fyt2W';

-- Insert Users
-- Placement Executive
INSERT INTO users (role_id, full_name, email, password_hash, phone, status)
VALUES (2, 'Rajesh Kumar', 'executive@thakurplacer.com', @pwd_hash, '9876543210', 'ACTIVE')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), password_hash=VALUES(password_hash), status=VALUES(status);

-- Placement Coordinator
INSERT INTO users (role_id, full_name, email, password_hash, phone, status)
VALUES (3, 'Priya Sharma', 'coordinator@thakurplacer.com', @pwd_hash, '9876543211', 'ACTIVE')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), password_hash=VALUES(password_hash), status=VALUES(status);

-- HOD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status)
VALUES (5, 'Dr. Amit Patel', 'hod@thakurplacer.com', @pwd_hash, '9876543212', 'ACTIVE')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), password_hash=VALUES(password_hash), status=VALUES(status);

-- Committee Member
INSERT INTO users (role_id, full_name, email, password_hash, phone, status)
VALUES (4, 'Sneha Reddy', 'committee@thakurplacer.com', @pwd_hash, '9876543213', 'ACTIVE')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), password_hash=VALUES(password_hash), status=VALUES(status);

-- Consultant
INSERT INTO users (role_id, full_name, email, password_hash, phone, status)
VALUES (6, 'Vikram Singh', 'consultant@thakurplacer.com', @pwd_hash, '9876543214', 'ACTIVE')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), password_hash=VALUES(password_hash), status=VALUES(status);

-- Students (using department_id from departments table)
-- Assuming departments: 1=BSCIT, 2=BCS, 3=BMS
INSERT INTO users (role_id, full_name, email, password_hash, phone, status) VALUES
(1, 'Arjun Mehta', 'arjun.mehta@student.com', @pwd_hash, '9123456780', 'ACTIVE'),
(1, 'Kavya Nair', 'kavya.nair@student.com', @pwd_hash, '9123456781', 'ACTIVE'),
(1, 'Rohan Desai', 'rohan.desai@student.com', @pwd_hash, '9123456782', 'ACTIVE'),
(1, 'Pooja Gupta', 'pooja.gupta@student.com', @pwd_hash, '9123456783', 'ACTIVE'),
(1, 'Aditya Joshi', 'aditya.joshi@student.com', @pwd_hash, '9123456784', 'ACTIVE')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), password_hash=VALUES(password_hash), status=VALUES(status);

-- Create Student Profiles (linked to users above)
-- Get user_ids for students (assuming auto-increment starts after the 5 staff users)
INSERT INTO student_profiles (user_id, roll_number, department_id, date_of_birth, gender, address, graduation_year, profile_status)
SELECT u.user_id, 
       CONCAT('STU', LPAD(u.user_id, 5, '0')),
       1,  -- BSCIT
       '2003-05-15',
       'MALE',
       'Mumbai, Maharashtra',
       2025,
       'ACTIVE'
FROM users u
WHERE u.email IN ('arjun.mehta@student.com', 'rohan.desai@student.com', 'aditya.joshi@student.com')
ON DUPLICATE KEY UPDATE roll_number=VALUES(roll_number);

INSERT INTO student_profiles (user_id, roll_number, department_id, date_of_birth, gender, address, graduation_year, profile_status)
SELECT u.user_id, 
       CONCAT('STU', LPAD(u.user_id, 5, '0')),
       2,  -- BCS
       '2003-08-22',
       'FEMALE',
       'Pune, Maharashtra',
       2025,
       'ACTIVE'
FROM users u
WHERE u.email = 'kavya.nair@student.com'
ON DUPLICATE KEY UPDATE roll_number=VALUES(roll_number);

INSERT INTO student_profiles (user_id, roll_number, department_id, date_of_birth, gender, address, graduation_year, profile_status)
SELECT u.user_id, 
       CONCAT('STU', LPAD(u.user_id, 5, '0')),
       3,  -- BMS
       '2003-11-10',
       'FEMALE',
       'Delhi, NCR',
       2025,
       'ACTIVE'
FROM users u
WHERE u.email = 'pooja.gupta@student.com'
ON DUPLICATE KEY UPDATE roll_number=VALUES(roll_number);

-- Sample Academic Records for Students
INSERT INTO student_academic_records (student_id, academic_year_id, semester, cgpa, percentage, active_backlogs, total_backlogs, verified, verified_by)
SELECT sp.student_id, ay.academic_year_id, 1, 8.50, 85.00, 0, 0, 1, u.user_id
FROM student_profiles sp
JOIN users u ON sp.user_id = u.user_id
JOIN academic_years ay ON ay.year_name = '2026-27'
WHERE u.email IN ('arjun.mehta@student.com', 'kavya.nair@student.com', 'rohan.desai@student.com', 'pooja.gupta@student.com', 'aditya.joshi@student.com')
ON DUPLICATE KEY UPDATE cgpa=VALUES(cgpa), percentage=VALUES(percentage);

INSERT INTO student_academic_records (student_id, academic_year_id, semester, cgpa, percentage, active_backlogs, total_backlogs, verified, verified_by)
SELECT sp.student_id, ay.academic_year_id, 2, 8.75, 87.50, 0, 0, 1, u.user_id
FROM student_profiles sp
JOIN users u ON sp.user_id = u.user_id
JOIN academic_years ay ON ay.year_name = '2026-27'
WHERE u.email IN ('arjun.mehta@student.com', 'kavya.nair@student.com', 'rohan.desai@student.com', 'pooja.gupta@student.com', 'aditya.joshi@student.com')
ON DUPLICATE KEY UPDATE cgpa=VALUES(cgpa), percentage=VALUES(percentage);

-- Sample Skills
INSERT IGNORE INTO skills (skill_name, category, description) VALUES
('Java', 'PROGRAMMING', 'Java programming language'),
('Python', 'PROGRAMMING', 'Python programming language'),
('SQL', 'DATABASE', 'Structured Query Language'),
('Spring Boot', 'FRAMEWORK', 'Spring Boot framework'),
('React', 'FRONTEND', 'React JavaScript library'),
('JavaScript', 'PROGRAMMING', 'JavaScript programming language'),
('HTML/CSS', 'FRONTEND', 'Markup and styling'),
('Git', 'TOOLS', 'Version control system'),
('Docker', 'TOOLS', 'Containerization platform'),
('AWS', 'CLOUD', 'Amazon Web Services');

-- Student Skills
INSERT INTO student_skills (student_id, skill_id, proficiency_level, years_experience)
SELECT sp.student_id, s.skill_id, 'INTERMEDIATE', 1.5
FROM student_profiles sp
JOIN users u ON sp.user_id = u.user_id
JOIN skills s ON s.skill_name IN ('Java', 'SQL', 'Spring Boot', 'Git')
WHERE u.email = 'arjun.mehta@student.com'
ON DUPLICATE KEY UPDATE proficiency_level=VALUES(proficiency_level);

INSERT INTO student_skills (student_id, skill_id, proficiency_level, years_experience)
SELECT sp.student_id, s.skill_id, 'ADVANCED', 2.0
FROM student_profiles sp
JOIN users u ON sp.user_id = u.user_id
JOIN skills s ON s.skill_name IN ('Python', 'React', 'JavaScript', 'HTML/CSS')
WHERE u.email = 'kavya.nair@student.com'
ON DUPLICATE KEY UPDATE proficiency_level=VALUES(proficiency_level);

INSERT INTO student_skills (student_id, skill_id, proficiency_level, years_experience)
SELECT sp.student_id, s.skill_id, 'BEGINNER', 1.0
FROM student_profiles sp
JOIN users u ON sp.user_id = u.user_id
JOIN skills s ON s.skill_name IN ('Java', 'SQL', 'Docker', 'AWS')
WHERE u.email = 'rohan.desai@student.com'
ON DUPLICATE KEY UPDATE proficiency_level=VALUES(proficiency_level);

-- Sample Companies
INSERT IGNORE INTO companies (company_name, industry, website, company_email, company_phone, address, status) VALUES
('TCS', 'IT Services', 'https://www.tcs.com', 'careers@tcs.com', '022-67789000', 'Mumbai, Maharashtra', 'ACTIVE'),
('Infosys', 'IT Services', 'https://www.infosys.com', 'careers@infosys.com', '080-28520261', 'Bangalore, Karnataka', 'ACTIVE'),
('Wipro', 'IT Services', 'https://www.wipro.com', 'careers@wipro.com', '080-28440011', 'Bangalore, Karnataka', 'ACTIVE'),
('Accenture', 'Consulting', 'https://www.accenture.com', 'careers@accenture.com', '022-40880000', 'Mumbai, Maharashtra', 'ACTIVE'),
('Capgemini', 'IT Services', 'https://www.capgemini.com', 'careers@capgemini.com', '022-61980000', 'Mumbai, Maharashtra', 'ACTIVE');

-- Sample Company Contacts
INSERT INTO company_contacts (company_id, contact_name, designation, email, phone, is_primary)
SELECT c.company_id, 'HR Manager', 'HR Manager', 'hr@tcs.com', '022-67789001', 1
FROM companies c WHERE c.company_name = 'TCS'
ON DUPLICATE KEY UPDATE contact_name=VALUES(contact_name);

INSERT INTO company_contacts (company_id, contact_name, designation, email, phone, is_primary)
SELECT c.company_id, 'Talent Acquisition Lead', 'Talent Acquisition Lead', 'talent@infosys.com', '080-28520262', 1
FROM companies c WHERE c.company_name = 'Infosys'
ON DUPLICATE KEY UPDATE contact_name=VALUES(contact_name);

-- Show created users
SELECT u.user_id, u.role_id, r.role_name, u.full_name, u.email, u.status
FROM users u
JOIN roles r ON u.role_id = r.role_id
ORDER BY u.role_id, u.user_id;

-- Show student profiles
SELECT sp.student_id, sp.roll_number, u.full_name, u.email, d.department_name, sp.graduation_year
FROM student_profiles sp
JOIN users u ON sp.user_id = u.user_id
JOIN departments d ON sp.department_id = d.department_id
ORDER BY sp.student_id;