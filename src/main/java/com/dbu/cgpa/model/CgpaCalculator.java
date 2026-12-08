package com.dbu.cgpa.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * CgpaCalculator encapsulates the core business logic for computing
 * Cumulative Grade Point Average (CGPA) and academic standing.
 *
 * <p>Formulas:
 * <ul>
 *   <li>Total Credit Hours = &sum; Course Credits</li>
 *   <li>Weighted Grade Point = Course Credit &times; Grade Point</li>
 *   <li>Total Grade Point = &sum; Weighted Grade Points</li>
 *   <li>CGPA = Total Grade Point / Total Credit Hours (rounded to 2 decimal places)</li>
 *   <li>Academic Status = based on DBU threshold criteria</li>
 * </ul>
 */
public class CgpaCalculator {

    private final List<Course> courses;

    public CgpaCalculator() {
        this.courses = new ArrayList<>();
    }

    /**
     * Adds a course to the list and updates row numbers.
     *
     * @param course Course to add
     */
    public void addCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        courses.add(course);
        updateRowNumbers();
    }

    /**
     * Removes a course by its index.
     *
     * @param index 0-based index of course
     * @return removed Course
     */
    public Course removeCourse(int index) {
        if (index < 0 || index >= courses.size()) {
            throw new IndexOutOfBoundsException("Invalid course index: " + index);
        }
        Course removed = courses.remove(index);
        updateRowNumbers();
        return removed;
    }

    /**
     * Removes a course by reference.
     *
     * @param course Course to remove
     * @return true if found and removed
     */
    public boolean removeCourse(Course course) {
        boolean removed = courses.remove(course);
        if (removed) {
            updateRowNumbers();
        }
        return removed;
    }

    /**
     * Clears all courses from the calculator.
     */
    public void clear() {
        courses.clear();
    }

    /**
     * Returns an unmodifiable view of courses.
     */
    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    /**
     * Returns number of courses added.
     */
    public int getCourseCount() {
        return courses.size();
    }

    /**
     * Calculates the sum of all course credit hours.
     * e.g., (5, 4, 5, 5 => 19)
     *
     * @return Total credit hours
     */
    public int getTotalCreditHours() {
        int totalCredits = 0;
        for (Course c : courses) {
            totalCredits += c.getCreditHours();
        }
        return totalCredits;
    }

    /**
     * Calculates the sum of all course weighted grade points.
     * e.g., (20, 16, 10, 15 => 61)
     *
     * @return Total weighted grade points
     */
    public double getTotalGradePoints() {
        double totalGP = 0.0;
        for (Course c : courses) {
            totalGP += c.getWeightedGradePoint();
        }
        return totalGP;
    }

    /**
     * Calculates CGPA: Total Grade Point / Total Credit Hours.
     * Rounded to 2 decimal places according to standard academic rules.
     * e.g. 61 / 19 => 3.21
     *
     * @return calculated CGPA, or 0.00 if no credit hours
     */
    public double calculateCgpa() {
        int totalCredits = getTotalCreditHours();
        if (totalCredits == 0) {
            return 0.00;
        }
        double totalGP = getTotalGradePoints();
        double cgpa = totalGP / totalCredits;

        // Round to 2 decimal places
        BigDecimal bd = BigDecimal.valueOf(cgpa);
        bd = bd.setScale(2, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    /**
     * Determines Academic Status based on current calculated CGPA.
     *
     * @return AcademicStatus (PASS, WARNING, READMISSION, DISMISSAL)
     */
    public AcademicStatus getAcademicStatus() {
        double cgpa = calculateCgpa();
        return AcademicStatus.fromCgpa(cgpa);
    }

    /**
     * Updates row numbers (# column) sequentially starting at 1.
     */
    private void updateRowNumbers() {
        for (int i = 0; i < courses.size(); i++) {
            courses.get(i).setRowNumber(i + 1);
        }
    }
}
