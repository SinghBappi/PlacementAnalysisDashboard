-- ============================================================================
-- ThakurPlacer - Module 2 Database Migration & Seed Data Script
-- Database: thakurplacer (MySQL 8.0 / 8.4)
-- Purpose: Seed departments, document types, master skills, and sample data.
-- ============================================================================

USE `thakurplacer`;

-- 1. Departments Seed
INSERT INTO `departments` (`department_id`, `department_code`, `department_name`, `status`)
VALUES 
    (1, 'BSCIT', 'Bachelor of Science in Information Technology', 'ACTIVE'),
    (2, 'BCS', 'Bachelor of Computer Science', 'ACTIVE'),
    (3, 'BMS', 'Bachelor of Management Studies', 'ACTIVE')
ON DUPLICATE KEY UPDATE `department_name` = VALUES(`department_name`), `status` = VALUES(`status`);

-- 2. Document Types Seed
INSERT INTO `document_types` (`document_type_id`, `type_name`, `description`)
VALUES
    (1, 'RESUME', 'Student primary placement curriculum vitae (PDF, DOC, DOCX)'),
    (2, 'MARKSHEET', 'Semester-wise academic marksheets, grade cards, transcripts'),
    (3, 'CERTIFICATE', 'Technical course certifications, workshop awards, hackathons'),
    (4, 'OFFER_LETTER', 'Official corporate placement and internship offer letters'),
    (5, 'SELECTION_LIST', 'Official list of candidates selected by recruiter'),
    (6, 'JOB_DESCRIPTION', 'Company drive JD document detailing roles and CTC'),
    (7, 'IDENTITY_DOCUMENT', 'College identity card, national identification card, or passport'),
    (8, 'OTHER', 'Other supporting placement and academic documents'),
    (9, 'SHORTLIST_LIST', 'Drive shortlisted candidate list published by Placement Cell')
ON DUPLICATE KEY UPDATE `type_name` = VALUES(`type_name`), `description` = VALUES(`description`);

-- 3. Master Technical & Professional Skills Seed
INSERT INTO `skills` (`skill_name`, `category`, `description`)
VALUES
    ('Java', 'Programming Languages', 'Core Java, Collections, Multithreading, OOP concepts'),
    ('Python', 'Programming Languages', 'Python programming, data structures, scripting'),
    ('SQL', 'Databases', 'Relational database design, queries, indexing, MySQL, PostgreSQL'),
    ('HTML5/CSS3', 'Web Technologies', 'Modern semantic web design, responsive layouts, CSS Flexbox/Grid'),
    ('JavaScript', 'Web Technologies', 'ES6+, DOM manipulation, asynchronous programming, fetch/AJAX'),
    ('React.js', 'Web Technologies', 'Component architecture, hooks, state management'),
    ('Node.js', 'Web Technologies', 'Server-side JavaScript, Express.js APIs, async I/O'),
    ('Spring Boot', 'Frameworks', 'Enterprise microservices, REST APIs, Spring Data JPA'),
    ('Hibernate', 'Frameworks', 'ORM persistence framework for relational data'),
    ('Git & GitHub', 'Tools & Platforms', 'Version control, branching strategies, PR workflows'),
    ('Docker', 'Tools & Platforms', 'Containerization, Dockerfile, multi-container orchestration'),
    ('Linux / Bash', 'Tools & Platforms', 'Command-line navigation, shell scripting, server administration'),
    ('AWS Cloud', 'Tools & Platforms', 'EC2, S3, RDS, Lambda cloud infrastructure fundamentals'),
    ('MongoDB', 'Databases', 'NoSQL document database, aggregation pipelines'),
    ('C++', 'Programming Languages', 'High-performance computing, STL, memory management'),
    ('Data Structures & Algorithms', 'Core CS', 'Arrays, linked lists, trees, graphs, sorting, dynamic programming'),
    ('Operating Systems', 'Core CS', 'Processes, threads, synchronization, memory management'),
    ('Computer Networks', 'Core CS', 'TCP/IP, HTTP/HTTPS, DNS, socket programming, OSI model'),
    ('Database Management Systems', 'Core CS', 'ACID transactions, normalization, query optimization'),
    ('Communication Skills', 'Soft Skills', 'Professional oral and written presentation, interview communication'),
    ('Problem Solving', 'Soft Skills', 'Analytical reasoning, algorithmic problem-solving'),
    ('Team Collaboration', 'Soft Skills', 'Agile development, cross-functional teamwork, code reviews')
ON DUPLICATE KEY UPDATE `category` = VALUES(`category`);

-- 4. Ensure Student Profile for user 1 (bappi@gmail.com)
INSERT INTO `student_profiles` (`user_id`, `roll_number`, `department_id`, `graduation_year`, `profile_status`)
SELECT 1, '2026-BSCIT-001', 1, 2027, 'ACTIVE'
FROM `users`
WHERE `user_id` = 1 AND NOT EXISTS (
    SELECT 1 FROM `student_profiles` WHERE `user_id` = 1
);

-- 5. Seed Sample Academic Records for Arjun Mehta (student_id = 2) if not already present
INSERT INTO `student_academic_records` (`student_id`, `academic_year_id`, `semester`, `cgpa`, `percentage`, `total_backlogs`, `active_backlogs`, `verified`)
SELECT 2, 1, 1, 8.80, 83.50, 0, 0, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `student_academic_records` WHERE `student_id` = 2 AND `semester` = 1);

INSERT INTO `student_academic_records` (`student_id`, `academic_year_id`, `semester`, `cgpa`, `percentage`, `total_backlogs`, `active_backlogs`, `verified`)
SELECT 2, 1, 2, 9.10, 86.40, 0, 0, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `student_academic_records` WHERE `student_id` = 2 AND `semester` = 2);

INSERT INTO `student_academic_records` (`student_id`, `academic_year_id`, `semester`, `cgpa`, `percentage`, `total_backlogs`, `active_backlogs`, `verified`)
SELECT 2, 1, 3, 9.25, 87.80, 0, 0, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `student_academic_records` WHERE `student_id` = 2 AND `semester` = 3);

-- 6. Seed Sample Skills for student_id = 2
INSERT IGNORE INTO `student_skills` (`student_id`, `skill_id`, `proficiency_level`, `years_experience`)
SELECT 2, s.skill_id, 'ADVANCED', 2.0
FROM `skills` s
WHERE s.skill_name IN ('Java', 'SQL', 'HTML5/CSS3', 'Git & GitHub', 'Data Structures & Algorithms');

-- 7. Seed Sample Project for student_id = 2
INSERT INTO `student_projects` (`student_id`, `project_title`, `description`, `technologies`, `project_url`, `start_date`, `end_date`)
SELECT 2, 'ThakurPlacer Placement Engine', 'Automated campus recruitment portal with eligibility verification and placement AI suitability analysis.', 'Java, Servlets, JDBC, MySQL, Bootstrap 5', 'https://github.com/thakurplacer/engine', '2026-01-10', '2026-04-30'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `student_projects` WHERE `student_id` = 2 AND `project_title` = 'ThakurPlacer Placement Engine');

COMMIT;
