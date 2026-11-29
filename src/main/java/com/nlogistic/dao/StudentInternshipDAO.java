package com.nlogistic.dao;

import com.nlogistic.model.StudentInternship;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface StudentInternshipDAO {
    List<StudentInternship> findByStudentId(Long studentId);
    Optional<StudentInternship> findById(Long internshipId);
    Long create(StudentInternship internship);
    Long create(StudentInternship internship, Connection conn);
    boolean update(StudentInternship internship);
    boolean delete(Long internshipId, Long studentId);
}
