package com.nlogistic.dao;

import com.nlogistic.model.Department;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DepartmentDAO {
    List<Department> findAllActive();
    List<Department> findAll();
    Optional<Department> findById(Integer departmentId);
    Optional<Department> findByCode(String code);
    boolean updateDepartmentDuration(Integer departmentId, Integer maxSemesters, BigDecimal courseDurationYears);
}
