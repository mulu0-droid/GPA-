package com.dbu.cgpa.student;

import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.regex.Pattern;

public final class StudentRegistrationService {
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("[A-Za-z0-9][A-Za-z0-9_-]{0,63}");
    private static final Pattern NAME_PATTERN =
            Pattern.compile("[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,99}");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?"
                    + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\+?[0-9().\\-\\s]{6,23}");

    private final StudentRepositoryProvider repositoryProvider;

    public StudentRegistrationService(StudentRepository repository) {
        this(() -> repository);
    }

    public StudentRegistrationService(StudentRepositoryProvider repositoryProvider) {
        this.repositoryProvider = repositoryProvider;
    }

    public void register(
            String studentId,
            String fullName,
            String email,
            String phoneNumber,
            String department,
            char[] password,
            char[] confirmation,
            byte[] photo,
            Collection<String> availableDepartments) throws RegistrationException {
        try {
            String cleanStudentId = required(studentId, fullName, email, phoneNumber, department,
                    password, confirmation);
            if (!STUDENT_ID_PATTERN.matcher(cleanStudentId).matches()) {
                throw new RegistrationException(RegistrationException.Code.INVALID_STUDENT_ID);
            }
            String cleanName = fullName.trim().replaceAll("\\s+", " ");
            if (!NAME_PATTERN.matcher(cleanName).matches()) {
                throw new RegistrationException(RegistrationException.Code.INVALID_NAME);
            }
            String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
            if (cleanEmail.length() > 254 || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
                throw new RegistrationException(RegistrationException.Code.INVALID_EMAIL);
            }
            String cleanPhone = normalizePhone(phoneNumber);
            String cleanDepartment = validateDepartment(department, availableDepartments);
            if (!Arrays.equals(password, confirmation)) {
                throw new RegistrationException(RegistrationException.Code.PASSWORD_MISMATCH);
            }
            if (!isStrongPassword(password)) {
                throw new RegistrationException(RegistrationException.Code.INVALID_PASSWORD);
            }
            if (photo != null) {
                try {
                    StudentPhotoValidator.decode(photo);
                } catch (java.io.IOException e) {
                    throw new RegistrationException(RegistrationException.Code.INVALID_PHOTO, e);
                }
            }

            StudentRepository repository = repositoryProvider.get();
            String passwordHash = PasswordHasher.hash(password);
            repository.register(new NewStudent(
                    cleanStudentId, cleanName, cleanEmail, cleanPhone, cleanDepartment, passwordHash, photo));
        } catch (RegistrationException e) {
            throw e;
        } catch (DuplicateStudentException e) {
            RegistrationException.Code code = e.field() == DuplicateStudentException.Field.STUDENT_ID
                    ? RegistrationException.Code.DUPLICATE_STUDENT_ID
                    : RegistrationException.Code.DUPLICATE_EMAIL;
            throw new RegistrationException(code, e);
        } catch (SQLException e) {
            String state = e.getSQLState();
            RegistrationException.Code code = state != null
                    && (state.startsWith("08") || state.startsWith("28"))
                    ? RegistrationException.Code.DATABASE_UNAVAILABLE
                    : RegistrationException.Code.DATABASE_OPERATION_FAILED;
            throw new RegistrationException(code, e);
        } catch (GeneralSecurityException e) {
            throw new RegistrationException(RegistrationException.Code.DATABASE_OPERATION_FAILED, e);
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
            if (confirmation != null) {
                Arrays.fill(confirmation, '\0');
            }
        }
    }

    private static String required(
            String studentId, String fullName, String email, String phone, String department,
            char[] password, char[] confirmation) throws RegistrationException {
        if (isBlank(studentId) || isBlank(fullName) || isBlank(email) || isBlank(phone)
                || isBlank(department) || password == null || password.length == 0
                || confirmation == null || confirmation.length == 0) {
            throw new RegistrationException(RegistrationException.Code.REQUIRED_FIELDS);
        }
        return studentId.trim();
    }

    private static String normalizePhone(String phoneNumber) throws RegistrationException {
        String cleanPhone = phoneNumber.trim();
        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            throw new RegistrationException(RegistrationException.Code.INVALID_PHONE);
        }
        String digits = cleanPhone.replaceAll("\\D", "");
        if (digits.length() < 7 || digits.length() > 15) {
            throw new RegistrationException(RegistrationException.Code.INVALID_PHONE);
        }
        return (cleanPhone.startsWith("+") ? "+" : "") + digits;
    }

    private static String validateDepartment(String department, Collection<String> availableDepartments)
            throws RegistrationException {
        String selected = department.trim();
        if (availableDepartments != null) {
            for (String available : availableDepartments) {
                if (available != null && available.equalsIgnoreCase(selected)) {
                    return available;
                }
            }
        }
        throw new RegistrationException(RegistrationException.Code.INVALID_DEPARTMENT);
    }

    private static boolean isStrongPassword(char[] password) {
        if (password.length < 8 || password.length > 128) {
            return false;
        }
        boolean upper = false;
        boolean lower = false;
        boolean digit = false;
        boolean special = false;
        for (char character : password) {
            upper |= Character.isUpperCase(character);
            lower |= Character.isLowerCase(character);
            digit |= Character.isDigit(character);
            special |= !Character.isLetterOrDigit(character);
        }
        return upper && lower && digit && special;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
