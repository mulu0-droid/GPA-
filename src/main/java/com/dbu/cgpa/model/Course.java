package com.dbu.cgpa.model;

import java.util.Objects;

/**
 * Course represents an academic course with code, title, credit hours,
 * score/letter grade, and calculated weighted grade points.
 */
public class Course {

    private int rowNumber;
    private String code;
    private String title;
    private int creditHours;
    private Double score; // optional raw score (0-100)
    private String letterGrade;
    private double gradePoint;
    private double weightedGradePoint;

    /**
     * Constructs a Course by providing letter grade directly.
     *
     * @param code Course code (e.g., "CoSc2022")
     * @param title Course title (e.g., "Object Oriented Programming")
     * @param creditHours Credit hours (must be &gt; 0)
     * @param letterGrade Letter grade (e.g., "A", "B+", etc.)
     */
    public Course(String code, String title, int creditHours, String letterGrade) {
        this(code, title, creditHours, null, letterGrade);
    }

    /**
     * Constructs a Course by providing raw score (0-100), automatically resolving letter grade.
     *
     * @param code Course code (e.g., "CoSc2022")
     * @param title Course title (e.g., "Object Oriented Programming")
     * @param creditHours Credit hours (must be &gt; 0)
     * @param score Raw score percentage (0-100)
     */
    public Course(String code, String title, int creditHours, double score) {
        this(code, title, creditHours, score, GradeScale.scoreToLetterGrade(score));
    }

    /**
     * Full constructor.
     */
    public Course(String code, String title, int creditHours, Double score, String letterGrade) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Course title cannot be blank.");
        }
        if (creditHours <= 0) {
            throw new IllegalArgumentException("Credit hours must be greater than zero. Received: " + creditHours);
        }
        if (score != null && (score < 0.0 || score > 100.0)) {
            throw new IllegalArgumentException("Score must be between 0 and 100.");
        }
        if (letterGrade == null || !GradeScale.isValidLetterGrade(letterGrade)) {
            throw new IllegalArgumentException("Invalid letter grade: " + letterGrade);
        }

        this.code = code.trim();
        this.title = title.trim();
        this.creditHours = creditHours;
        this.score = score;
        this.letterGrade = letterGrade.trim().toUpperCase();
        this.gradePoint = GradeScale.letterGradeToGradePoint(this.letterGrade);
        this.weightedGradePoint = this.creditHours * this.gradePoint;
    }

    // Getters and Setters

    public int getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(int rowNumber) {
        this.rowNumber = rowNumber;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }
        this.code = code.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Course title cannot be blank.");
        }
        this.title = title.trim();
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        if (creditHours <= 0) {
            throw new IllegalArgumentException("Credit hours must be greater than zero.");
        }
        this.creditHours = creditHours;
        recalculateWeightedPoints();
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
        if (score != null) {
            this.letterGrade = GradeScale.scoreToLetterGrade(score);
            this.gradePoint = GradeScale.letterGradeToGradePoint(this.letterGrade);
            recalculateWeightedPoints();
        }
    }

    public String getLetterGrade() {
        return letterGrade;
    }

    public void setLetterGrade(String letterGrade) {
        if (letterGrade == null || !GradeScale.isValidLetterGrade(letterGrade)) {
            throw new IllegalArgumentException("Invalid letter grade: " + letterGrade);
        }
        this.letterGrade = letterGrade.trim().toUpperCase();
        this.gradePoint = GradeScale.letterGradeToGradePoint(this.letterGrade);
        recalculateWeightedPoints();
    }

    public double getGradePoint() {
        return gradePoint;
    }

    public double getWeightedGradePoint() {
        return weightedGradePoint;
    }

    /**
     * Formats weighted grade point as clean string (e.g., "20", "18.75").
     */
    public String getFormattedWeightedGradePoint() {
        if (weightedGradePoint == Math.floor(weightedGradePoint)) {
            return String.format("%.0f", weightedGradePoint);
        }
        return String.format("%.2f", weightedGradePoint);
    }

    private void recalculateWeightedPoints() {
        this.weightedGradePoint = this.creditHours * this.gradePoint;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course course = (Course) o;
        return creditHours == course.creditHours &&
                Objects.equals(code.toUpperCase(), course.code.toUpperCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(code.toUpperCase(), creditHours);
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%d cr) -> %s (GP: %.2f, WGP: %.2f)",
                code, title, creditHours, letterGrade, gradePoint, weightedGradePoint);
    }
}
