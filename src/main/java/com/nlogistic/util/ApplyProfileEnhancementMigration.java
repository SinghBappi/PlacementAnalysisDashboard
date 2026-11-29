package com.nlogistic.util;

import com.nlogistic.db_config.GetConnection;
import java.sql.*;

public class ApplyProfileEnhancementMigration {
    public static void main(String[] args) {
        try (Connection conn = GetConnection.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();

            // 1. Check if photo_url column exists in student_profiles
            boolean photoUrlExists = false;
            try (ResultSet rs = meta.getColumns(null, null, "student_profiles", "photo_url")) {
                if (rs.next()) {
                    photoUrlExists = true;
                }
            }

            if (!photoUrlExists) {
                System.out.println("Adding photo_url column to student_profiles...");
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE student_profiles ADD COLUMN photo_url VARCHAR(255) NULL AFTER address");
                    System.out.println("Column photo_url added successfully.");
                }
            } else {
                System.out.println("Column photo_url already exists in student_profiles.");
            }

            // 2. Ensure PROFILE_PHOTO exists in document_types
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("""
                    INSERT INTO document_types (document_type_id, type_name, description)
                    VALUES (10, 'PROFILE_PHOTO', 'Student official profile photograph')
                    ON DUPLICATE KEY UPDATE type_name = VALUES(type_name)
                    """);
                System.out.println("Ensured PROFILE_PHOTO in document_types (id=10).");
            }

            System.out.println("Migration completed successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
