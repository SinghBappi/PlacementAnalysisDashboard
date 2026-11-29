-- ThakurPlacer Clean Duplicates and Add Unique Constraint Migration
START TRANSACTION;

-- 1. Delete redundant documents
DELETE FROM thakurplacer.documents WHERE document_id IN (275, 305, 342, 359);

-- 2. Delete redundant academic records for Rohan Desai (student_id = 3)
DELETE FROM thakurplacer.student_academic_records WHERE academic_record_id IN (17, 24, 94, 96, 103, 106);

-- 3. Delete redundant duplicate records for other students
DELETE FROM thakurplacer.student_academic_records WHERE academic_record_id IN (19, 26, 15, 22, 16, 23, 18, 25, 88, 90, 89, 91, 93, 95, 97, 104, 107);

COMMIT;

-- 4. Add unique constraint to prevent semester duplication permanently
ALTER TABLE thakurplacer.student_academic_records ADD CONSTRAINT uq_student_semester UNIQUE (student_id, semester);
