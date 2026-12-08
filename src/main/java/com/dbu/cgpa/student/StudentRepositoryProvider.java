package com.dbu.cgpa.student;

@FunctionalInterface
public interface StudentRepositoryProvider {
    StudentRepository get() throws RegistrationException;
}
