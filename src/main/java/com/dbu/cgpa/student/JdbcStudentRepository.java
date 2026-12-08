package com.dbu.cgpa.student;

import java.io.ByteArrayInputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public final class JdbcStudentRepository implements StudentRepository {
    private static final String INSERT_STUDENT = """
            INSERT INTO students
                (student_id, full_name, email, phone_number, department, password_hash, photo)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String LIST_STUDENTS = """
            SELECT student_id, full_name, email, phone_number, department, photo IS NOT NULL AS has_photo
            FROM students
            ORDER BY created_at DESC, student_id
            """;
    private static final String SELECT_PHOTO = "SELECT photo FROM students WHERE student_id = ?";
    private static final String DELETE_STUDENT = "DELETE FROM students WHERE student_id = ?";

    private final StudentDatabaseConfig config;

    public JdbcStudentRepository(StudentDatabaseConfig config) {
        this.config = config;
    }

    @Override
    public void register(NewStudent student) throws SQLException, DuplicateStudentException {
        try (Connection connection = config.openConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_STUDENT)) {
            statement.setString(1, student.studentId());
            statement.setString(2, student.fullName());
            statement.setString(3, student.email());
            statement.setString(4, student.phoneNumber());
            statement.setString(5, student.department());
            statement.setString(6, student.passwordHash());
            byte[] photo = student.photo();
            if (photo == null) {
                statement.setNull(7, Types.BLOB);
            } else {
                statement.setBinaryStream(7, new ByteArrayInputStream(photo), photo.length);
            }
            statement.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            DuplicateStudentException.Field field = duplicateField(e);
            if (field != null) {
                throw new DuplicateStudentException(field);
            }
            throw e;
        }
    }

    @Override
    public List<StudentSummary> findAll() throws SQLException {
        List<StudentSummary> students = new ArrayList<>();
        try (Connection connection = config.openConnection();
             PreparedStatement statement = connection.prepareStatement(LIST_STUDENTS);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                students.add(new StudentSummary(
                        results.getString("student_id"),
                        results.getString("full_name"),
                        results.getString("email"),
                        results.getString("phone_number"),
                        results.getString("department"),
                        results.getBoolean("has_photo")));
            }
        }
        return List.copyOf(students);
    }

    @Override
    public byte[] findPhoto(String studentId) throws SQLException {
        try (Connection connection = config.openConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PHOTO)) {
            statement.setString(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? results.getBytes("photo") : null;
            }
        }
    }

    @Override
    public boolean deleteById(String studentId) throws SQLException {
        try (Connection connection = config.openConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_STUDENT)) {
            statement.setString(1, studentId);
            return statement.executeUpdate() > 0;
        }
    }

    private static DuplicateStudentException.Field duplicateField(SQLException exception) {
        String message = exception.getMessage();
        if (message == null) {
            return null;
        }
        String lowerCaseMessage = message.toLowerCase(java.util.Locale.ROOT);
        if (lowerCaseMessage.contains("uq_students_student_id")) {
            return DuplicateStudentException.Field.STUDENT_ID;
        }
        if (lowerCaseMessage.contains("uq_students_email")) {
            return DuplicateStudentException.Field.EMAIL;
        }
        return null;
    }
}
