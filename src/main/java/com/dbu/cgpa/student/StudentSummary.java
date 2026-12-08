package com.dbu.cgpa.student;

public record StudentSummary(
        String studentId,
        String fullName,
        String email,
        String phoneNumber,
        String department,
        boolean hasPhoto) {
}
