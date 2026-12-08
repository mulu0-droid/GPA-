package com.dbu.cgpa;

import com.dbu.cgpa.model.AcademicStatus;
import com.dbu.cgpa.model.CgpaCalculator;
import com.dbu.cgpa.model.Course;
import com.dbu.cgpa.model.GradeScale;

/**
 * Standalone test runner that executes and validates all criteria
 * from Lab Exercise - 01 without requiring external testing frameworks.
 */
public class StandaloneTestRunner {

    private static int passedCount = 0;
    private static int failedCount = 0;

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("   DBU CGPA CALCULATOR - LAB EXERCISE 01 VERIFICATION SUITE   ");
        System.out.println("===============================================================");

        testCriteria1_GradeScaleMapping();
        testCriteria2_WeightedGradePoints();
        testCriteria3_SumOfCredits();
        testCriteria4_SumOfWeightedPoints();
        testCriteria5_CgpaCalculation();
        testCriteria6_AcademicStatusThresholds();
        testScoreConversion();
        testCourseRemoval();
        testEmptyState();

        System.out.println("===============================================================");
        System.out.printf("   TEST SUMMARY: %d Passed, %d Failed (%.1f%% Success)%n",
                passedCount, failedCount, (passedCount * 100.0) / (passedCount + failedCount));
        System.out.println("===============================================================");
    }

    private static void testCriteria1_GradeScaleMapping() {
        try {
            assertCondition(GradeScale.letterGradeToGradePoint("A+") == 4.0, "A+ must be 4.0");
            assertCondition(GradeScale.letterGradeToGradePoint("A") == 4.0, "A must be 4.0");
            assertCondition(GradeScale.letterGradeToGradePoint("A-") == 3.75, "A- must be 3.75");
            assertCondition(GradeScale.letterGradeToGradePoint("B+") == 3.5, "B+ must be 3.5");
            assertCondition(GradeScale.letterGradeToGradePoint("B") == 3.0, "B must be 3.0");
            assertCondition(GradeScale.letterGradeToGradePoint("B-") == 2.75, "B- must be 2.75");
            assertCondition(GradeScale.letterGradeToGradePoint("C+") == 2.5, "C+ must be 2.5");
            assertCondition(GradeScale.letterGradeToGradePoint("C") == 2.0, "C must be 2.0");
            assertCondition(GradeScale.letterGradeToGradePoint("C-") == 1.5, "C- must be 1.5");
            assertCondition(GradeScale.letterGradeToGradePoint("D") == 1.0, "D must be 1.0");
            assertCondition(GradeScale.letterGradeToGradePoint("F") == 0.0, "F must be 0.0");
            recordPass("Criteria 1: Determine Letter Grade & Grade Point (A=>4.0, A-=>3.75, C=>2.0, F=>0.0)");
        } catch (Throwable t) {
            recordFail("Criteria 1: Determine Letter Grade & Grade Point", t);
        }
    }

    private static void testCriteria2_WeightedGradePoints() {
        try {
            Course c1 = new Course("CoSc2022", "OOP", 5, "A"); // 5 * 4.0 = 20
            Course c2 = new Course("CoSc2011", "DSA", 4, "A"); // 4 * 4.0 = 16
            Course c3 = new Course("Math2012", "Discrete", 5, "C"); // 5 * 2.0 = 10
            Course c4 = new Course("CoSc2031", "COA", 5, "B"); // 5 * 3.0 = 15

            assertCondition(Math.abs(c1.getWeightedGradePoint() - 20.0) < 0.001, "5 & A => 20");
            assertCondition(Math.abs(c2.getWeightedGradePoint() - 16.0) < 0.001, "4 & A => 16");
            assertCondition(Math.abs(c3.getWeightedGradePoint() - 10.0) < 0.001, "5 & C => 10");
            assertCondition(Math.abs(c4.getWeightedGradePoint() - 15.0) < 0.001, "5 & B => 15");
            recordPass("Criteria 2: Calculate Weighted Grade Point (5 & A => 20, 4 & A => 16, 5 & C => 10, 5 & B => 15)");
        } catch (Throwable t) {
            recordFail("Criteria 2: Calculate Weighted Grade Point", t);
        }
    }

    private static void testCriteria3_SumOfCredits() {
        try {
            CgpaCalculator calc = new CgpaCalculator();
            calc.addCourse(new Course("CoSc2022", "OOP", 5, "A"));
            calc.addCourse(new Course("CoSc2011", "DSA", 4, "A"));
            calc.addCourse(new Course("Math2012", "Discrete", 5, "C"));
            calc.addCourse(new Course("CoSc2031", "COA", 5, "B"));

            assertCondition(calc.getTotalCreditHours() == 19, "Sum of credits must be 19");
            recordPass("Criteria 3: Calculate Sum of all course Credit (5, 4, 5, 5 => 19)");
        } catch (Throwable t) {
            recordFail("Criteria 3: Calculate Sum of all course Credit", t);
        }
    }

    private static void testCriteria4_SumOfWeightedPoints() {
        try {
            CgpaCalculator calc = new CgpaCalculator();
            calc.addCourse(new Course("CoSc2022", "OOP", 5, "A"));
            calc.addCourse(new Course("CoSc2011", "DSA", 4, "A"));
            calc.addCourse(new Course("Math2012", "Discrete", 5, "C"));
            calc.addCourse(new Course("CoSc2031", "COA", 5, "B"));

            assertCondition(Math.abs(calc.getTotalGradePoints() - 61.0) < 0.001, "Sum of GP must be 61");
            recordPass("Criteria 4: Calculate Sum of all course weighted Grade Point (20, 16, 10, 15 => 61)");
        } catch (Throwable t) {
            recordFail("Criteria 4: Calculate Sum of all course weighted Grade Point", t);
        }
    }

    private static void testCriteria5_CgpaCalculation() {
        try {
            CgpaCalculator calc = new CgpaCalculator();
            calc.addCourse(new Course("CoSc2022", "OOP", 5, "A"));
            calc.addCourse(new Course("CoSc2011", "DSA", 4, "A"));
            calc.addCourse(new Course("Math2012", "Discrete", 5, "C"));
            calc.addCourse(new Course("CoSc2031", "COA", 5, "B"));

            assertCondition(Math.abs(calc.calculateCgpa() - 3.21) < 0.001, "CGPA 61 / 19 must be 3.21");
            recordPass("Criteria 5: Calculate CGPA, Total Grade Point / Total Credit (61 / 19 => 3.21)");
        } catch (Throwable t) {
            recordFail("Criteria 5: Calculate CGPA", t);
        }
    }

    private static void testCriteria6_AcademicStatusThresholds() {
        try {
            assertCondition(AcademicStatus.fromCgpa(4.00) == AcademicStatus.PASS, "4.00 => PASS");
            assertCondition(AcademicStatus.fromCgpa(3.21) == AcademicStatus.PASS, "3.21 => PASS");
            assertCondition(AcademicStatus.fromCgpa(2.00) == AcademicStatus.PASS, "2.00 => PASS");
            assertCondition(AcademicStatus.fromCgpa(1.99) == AcademicStatus.WARNING, "1.99 => WARNING");
            assertCondition(AcademicStatus.fromCgpa(1.75) == AcademicStatus.WARNING, "1.75 => WARNING");
            assertCondition(AcademicStatus.fromCgpa(1.74) == AcademicStatus.READMISSION, "1.74 => READMISSION");
            assertCondition(AcademicStatus.fromCgpa(1.50) == AcademicStatus.READMISSION, "1.50 => READMISSION");
            assertCondition(AcademicStatus.fromCgpa(1.49) == AcademicStatus.DISMISSAL, "1.49 => DISMISSAL");
            assertCondition(AcademicStatus.fromCgpa(0.00) == AcademicStatus.DISMISSAL, "0.00 => DISMISSAL");
            recordPass("Criteria 6: Academic Status (>=2.0 => Pass, >=1.75 => Warning, >=1.50 => Readmission, <1.50 => Dismissal)");
        } catch (Throwable t) {
            recordFail("Criteria 6: Academic Status", t);
        }
    }

    private static void testScoreConversion() {
        try {
            assertCondition("A+".equals(GradeScale.scoreToLetterGrade(95.0)), "95 => A+");
            assertCondition("A".equals(GradeScale.scoreToLetterGrade(88.0)), "88 => A");
            assertCondition("A-".equals(GradeScale.scoreToLetterGrade(82.0)), "82 => A-");
            assertCondition("B+".equals(GradeScale.scoreToLetterGrade(78.0)), "78 => B+");
            assertCondition("B".equals(GradeScale.scoreToLetterGrade(72.0)), "72 => B");
            assertCondition("C".equals(GradeScale.scoreToLetterGrade(55.0)), "55 => C");
            assertCondition("F".equals(GradeScale.scoreToLetterGrade(35.0)), "35 => F");
            recordPass("Raw Score (0-100) to DBU Letter Grade mapping");
        } catch (Throwable t) {
            recordFail("Raw Score (0-100) to DBU Letter Grade mapping", t);
        }
    }

    private static void testCourseRemoval() {
        try {
            CgpaCalculator calc = new CgpaCalculator();
            calc.addCourse(new Course("CS101", "Programming", 3, "A"));
            calc.addCourse(new Course("CS102", "Architecture", 3, "F"));
            assertCondition(calc.getTotalCreditHours() == 6, "Total credits 6");
            assertCondition(calc.calculateCgpa() == 2.00, "CGPA 2.00");

            calc.removeCourse(1);
            assertCondition(calc.getTotalCreditHours() == 3, "Total credits 3 after removal");
            assertCondition(calc.calculateCgpa() == 4.00, "CGPA 4.00 after removal");
            recordPass("Dynamic Course Removal & Recalculation");
        } catch (Throwable t) {
            recordFail("Dynamic Course Removal & Recalculation", t);
        }
    }

    private static void testEmptyState() {
        try {
            CgpaCalculator calc = new CgpaCalculator();
            assertCondition(calc.getTotalCreditHours() == 0, "Credits 0");
            assertCondition(calc.getTotalGradePoints() == 0.0, "GP 0.0");
            assertCondition(calc.calculateCgpa() == 0.00, "CGPA 0.00");
            recordPass("Empty State & Zero-Credit Safe Handling");
        } catch (Throwable t) {
            recordFail("Empty State & Zero-Credit Safe Handling", t);
        }
    }

    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void recordPass(String name) {
        passedCount++;
        System.out.println("  [PASS] " + name);
    }

    private static void recordFail(String name, Throwable t) {
        failedCount++;
        System.err.println("  [FAIL] " + name + ": " + t.getMessage());
    }
}
