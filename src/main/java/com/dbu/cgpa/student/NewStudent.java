package com.dbu.cgpa.student;

public record NewStudent(
        String studentId,
        String fullName,
        String email,
        String phoneNumber,
        String department,
        String passwordHash,
        byte[] photo) {
    public NewStudent {
        photo = photo == null ? null : photo.clone();
    }

    @Override
    public byte[] photo() {
        return photo == null ? null : photo.clone();
    }
}
