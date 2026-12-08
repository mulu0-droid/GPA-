package com.dbu.cgpa.student;

public final class DuplicateStudentException extends Exception {
    public enum Field {
        STUDENT_ID,
        EMAIL
    }

    private final Field field;

    public DuplicateStudentException(Field field) {
        super("Duplicate student registration field.");
        this.field = field;
    }

    public Field field() {
        return field;
    }
}
