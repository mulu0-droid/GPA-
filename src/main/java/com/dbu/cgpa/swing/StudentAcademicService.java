package com.dbu.cgpa.swing;

import com.dbu.cgpa.model.AcademicStatus;
import com.dbu.cgpa.model.CgpaCalculator;
import com.dbu.cgpa.model.Course;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class StudentAcademicService {
    public static final String COURSE_GRADE = "student-course-grade";

    public CourseGrade addGrade(
            RegistrarStore store, String studentId, String code, String title, int credits, double score)
            throws SQLException {
        String cleanStudentId = requireText(studentId, "Student ID");
        Course course = new Course(code, title, credits, score);
        if (!Double.isFinite(score)) {
            throw new IllegalArgumentException("Score must be a number from 0 to 100.");
        }
        boolean duplicate = store.list(COURSE_GRADE).stream()
                .anyMatch(record -> record.fields().size() >= 2
                        && record.fields().get(0).equalsIgnoreCase(cleanStudentId)
                        && record.fields().get(1).equalsIgnoreCase(course.getCode()));
        if (duplicate) {
            throw new IllegalArgumentException("This student already has a grade for that course code.");
        }

        store.add(new RegistrarRecord(COURSE_GRADE, List.of(
                cleanStudentId,
                course.getCode(),
                course.getTitle(),
                Integer.toString(course.getCreditHours()),
                Double.toString(score))));
        return toCourseGrade(course);
    }

    public List<CourseGrade> gradesFor(RegistrarStore store, String studentId) throws SQLException {
        String cleanStudentId = requireText(studentId, "Student ID");
        List<CourseGrade> grades = new ArrayList<>();
        for (RegistrarRecord record : store.list(COURSE_GRADE)) {
            List<String> fields = record.fields();
            if (!fields.isEmpty() && fields.get(0).equalsIgnoreCase(cleanStudentId)) {
                if (fields.size() != 5) {
                    throw new IllegalStateException("A saved student grade record has an invalid format.");
                }
                try {
                    Course course = new Course(
                            fields.get(1), fields.get(2), Integer.parseInt(fields.get(3)),
                            Double.parseDouble(fields.get(4)));
                    grades.add(toCourseGrade(course));
                } catch (IllegalArgumentException e) {
                    throw new IllegalStateException("A saved student grade record is invalid.", e);
                }
            }
        }
        return List.copyOf(grades);
    }

    public AcademicSummary summaryFor(RegistrarStore store, String studentId) throws SQLException {
        CgpaCalculator calculator = new CgpaCalculator();
        for (CourseGrade grade : gradesFor(store, studentId)) {
            calculator.addCourse(new Course(grade.code(), grade.title(), grade.credits(), grade.score()));
        }
        int courseCount = calculator.getCourseCount();
        return new AcademicSummary(
                calculator.getTotalCreditHours(),
                calculator.getTotalGradePoints(),
                calculator.calculateCgpa(),
                courseCount == 0 ? null : calculator.getAcademicStatus(),
                courseCount);
    }

    public int removeGrade(RegistrarStore store, String studentId, String courseCode) throws SQLException {
        String cleanStudentId = requireText(studentId, "Student ID");
        String cleanCourseCode = requireText(courseCode, "Course code");
        return store.removeIf(record -> record.type().equals(COURSE_GRADE)
                && record.fields().size() >= 2
                && record.fields().get(0).equalsIgnoreCase(cleanStudentId)
                && record.fields().get(1).equalsIgnoreCase(cleanCourseCode));
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }

    private static CourseGrade toCourseGrade(Course course) {
        return new CourseGrade(
                course.getCode(),
                course.getTitle(),
                course.getCreditHours(),
                course.getScore(),
                course.getLetterGrade(),
                course.getGradePoint(),
                course.getWeightedGradePoint());
    }

    public record CourseGrade(
            String code,
            String title,
            int credits,
            double score,
            String letterGrade,
            double gradePoint,
            double weightedGradePoints) {
    }

    public record AcademicSummary(
            int totalCredits,
            double totalWeightedGradePoints,
            double cgpa,
            AcademicStatus status,
            int courseCount) {
    }
}
