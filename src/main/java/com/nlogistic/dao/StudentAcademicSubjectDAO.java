package com.nlogistic.dao;

import com.nlogistic.model.StudentAcademicSubject;
import java.sql.Connection;
import java.util.List;

public interface StudentAcademicSubjectDAO {
    Long create(StudentAcademicSubject subject, Connection conn);
    List<StudentAcademicSubject> findByAcademicRecordId(Long academicRecordId);
    List<StudentAcademicSubject> findByStudentId(Long studentId);
    List<StudentAcademicSubject> findByStudentAndSemester(Long studentId, Integer semester);
    List<StudentAcademicSubject> findBacklogsByStudent(Long studentId);
    boolean deleteByAcademicRecordId(Long academicRecordId, Connection conn);
    boolean update(StudentAcademicSubject subject, Connection conn);
    boolean markCleared(Long subjectRecordId, Long clearedInAcademicRecordId, Connection conn);
}
