package com.dbu.cgpa.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying all major criteria specified in Lab Exercise - 01:
 * - Criteria 1: Determine letter grade & grade point
 * - Criteria 2: Calculate Weighted Grade point
 * - Criteria 3: Sum of all course Credit (5,4,5,5 => 19)
 * - Criteria 4: Sum of all course weighted Grade Point (20,16,10,15 => 61)
 * - Criteria 5: Calculate CGPA, Total Grade Point / Total Credit (61/19 => 3.21)
 * - Criteria 6: Academic Status (Pass >= 2.0, Warning >= 1.75, Readmission >= 1.50, Dismissal < 1.50)
 */
public class CgpaCalculatorTest {

    private CgpaCalculator calculator;

    @BeforeEach
    public void setUp() {
        calculator = new CgpaCalculator();
    }

    @Test
    @DisplayName("Criteria 2: Weighted Grade Point Calculation (5 & A => 20, 4 & A => 16, 5 & C => 10, 5 & B => 15)")
    public void testWeightedGradePointCalculation() {
        Course c1 = new Course("CoSc2022", "Object Oriented Programming", 5, "A");
        Course c2 = new Course("CoSc2011", "Data Structures & Algorithms", 4, "A");
        Course c3 = new Course("Math2012", "Discrete Mathematics", 5, "C");
        Course c4 = new Course("CoSc2031", "Computer Organization", 5, "B");

        assertEquals(20.0, c1.getWeightedGradePoint(), 0.001, "5 credits & A (4.0) must equal 20");
        assertEquals(16.0, c2.getWeightedGradePoint(), 0.001, "4 credits & A (4.0) must equal 16");
        assertEquals(10.0, c3.getWeightedGradePoint(), 0.001, "5 credits & C (2.0) must equal 10");
        assertEquals(15.0, c4.getWeightedGradePoint(), 0.001, "5 credits & B (3.0) must equal 15");
    }

    @Test
    @DisplayName("Criteria 3: Sum of all course Credit (5, 4, 5, 5 => 19)")
    public void testSumOfCredits() {
        calculator.addCourse(new Course("CoSc2022", "OOP", 5, "A"));
        calculator.addCourse(new Course("CoSc2011", "DSA", 4, "A"));
        calculator.addCourse(new Course("Math2012", "Discrete", 5, "C"));
        calculator.addCourse(new Course("CoSc2031", "COA", 5, "B"));

        assertEquals(19, calculator.getTotalCreditHours(), "Total credit hours must be 19");
    }

    @Test
    @DisplayName("Criteria 4: Sum of all course weighted Grade Point (20, 16, 10, 15 => 61)")
    public void testSumOfWeightedGradePoints() {
        calculator.addCourse(new Course("CoSc2022", "OOP", 5, "A"));
        calculator.addCourse(new Course("CoSc2011", "DSA", 4, "A"));
        calculator.addCourse(new Course("Math2012", "Discrete", 5, "C"));
        calculator.addCourse(new Course("CoSc2031", "COA", 5, "B"));

        assertEquals(61.0, calculator.getTotalGradePoints(), 0.001, "Total grade points must be 61");
    }

    @Test
    @DisplayName("Criteria 5: Calculate CGPA (61 / 19 => 3.21)")
    public void testCalculateCgpaLabExample() {
        calculator.addCourse(new Course("CoSc2022", "OOP", 5, "A"));
        calculator.addCourse(new Course("CoSc2011", "DSA", 4, "A"));
        calculator.addCourse(new Course("Math2012", "Discrete", 5, "C"));
        calculator.addCourse(new Course("CoSc2031", "COA", 5, "B"));

        assertEquals(3.21, calculator.calculateCgpa(), 0.001, "CGPA 61 / 19 must round to 3.21");
    }

    @ParameterizedTest(name = "CGPA: {0} => Expected Status: {1}")
    @CsvSource({
            "4.00, PASS",
            "3.21, PASS",
            "2.00, PASS",
            "1.99, WARNING",
            "1.75, WARNING",
            "1.74, READMISSION",
            "1.50, READMISSION",
            "1.49, DISMISSAL",
            "1.00, DISMISSAL",
            "0.00, DISMISSAL"
    })
    @DisplayName("Criteria 6: Academic Status Threshold Determination")
    public void testAcademicStatusThresholds(double cgpa, AcademicStatus expectedStatus) {
        assertEquals(expectedStatus, AcademicStatus.fromCgpa(cgpa));
    }

    @Test
    @DisplayName("Edge Case: Empty course list returns 0.00 CGPA and Dismissal/Safe handling")
    public void testEmptyCalculator() {
        assertEquals(0, calculator.getTotalCreditHours());
        assertEquals(0.0, calculator.getTotalGradePoints(), 0.001);
        assertEquals(0.00, calculator.calculateCgpa(), 0.001);
    }

    @Test
    @DisplayName("Course Update and Recalculation")
    public void testCourseUpdate() {
        Course course = new Course("CS101", "Intro to CS", 3, "C");
        calculator.addCourse(course);

        course.setCode("CS102");
        course.setTitle("Advanced CS");
        course.setCreditHours(4);
        course.setScore(null);
        course.setLetterGrade("A");

        assertEquals(4, calculator.getTotalCreditHours());
        assertEquals(16.0, calculator.getTotalGradePoints(), 0.001);
        assertEquals(4.00, calculator.calculateCgpa(), 0.001);
        assertEquals("CS102", calculator.getCourses().get(0).getCode());
        assertEquals(1, course.getRowNumber());
    }

    @Test
    @DisplayName("Course Removal and Recalculation")
    public void testCourseRemoval() {
        Course c1 = new Course("CS101", "Intro to CS", 3, "A");
        Course c2 = new Course("CS102", "Data Structures", 3, "F");

        calculator.addCourse(c1);
        calculator.addCourse(c2);
        assertEquals(6, calculator.getTotalCreditHours());
        assertEquals(12.0, calculator.getTotalGradePoints(), 0.001);
        assertEquals(2.00, calculator.calculateCgpa(), 0.001);

        calculator.removeCourse(1); // remove CS102
        assertEquals(3, calculator.getTotalCreditHours());
        assertEquals(12.0, calculator.getTotalGradePoints(), 0.001);
        assertEquals(4.00, calculator.calculateCgpa(), 0.001);
        assertEquals(AcademicStatus.PASS, calculator.getAcademicStatus());
    }
}
