package com.nlogistic.util;

import com.nlogistic.db_config.GetConnection;
import java.sql.*;

public class MigrateStudentIdentityAndCourses {
    public static void main(String[] args) {
        System.out.println("=== Starting Database Migration for Student Identity & Course-based Semesters ===");
        try (Connection conn = GetConnection.getConnection()) {
            conn.setAutoCommit(false);

            // 1. Alter departments table: add max_semesters and course_duration_years
            System.out.println("1. Updating departments schema...");
            DatabaseMetaData meta = conn.getMetaData();
            
            try (ResultSet rs = meta.getColumns(null, null, "departments", "max_semesters")) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE departments ADD COLUMN max_semesters TINYINT UNSIGNED NOT NULL DEFAULT 6, ADD COLUMN course_duration_years DECIMAL(3,1) NOT NULL DEFAULT 3.0");
                        System.out.println("   Added columns max_semesters and course_duration_years to departments.");
                    }
                } else {
                    System.out.println("   Columns max_semesters and course_duration_years already exist in departments.");
                }
            }

            // Update existing departments
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE departments SET max_semesters = 6, course_duration_years = 3.0 WHERE department_code IN ('BSCIT', 'BCS', 'BMS')");
                
                // Add 4-year programme (8 semesters) if not present
                st.executeUpdate("""
                    INSERT INTO departments (department_code, department_name, status, max_semesters, course_duration_years)
                    SELECT 'BSCIT_HONS', 'Bachelor of Science (Information Technology) Honours - 4 Year', 'ACTIVE', 8, 4.0
                    WHERE NOT EXISTS (SELECT 1 FROM departments WHERE department_code = 'BSCIT_HONS')
                """);

                // Add 2-year programme (4 semesters) if not present
                st.executeUpdate("""
                    INSERT INTO departments (department_code, department_name, status, max_semesters, course_duration_years)
                    SELECT 'MSCIT', 'Master of Science (Information Technology) - 2 Year', 'ACTIVE', 4, 2.0
                    WHERE NOT EXISTS (SELECT 1 FROM departments WHERE department_code = 'MSCIT')
                """);
                System.out.println("   Configured standard course durations (3-year: 6 sem, 4-year: 8 sem, 2-year: 4 sem).");
            }

            // 2. Alter student_academic_records: add exam_roll_number column
            System.out.println("2. Updating student_academic_records schema...");
            try (ResultSet rs = meta.getColumns(null, null, "student_academic_records", "exam_roll_number")) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE student_academic_records ADD COLUMN exam_roll_number VARCHAR(50) NULL AFTER semester");
                        System.out.println("   Added column exam_roll_number to student_academic_records.");
                    }
                } else {
                    System.out.println("   Column exam_roll_number already exists in student_academic_records.");
                }
            }

            // Copy exam_seat_number to exam_roll_number if exam_roll_number is null
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE student_academic_records SET exam_roll_number = exam_seat_number WHERE exam_roll_number IS NULL AND exam_seat_number IS NOT NULL");
                System.out.println("   Backfilled exam_roll_number with existing exam_seat_number values.");
            }

            // 3. Add unique constraint uq_student_semester on student_academic_records
            System.out.println("3. Enforcing one record per semester constraint...");
            boolean uqExists = false;
            try (ResultSet rs = meta.getIndexInfo(null, null, "student_academic_records", true, false)) {
                while (rs.next()) {
                    String indexName = rs.getString("INDEX_NAME");
                    if ("uq_student_semester".equalsIgnoreCase(indexName)) {
                        uqExists = true;
                        break;
                    }
                }
            }
            if (!uqExists) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("ALTER TABLE student_academic_records ADD CONSTRAINT uq_student_semester UNIQUE (student_id, semester)");
                    System.out.println("   Added UNIQUE constraint uq_student_semester (student_id, semester).");
                }
            } else {
                System.out.println("   Constraint uq_student_semester already exists.");
            }

            // 4. Alter student_profiles: ensure roll_number is nullable
            System.out.println("4. Removing permanent roll number requirements on student_profiles...");
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("ALTER TABLE student_profiles MODIFY COLUMN roll_number VARCHAR(30) NULL");
                System.out.println("   student_profiles.roll_number modified to NULL.");
            }

            // 5. Add index on student_profiles(department_id) if not present
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE INDEX idx_sp_dept ON student_profiles(department_id)");
                System.out.println("   Created index idx_sp_dept on student_profiles(department_id).");
            } catch (SQLException ignored) {
                // Index may already exist
            }

            conn.commit();
            System.out.println("=== Migration Completed Successfully! ===");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Migration failed: " + e.getMessage());
        }
    }
}
