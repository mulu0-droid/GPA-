package com.dbu.cgpa.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GradeScale defines the Debre Berhan University (DBU) grading scale,
 * mapping raw scores (0-100) to Letter Grades, and Letter Grades to Grade Points.
 */
public final class GradeScale {

    private static final Map<String, Double> LETTER_TO_POINT_MAP;

    static {
        Map<String, Double> map = new LinkedHashMap<>();
        map.put("A+", 4.00);
        map.put("A", 4.00);
        map.put("A-", 3.75);
        map.put("B+", 3.50);
        map.put("B", 3.00);
        map.put("B-", 2.75);
        map.put("C+", 2.50);
        map.put("C", 2.00);
        map.put("C-", 1.50);
        map.put("D", 1.00);
        map.put("F", 0.00);
        LETTER_TO_POINT_MAP = Collections.unmodifiableMap(map);
    }

    private GradeScale() {
        // Utility class
    }

    /**
     * Converts a raw score (0-100) to the corresponding DBU Letter Grade.
     *
     * @param score Raw score percentage (0 - 100)
     * @return Letter grade (e.g. "A", "B+", "C", etc.)
     * @throws IllegalArgumentException if score is outside [0, 100]
     */
    public static String scoreToLetterGrade(double score) {
        if (score < 0.0 || score > 100.0) {
            throw new IllegalArgumentException("Score must be between 0 and 100. Received: " + score);
        }

        if (score >= 90.0) {
            return "A+";
        } else if (score >= 85.0) {
            return "A";
        } else if (score >= 80.0) {
            return "A-";
        } else if (score >= 75.0) {
            return "B+";
        } else if (score >= 70.0) {
            return "B";
        } else if (score >= 65.0) {
            return "B-";
        } else if (score >= 60.0) {
            return "C+";
        } else if (score >= 50.0) {
            return "C";
        } else if (score >= 45.0) {
            return "C-";
        } else if (score >= 40.0) {
            return "D";
        } else {
            return "F";
        }
    }

    /**
     * Converts a letter grade to its numeric grade point.
     *
     * @param letterGrade Letter grade (e.g., "A", "A-", "B", etc.)
     * @return Grade point (e.g., 4.0, 3.75, 3.0, etc.)
     * @throws IllegalArgumentException if letterGrade is invalid
     */
    public static double letterGradeToGradePoint(String letterGrade) {
        if (letterGrade == null) {
            throw new IllegalArgumentException("Letter grade cannot be null");
        }
        String clean = letterGrade.trim().toUpperCase();
        Double point = LETTER_TO_POINT_MAP.get(clean);
        if (point == null) {
            throw new IllegalArgumentException("Invalid letter grade: '" + letterGrade + "'. Valid grades: " + getAvailableLetterGrades());
        }
        return point;
    }

    /**
     * Checks if a string is a valid letter grade.
     */
    public static boolean isValidLetterGrade(String letterGrade) {
        if (letterGrade == null) return false;
        return LETTER_TO_POINT_MAP.containsKey(letterGrade.trim().toUpperCase());
    }

    /**
     * Returns a list of all available letter grades in order.
     */
    public static List<String> getAvailableLetterGrades() {
        return Arrays.asList("A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D", "F");
    }
}
