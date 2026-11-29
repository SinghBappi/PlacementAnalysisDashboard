-- ===========================================================================
-- ThakurPlacer: 100 Student Roster Seed & Import Script
-- Academic Year: 2026-2027 | Department: B.Sc. IT
-- Numbering Range: 261700 through 261799
-- ===========================================================================
START TRANSACTION;

-- 261700 | Rohan Kumar Desai | EXISTING_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Rohan Kumar Desai', 'rohan.desai@student.com', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'rohan.desai@student.com');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261700', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'rohan.desai@student.com' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261700');

-- 261701 | Demo Student 261701 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261701', 'demo.261701@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261701@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261701', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261701@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261701');

-- 261702 | Nidhi Sharma | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Nidhi Sharma', 'nidhi.sharma.261702@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'nidhi.sharma.261702@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261702', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'nidhi.sharma.261702@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261702');

-- 261703 | Bhavesh More | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Bhavesh More', 'bhavesh.more.261703@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'bhavesh.more.261703@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261703', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'bhavesh.more.261703@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261703');

-- 261704 | Eshan Kumar | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Eshan Kumar', 'eshan.kumar.261704@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'eshan.kumar.261704@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261704', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'eshan.kumar.261704@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261704');

-- 261705 | Tej Panchal | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Tej Panchal', 'tej.panchal.261705@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'tej.panchal.261705@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261705', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'tej.panchal.261705@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261705');

-- 261706 | Bhumi Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Bhumi Singh', 'bhumi.singh.261706@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'bhumi.singh.261706@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261706', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'bhumi.singh.261706@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261706');

-- 261707 | Atharv Desai | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Atharv Desai', 'atharv.desai.261707@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'atharv.desai.261707@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261707', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'atharv.desai.261707@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261707');

-- 261708 | Roshan Kumar Dubey | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Roshan Kumar Dubey', 'roshan.kumar.dubey.261708@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'roshan.kumar.dubey.261708@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261708', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'roshan.kumar.dubey.261708@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261708');

-- 261709 | Bappi Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Bappi Singh', 'bappi.singh.261709@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'bappi.singh.261709@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261709', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'bappi.singh.261709@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261709');

-- 261710 | Yash Bhave | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Yash Bhave', 'yash.bhave.261710@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'yash.bhave.261710@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261710', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'yash.bhave.261710@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261710');

-- 261711 | Demo Student 261711 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261711', 'demo.261711@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261711@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261711', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261711@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261711');

-- 261712 | Jagrat Mogaveera | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Jagrat Mogaveera', 'jagrat.mogaveera.261712@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'jagrat.mogaveera.261712@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261712', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'jagrat.mogaveera.261712@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261712');

-- 261713 | Khushi Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Khushi Singh', 'khushi.singh.261713@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'khushi.singh.261713@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261713', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'khushi.singh.261713@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261713');

-- 261714 | Jainam Jain | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Jainam Jain', 'jainam.jain.261714@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'jainam.jain.261714@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261714', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'jainam.jain.261714@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261714');

-- 261715 | Mohit Gupta | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Mohit Gupta', 'mohit.gupta.261715@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'mohit.gupta.261715@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261715', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'mohit.gupta.261715@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261715');

-- 261716 | Omraj Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Omraj Singh', 'omraj.singh.261716@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'omraj.singh.261716@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261716', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'omraj.singh.261716@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261716');

-- 261717 | Bikram Shrestha | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Bikram Shrestha', 'bikram.shrestha.261717@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'bikram.shrestha.261717@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261717', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'bikram.shrestha.261717@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261717');

-- 261718 | Bhumi Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Bhumi Singh', 'bhumi.singh.261718@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'bhumi.singh.261718@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261718', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'bhumi.singh.261718@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261718');

-- 261719 | Ayush Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Ayush Singh', 'ayush.singh.261719@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'ayush.singh.261719@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261719', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'ayush.singh.261719@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261719');

-- 261720 | Demo Student 261720 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261720', 'demo.261720@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261720@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261720', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261720@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261720');

-- 261721 | Demo Student 261721 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261721', 'demo.261721@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261721@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261721', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261721@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261721');

-- 261722 | Satyam yadav | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Satyam yadav', 'satyam.yadav.261722@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'satyam.yadav.261722@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261722', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'satyam.yadav.261722@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261722');

-- 261723 | Haresh Prajapati | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Haresh Prajapati', 'haresh.prajapati.261723@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'haresh.prajapati.261723@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261723', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'haresh.prajapati.261723@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261723');

-- 261724 | Priyanshu Pandey | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Priyanshu Pandey', 'priyanshu.pandey.261724@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'priyanshu.pandey.261724@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261724', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'priyanshu.pandey.261724@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261724');

-- 261725 | Tuhin Maji | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Tuhin Maji', 'tuhin.maji.261725@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'tuhin.maji.261725@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261725', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'tuhin.maji.261725@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261725');

-- 261726 | Sneha Dubey | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Sneha Dubey', 'sneha.dubey.261726@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'sneha.dubey.261726@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261726', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'sneha.dubey.261726@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261726');

-- 261727 | Preet Jain | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Preet Jain', 'preet.jain.261727@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'preet.jain.261727@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261727', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'preet.jain.261727@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261727');

-- 261728 | Harshit Prajapati | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Harshit Prajapati', 'harshit.prajapati.261728@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'harshit.prajapati.261728@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261728', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'harshit.prajapati.261728@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261728');

-- 261729 | Omkar Prajapati | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Omkar Prajapati', 'omkar.prajapati.261729@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'omkar.prajapati.261729@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261729', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'omkar.prajapati.261729@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261729');

-- 261730 | Shivani Mishra | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Shivani Mishra', 'shivani.mishra.261730@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'shivani.mishra.261730@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261730', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'shivani.mishra.261730@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261730');

-- 261731 | Harsh Aair | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Harsh Aair', 'harsh.aair.261731@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'harsh.aair.261731@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261731', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'harsh.aair.261731@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261731');

-- 261732 | Sanika Rewde | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Sanika Rewde', 'sanika.rewde.261732@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'sanika.rewde.261732@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261732', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'sanika.rewde.261732@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261732');

-- 261733 | Ujjal Samanta | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Ujjal Samanta', 'ujjal.samanta.261733@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'ujjal.samanta.261733@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261733', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'ujjal.samanta.261733@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261733');

-- 261734 | Kunal Shetty | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Kunal Shetty', 'kunal.shetty.261734@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'kunal.shetty.261734@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261734', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'kunal.shetty.261734@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261734');

-- 261735 | Nandani Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Nandani Singh', 'nandani.singh.261735@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'nandani.singh.261735@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261735', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'nandani.singh.261735@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261735');

-- 261736 | Demo Student 261736 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261736', 'demo.261736@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261736@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261736', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261736@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261736');

-- 261737 | Demo Student 261737 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261737', 'demo.261737@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261737@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261737', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261737@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261737');

-- 261738 | Manav chaurasia | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Manav chaurasia', 'manav.chaurasia.261738@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'manav.chaurasia.261738@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261738', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'manav.chaurasia.261738@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261738');

-- 261739 | Vinit Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Vinit Singh', 'vinit.singh.261739@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'vinit.singh.261739@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261739', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'vinit.singh.261739@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261739');

-- 261740 | Devisri chirraboina | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Devisri chirraboina', 'devisri.chirraboina.261740@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'devisri.chirraboina.261740@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261740', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'devisri.chirraboina.261740@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261740');

-- 261741 | Shivani Pandey | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Shivani Pandey', 'shivani.pandey.261741@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'shivani.pandey.261741@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261741', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'shivani.pandey.261741@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261741');

-- 261742 | Anushka Arwari | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Anushka Arwari', 'anushka.arwari.261742@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'anushka.arwari.261742@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261742', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'anushka.arwari.261742@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261742');

-- 261743 | Janvi Verma | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Janvi Verma', 'janvi.verma.261743@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'janvi.verma.261743@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261743', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'janvi.verma.261743@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261743');

-- 261744 | Mustansir Badani | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Mustansir Badani', 'mustansir.badani.261744@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'mustansir.badani.261744@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261744', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'mustansir.badani.261744@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261744');

-- 261745 | Demo Student 261745 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261745', 'demo.261745@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261745@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261745', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261745@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261745');

-- 261746 | Abhay Verma | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Abhay Verma', 'abhay.verma.261746@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'abhay.verma.261746@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261746', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'abhay.verma.261746@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261746');

-- 261747 | Saarah shaikh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Saarah shaikh', 'saarah.shaikh.261747@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'saarah.shaikh.261747@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261747', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'saarah.shaikh.261747@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261747');

-- 261748 | Karan Gupta | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Karan Gupta', 'karan.gupta.261748@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'karan.gupta.261748@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261748', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'karan.gupta.261748@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261748');

-- 261749 | Mansi Patel | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Mansi Patel', 'mansi.patel.261749@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'mansi.patel.261749@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261749', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'mansi.patel.261749@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261749');

-- 261750 | Pooja jaiswar | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Pooja jaiswar', 'pooja.jaiswar.261750@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'pooja.jaiswar.261750@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261750', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'pooja.jaiswar.261750@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261750');

-- 261751 | Satyarth Shukla | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Satyarth Shukla', 'satyarth.shukla.261751@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'satyarth.shukla.261751@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261751', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'satyarth.shukla.261751@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261751');

-- 261752 | Rishika Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Rishika Singh', 'rishika.singh.261752@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'rishika.singh.261752@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261752', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'rishika.singh.261752@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261752');

-- 261753 | Aaryan Malvadkar | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Aaryan Malvadkar', 'aaryan.malvadkar.261753@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'aaryan.malvadkar.261753@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261753', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'aaryan.malvadkar.261753@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261753');

-- 261754 | Demo Student 261754 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261754', 'demo.261754@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261754@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261754', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261754@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261754');

-- 261755 | Arnav bodke | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Arnav bodke', 'arnav.bodke.261755@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'arnav.bodke.261755@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261755', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'arnav.bodke.261755@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261755');

-- 261756 | Rajat Ghosh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Rajat Ghosh', 'rajat.ghosh.261756@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'rajat.ghosh.261756@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261756', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'rajat.ghosh.261756@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261756');

-- 261757 | Pragati Thakur | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Pragati Thakur', 'pragati.thakur.261757@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'pragati.thakur.261757@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261757', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'pragati.thakur.261757@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261757');

-- 261758 | Yash Urwa | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Yash Urwa', 'yash.urwa.261758@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'yash.urwa.261758@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261758', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'yash.urwa.261758@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261758');

-- 261759 | Faiz chaudhary | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Faiz chaudhary', 'faiz.chaudhary.261759@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'faiz.chaudhary.261759@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261759', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'faiz.chaudhary.261759@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261759');

-- 261760 | Aakansha Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Aakansha Singh', 'aakansha.singh.261760@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'aakansha.singh.261760@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261760', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'aakansha.singh.261760@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261760');

-- 261761 | Rohan Meshram | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Rohan Meshram', 'rohan.meshram.261761@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'rohan.meshram.261761@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261761', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'rohan.meshram.261761@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261761');

-- 261762 | Demo Student 261762 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261762', 'demo.261762@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261762@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261762', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261762@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261762');

-- 261763 | Demo Student 261763 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261763', 'demo.261763@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261763@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261763', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261763@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261763');

-- 261764 | Demo Student 261764 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261764', 'demo.261764@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261764@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261764', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261764@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261764');

-- 261765 | Summit Sutare | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Summit Sutare', 'summit.sutare.261765@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'summit.sutare.261765@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261765', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'summit.sutare.261765@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261765');

-- 261766 | Vikas Yadav | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Vikas Yadav', 'vikas.yadav.261766@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'vikas.yadav.261766@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261766', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'vikas.yadav.261766@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261766');

-- 261767 | Demo Student 261767 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261767', 'demo.261767@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261767@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261767', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261767@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261767');

-- 261768 | KANAK JAISWAL | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'KANAK JAISWAL', 'kanak.jaiswal.261768@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'kanak.jaiswal.261768@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261768', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'kanak.jaiswal.261768@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261768');

-- 261769 | Aryan Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Aryan Singh', 'aryan.singh.261769@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'aryan.singh.261769@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261769', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'aryan.singh.261769@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261769');

-- 261770 | Rajeev Mandover | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Rajeev Mandover', 'rajeev.mandover.261770@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'rajeev.mandover.261770@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261770', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'rajeev.mandover.261770@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261770');

-- 261771 | Aryan Dube | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Aryan Dube', 'aryan.dube.261771@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'aryan.dube.261771@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261771', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'aryan.dube.261771@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261771');

-- 261772 | Sujal Atak | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Sujal Atak', 'sujal.atak.261772@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'sujal.atak.261772@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261772', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'sujal.atak.261772@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261772');

-- 261773 | Sakshi Chavan | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Sakshi Chavan', 'sakshi.chavan.261773@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'sakshi.chavan.261773@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261773', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'sakshi.chavan.261773@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261773');

-- 261774 | Sahil Tiwari | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Sahil Tiwari', 'sahil.tiwari.261774@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'sahil.tiwari.261774@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261774', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'sahil.tiwari.261774@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261774');

-- 261775 | Omkar Satam | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Omkar Satam', 'omkar.satam.261775@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'omkar.satam.261775@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261775', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'omkar.satam.261775@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261775');

-- 261776 | Riya yadav | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Riya yadav', 'riya.yadav.261776@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'riya.yadav.261776@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261776', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'riya.yadav.261776@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261776');

-- 261777 | Demo Student 261777 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261777', 'demo.261777@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261777@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261777', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261777@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261777');

-- 261778 | Abhishek Pulami | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Abhishek Pulami', 'abhishek.pulami.261778@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'abhishek.pulami.261778@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261778', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'abhishek.pulami.261778@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261778');

-- 261779 | Demo Student 261779 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261779', 'demo.261779@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261779@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261779', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261779@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261779');

-- 261780 | khushi Gupta | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'khushi Gupta', 'khushi.gupta.261780@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'khushi.gupta.261780@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261780', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'khushi.gupta.261780@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261780');

-- 261781 | Vedant Singh | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Vedant Singh', 'vedant.singh.261781@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'vedant.singh.261781@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261781', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'vedant.singh.261781@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261781');

-- 261782 | Demo Student 261782 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261782', 'demo.261782@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261782@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261782', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261782@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261782');

-- 261783 | Disha Pal | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Disha Pal', 'disha.pal.261783@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'disha.pal.261783@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261783', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'disha.pal.261783@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261783');

-- 261784 | Shreya Gholap | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Shreya Gholap', 'shreya.gholap.261784@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'shreya.gholap.261784@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261784', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'shreya.gholap.261784@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261784');

-- 261785 | Demo Student 261785 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261785', 'demo.261785@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261785@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261785', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261785@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261785');

-- 261786 | Sweta Jaiswar | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Sweta Jaiswar', 'sweta.jaiswar.261786@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'sweta.jaiswar.261786@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261786', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'sweta.jaiswar.261786@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261786');

-- 261787 | Shreeya Ambekar | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Shreeya Ambekar', 'shreeya.ambekar.261787@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'shreeya.ambekar.261787@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261787', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'shreeya.ambekar.261787@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261787');

-- 261788 | Gauri Tiwari | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Gauri Tiwari', 'gauri.tiwari.261788@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'gauri.tiwari.261788@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261788', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'gauri.tiwari.261788@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261788');

-- 261789 | Leena Talukder | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Leena Talukder', 'leena.talukder.261789@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'leena.talukder.261789@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261789', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'leena.talukder.261789@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261789');

-- 261790 | Sai Prasad | SUPPLIED_CONFIRMED
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Sai Prasad', 'sai.prasad.261790@student.tcsc.edu.in', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'ACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'sai.prasad.261790@student.tcsc.edu.in');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261790', 1, 2027, 'ACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'sai.prasad.261790@student.tcsc.edu.in' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261790');

-- 261791 | Demo Student 261791 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261791', 'demo.261791@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261791@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261791', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261791@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261791');

-- 261792 | Demo Student 261792 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261792', 'demo.261792@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261792@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261792', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261792@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261792');

-- 261793 | Demo Student 261793 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261793', 'demo.261793@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261793@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261793', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261793@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261793');

-- 261794 | Demo Student 261794 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261794', 'demo.261794@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261794@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261794', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261794@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261794');

-- 261795 | Demo Student 261795 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261795', 'demo.261795@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261795@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261795', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261795@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261795');

-- 261796 | Demo Student 261796 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261796', 'demo.261796@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261796@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261796', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261796@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261796');

-- 261797 | Demo Student 261797 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261797', 'demo.261797@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261797@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261797', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261797@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261797');

-- 261798 | Demo Student 261798 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261798', 'demo.261798@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261798@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261798', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261798@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261798');

-- 261799 | Demo Student 261799 | SYNTHETIC_TEST_RECORD
INSERT INTO users (role_id, full_name, email, password_hash, phone, status, created_at, updated_at) SELECT 1, 'Demo Student 261799', 'demo.261799@example.invalid', '$2a$10$e8wS.gW/1Yf03d508u/d0uN5fT1o8z92y/ZfJg3o/p/s8/o.', NULL, 'INACTIVE', NOW(), NOW() WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.261799@example.invalid');
INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, profile_status, created_at, updated_at) SELECT u.user_id, '261799', 1, 2027, 'INACTIVE', NOW(), NOW() FROM users u WHERE u.email = 'demo.261799@example.invalid' AND NOT EXISTS (SELECT 1 FROM student_profiles WHERE roll_number = '261799');

COMMIT;

-- Verification Query:
SELECT COUNT(DISTINCT roll_number) AS total_roster_count FROM student_profiles WHERE roll_number >= '261700' AND roll_number <= '261799';
