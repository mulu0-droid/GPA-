package com.dbu.cgpa.student;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentRegistrationServiceTest {
    private static final List<String> DEPARTMENTS = List.of("Computer Science");
    private static final char[] VALID_PASSWORD = "Strong#Pass9".toCharArray();

    @Test
    void registersValidStudentWithHashedPassword() throws Exception {
        MemoryRepository repository = new MemoryRepository();

        service(repository).register(
                "S-101", "Abebe Kebede", "student@example.test", "+251 911 123 456",
                "Computer Science", VALID_PASSWORD.clone(), VALID_PASSWORD.clone(), null, DEPARTMENTS);

        assertEquals(1, repository.students.size());
        NewStudent saved = repository.students.get(0);
        assertEquals("student@example.test", saved.email());
        assertEquals("+251911123456", saved.phoneNumber());
        assertNotEquals("Strong#Pass9", saved.passwordHash());
        assertTrue(PasswordHasher.matches("Strong#Pass9".toCharArray(), saved.passwordHash()));
    }

    @Test
    void rejectsEmptyRequiredFieldsWithoutCallingRepository() {
        MemoryRepository repository = new MemoryRepository();

        RegistrationException exception = assertThrows(RegistrationException.class,
                () -> service(repository).register("", "", "", "", "", new char[0], new char[0],
                        null, DEPARTMENTS));

        assertEquals(RegistrationException.Code.REQUIRED_FIELDS, exception.code());
        assertEquals("Please fill in all required fields.", exception.getMessage());
        assertEquals(0, repository.registerCalls);
    }

    @Test
    void validatesRequiredFieldsBeforeLoadingDatabaseConfiguration() {
        boolean[] providerCalled = {false};
        StudentRegistrationService service = new StudentRegistrationService(() -> {
            providerCalled[0] = true;
            throw new RegistrationException(RegistrationException.Code.DATABASE_CONFIGURATION);
        });

        RegistrationException exception = assertThrows(RegistrationException.class,
                () -> service.register("", "", "", "", "", new char[0], new char[0],
                        null, DEPARTMENTS));

        assertEquals(RegistrationException.Code.REQUIRED_FIELDS, exception.code());
        assertFalse(providerCalled[0]);
    }

    @Test
    void reportsDuplicateStudentId() {
        MemoryRepository repository = new MemoryRepository();
        repository.students.add(existing("S-101", "old@example.test"));

        RegistrationException exception = assertThrows(RegistrationException.class,
                () -> validRegistration(repository, "S-101", "new@example.test"));

        assertEquals(RegistrationException.Code.DUPLICATE_STUDENT_ID, exception.code());
        assertEquals("Student ID already exists.", exception.getMessage());
    }

    @Test
    void reportsDuplicateEmail() {
        MemoryRepository repository = new MemoryRepository();
        repository.students.add(existing("S-100", "student@example.test"));

        RegistrationException exception = assertThrows(RegistrationException.class,
                () -> validRegistration(repository, "S-101", "STUDENT@example.test"));

        assertEquals(RegistrationException.Code.DUPLICATE_EMAIL, exception.code());
        assertEquals("Email address is already registered.", exception.getMessage());
    }

    @Test
    void rejectsInvalidEmailBeforeDatabaseWrite() {
        MemoryRepository repository = new MemoryRepository();

        RegistrationException exception = assertThrows(RegistrationException.class,
                () -> service(repository).register(
                        "S-101", "Abebe Kebede", "not-an-email", "09111234567",
                        "Computer Science", VALID_PASSWORD.clone(), VALID_PASSWORD.clone(), null, DEPARTMENTS));

        assertEquals(RegistrationException.Code.INVALID_EMAIL, exception.code());
        assertEquals(0, repository.registerCalls);
    }

    @Test
    void rejectsWeakPasswordBeforeDatabaseWrite() {
        MemoryRepository repository = new MemoryRepository();

        RegistrationException exception = assertThrows(RegistrationException.class,
                () -> service(repository).register(
                        "S-101", "Abebe Kebede", "student@example.test", "09111234567",
                        "Computer Science", "weakpass".toCharArray(), "weakpass".toCharArray(),
                        null, DEPARTMENTS));

        assertEquals(RegistrationException.Code.INVALID_PASSWORD, exception.code());
        assertEquals("Password does not meet the security requirements.", exception.getMessage());
        assertEquals(0, repository.registerCalls);
    }

    @Test
    void rejectsMismatchedPasswordsBeforeDatabaseWrite() {
        MemoryRepository repository = new MemoryRepository();

        RegistrationException exception = assertThrows(RegistrationException.class,
                () -> service(repository).register(
                        "S-101", "Abebe Kebede", "student@example.test", "09111234567",
                        "Computer Science", VALID_PASSWORD.clone(), "Different#Pass9".toCharArray(),
                        null, DEPARTMENTS));

        assertEquals(RegistrationException.Code.PASSWORD_MISMATCH, exception.code());
        assertEquals("Passwords do not match.", exception.getMessage());
        assertEquals(0, repository.registerCalls);
    }

    @Test
    void convertsConnectionFailureToSafeUserMessage() {
        MemoryRepository repository = new MemoryRepository();
        repository.connectionFailure = true;

        RegistrationException exception = assertThrows(RegistrationException.class,
                () -> validRegistration(repository, "S-101", "student@example.test"));

        assertEquals(RegistrationException.Code.DATABASE_UNAVAILABLE, exception.code());
        assertEquals("Unable to connect to the database. Please try again.", exception.getMessage());
        assertFalse(exception.getMessage().contains("database-secret"));
    }

    @Test
    void mapsARealJdbcConnectionRefusalToTheSafeUnavailableMessage() {
        StudentDatabaseConfig unavailableConfig = new StudentDatabaseConfig(
                "jdbc:mysql://127.0.0.1:1/dbu_registrar?connectTimeout=500&socketTimeout=500",
                "test-user",
                "never-display-this-password");
        StudentRegistrationService service =
                new StudentRegistrationService(new JdbcStudentRepository(unavailableConfig));

        RegistrationException exception = assertThrows(RegistrationException.class,
                () -> service.register(
                        "S-101", "Abebe Kebede", "student@example.test", "09111234567",
                        "Computer Science", VALID_PASSWORD.clone(), VALID_PASSWORD.clone(), null, DEPARTMENTS));

        assertEquals(RegistrationException.Code.DATABASE_UNAVAILABLE, exception.code());
        assertEquals("Unable to connect to the database. Please try again.", exception.getMessage());
        assertFalse(exception.getMessage().contains("never-display-this-password"));
    }

    @Test
    void rejectsUnavailableDepartmentAndMalformedPhone() {
        MemoryRepository repository = new MemoryRepository();
        RegistrationException departmentException = assertThrows(RegistrationException.class,
                () -> service(repository).register(
                        "S-101", "Abebe Kebede", "student@example.test", "09111234567",
                        "Unavailable Department", VALID_PASSWORD.clone(), VALID_PASSWORD.clone(),
                        null, DEPARTMENTS));
        assertEquals(RegistrationException.Code.INVALID_DEPARTMENT, departmentException.code());

        RegistrationException phoneException = assertThrows(RegistrationException.class,
                () -> service(repository).register(
                        "S-101", "Abebe Kebede", "student@example.test", "12",
                        "Computer Science", VALID_PASSWORD.clone(), VALID_PASSWORD.clone(), null, DEPARTMENTS));
        assertEquals(RegistrationException.Code.INVALID_PHONE, phoneException.code());
        assertEquals(0, repository.registerCalls);
    }

    private static StudentRegistrationService service(MemoryRepository repository) {
        return new StudentRegistrationService(repository);
    }

    private static void validRegistration(MemoryRepository repository, String id, String email)
            throws RegistrationException {
        service(repository).register(
                id, "Abebe Kebede", email, "09111234567", "Computer Science",
                VALID_PASSWORD.clone(), VALID_PASSWORD.clone(), null, DEPARTMENTS);
    }

    private static NewStudent existing(String id, String email) {
        return new NewStudent(id, "Existing Student", email, "+251911123456",
                "Computer Science", "already-hashed", null);
    }

    private static final class MemoryRepository implements StudentRepository {
        private final List<NewStudent> students = new ArrayList<>();
        private boolean connectionFailure;
        private int registerCalls;

        @Override
        public void register(NewStudent student) throws SQLException, DuplicateStudentException {
            registerCalls++;
            if (connectionFailure) {
                throw new SQLException("database-secret must not be displayed", "08001");
            }
            if (students.stream().anyMatch(existing ->
                    existing.studentId().equalsIgnoreCase(student.studentId()))) {
                throw new DuplicateStudentException(DuplicateStudentException.Field.STUDENT_ID);
            }
            if (students.stream().anyMatch(existing -> existing.email().equalsIgnoreCase(student.email()))) {
                throw new DuplicateStudentException(DuplicateStudentException.Field.EMAIL);
            }
            students.add(student);
        }

        @Override
        public List<StudentSummary> findAll() {
            return students.stream()
                    .map(student -> new StudentSummary(
                            student.studentId(), student.fullName(), student.email(),
                            student.phoneNumber(), student.department(), student.photo() != null))
                    .toList();
        }

        @Override
        public byte[] findPhoto(String studentId) {
            return students.stream()
                    .filter(student -> student.studentId().equals(studentId))
                    .findFirst()
                    .map(NewStudent::photo)
                    .orElse(null);
        }

        @Override
        public boolean deleteById(String studentId) {
            return students.removeIf(student -> student.studentId().equals(studentId));
        }
    }
}
