package com.nlogistic.dao;

import com.nlogistic.model.StudentAcademicRecord;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface StudentAcademicDAO {
    List<StudentAcademicRecord> findByStudentId(Long studentId);
    Optional<StudentAcademicRecord> findById(Long academicRecordId);
    Optional<StudentAcademicRecord> findByStudentAndSemester(Long studentId, Integer semester);
    Long create(StudentAcademicRecord record);
    Long create(StudentAcademicRecord record, Connection conn);
    boolean update(StudentAcademicRecord record);
    boolean update(StudentAcademicRecord record, Connection conn);
    boolean delete(Long academicRecordId, Long studentId);
    BigDecimal calculateAverageCgpa(Long studentId);
    int calculateTotalActiveBacklogs(Long studentId);
    int calculateTotalBacklogs(Long studentId);
}
