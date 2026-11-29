package com.nlogistic.dao;

import com.nlogistic.model.StudentApplication;
import java.util.List;
import java.util.Optional;

public interface StudentApplicationDAO {
    List<StudentApplication> findByStudentId(Long studentId, String statusFilter, String companySearch, String sortBy);
    int countApplicationsByStudentId(Long studentId);
    Optional<String> getLatestApplicationStatus(Long studentId);
}
