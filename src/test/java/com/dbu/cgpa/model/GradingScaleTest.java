package com.dbu.cgpa.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying Criteria 1:
 * - Letter grade to Grade Point mapping
 * - Raw score (0-100) to Letter Grade conversion (DBU Scale)
 */
public class GradingScaleTest {

    @ParameterizedTest(name = "Letter: {0} => Grade Point: {1}")
    @CsvSource({
            "A+, 4.00",
            "A,  4.00",
            "A-, 3.75",
            "B+, 3.50",
            "B,  3.00",
            "B-, 2.75",
            "C+, 2.50",
            "C,  2.00",
            "C-, 1.50",
            "D,  1.00",
            "F,  0.00"
    })
    @DisplayName("Criteria 1: Letter Grade to Grade Point Mapping")
    public void testLetterToGradePoint(String letter, double expectedGP) {
        assertEquals(expectedGP, GradeScale.letterGradeToGradePoint(letter), 0.001);
    }

    @ParameterizedTest(name = "Score: {0} => Expected Letter: {1}")
    @CsvSource({
            "100.0, A+",
            "92.5,  A+",
            "88.0,  A",
            "82.0,  A-",
            "77.5,  B+",
            "71.0,  B",
            "66.0,  B-",
            "62.0,  C+",
            "55.0,  C",
            "47.0,  C-",
            "41.0,  D",
            "35.0,  F",
            "0.0,   F"
    })
    @DisplayName("Raw Score to DBU Letter Grade Conversion")
    public void testScoreToLetterGrade(double score, String expectedLetter) {
        assertEquals(expectedLetter, GradeScale.scoreToLetterGrade(score));
    }

    @Test
    @DisplayName("Invalid Score Range Throws Exception")
    public void testInvalidScoreRange() {
        assertThrows(IllegalArgumentException.class, () -> GradeScale.scoreToLetterGrade(-1.0));
        assertThrows(IllegalArgumentException.class, () -> GradeScale.scoreToLetterGrade(101.0));
    }

    @Test
    @DisplayName("Invalid Letter Grade Throws Exception")
    public void testInvalidLetterGrade() {
        assertThrows(IllegalArgumentException.class, () -> GradeScale.letterGradeToGradePoint("Z"));
        assertThrows(IllegalArgumentException.class, () -> GradeScale.letterGradeToGradePoint(null));
    }
}
