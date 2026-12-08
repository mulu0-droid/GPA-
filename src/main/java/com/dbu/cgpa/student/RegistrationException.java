package com.dbu.cgpa.student;

public final class RegistrationException extends Exception {
    public enum Code {
        REQUIRED_FIELDS,
        INVALID_STUDENT_ID,
        INVALID_NAME,
        INVALID_EMAIL,
        INVALID_PHONE,
        INVALID_DEPARTMENT,
        INVALID_PASSWORD,
        PASSWORD_MISMATCH,
        INVALID_PHOTO,
        DUPLICATE_STUDENT_ID,
        DUPLICATE_EMAIL,
        DATABASE_CONFIGURATION,
        DATABASE_UNAVAILABLE,
        DATABASE_OPERATION_FAILED
    }

    private final Code code;

    public RegistrationException(Code code) {
        super(messageFor(code));
        this.code = code;
    }

    public RegistrationException(Code code, Throwable cause) {
        super(messageFor(code), cause);
        this.code = code;
    }

    public Code code() {
        return code;
    }

    private static String messageFor(Code code) {
        return switch (code) {
            case REQUIRED_FIELDS -> "Please fill in all required fields.";
            case INVALID_STUDENT_ID -> "Student ID format is invalid.";
            case INVALID_NAME -> "Enter a valid full name.";
            case INVALID_EMAIL -> "Invalid email format.";
            case INVALID_PHONE -> "Enter a valid phone number with 7 to 15 digits.";
            case INVALID_DEPARTMENT -> "Select a valid department.";
            case INVALID_PASSWORD -> "Password does not meet the security requirements.";
            case PASSWORD_MISMATCH -> "Passwords do not match.";
            case INVALID_PHOTO -> "Choose a valid PNG or JPEG photo up to 5 MB.";
            case DUPLICATE_STUDENT_ID -> "Student ID already exists.";
            case DUPLICATE_EMAIL -> "Email address is already registered.";
            case DATABASE_CONFIGURATION ->
                    "Database is not configured. Set DBU_DB_URL, DBU_DB_USER, and DBU_DB_PASSWORD.";
            case DATABASE_UNAVAILABLE -> "Unable to connect to the database. Please try again.";
            case DATABASE_OPERATION_FAILED -> "Could not complete student registration. Please try again.";
        };
    }
}
