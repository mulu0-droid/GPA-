package com.dbu.cgpa.student;

import java.sql.SQLException;
import java.util.List;

public interface StudentRepository {
    void register(NewStudent student) throws SQLException, DuplicateStudentException;

    List<StudentSummary> findAll() throws SQLException;

    byte[] findPhoto(String studentId) throws SQLException;

    boolean deleteById(String studentId) throws SQLException;
}
