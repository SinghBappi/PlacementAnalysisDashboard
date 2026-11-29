package com.nlogistic.dao;

import com.nlogistic.model.StudentProject;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface StudentProjectDAO {
    List<StudentProject> findByStudentId(Long studentId);
    Optional<StudentProject> findById(Long projectId);
    Long create(StudentProject project);
    Long create(StudentProject project, Connection conn);
    boolean update(StudentProject project);
    boolean delete(Long projectId, Long studentId);
}
