package com.nlogistic.dao;

import com.nlogistic.model.StudentCertification;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface StudentCertificationDAO {
    List<StudentCertification> findByStudentId(Long studentId);
    Optional<StudentCertification> findById(Long certificationId);
    Long create(StudentCertification cert);
    Long create(StudentCertification cert, Connection conn);
    boolean update(StudentCertification cert);
    boolean delete(Long certificationId, Long studentId);
}
