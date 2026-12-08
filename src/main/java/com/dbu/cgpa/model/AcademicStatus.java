package com.dbu.cgpa.model;

/**
 * AcademicStatus enum representing a student's academic standing
 * based on Debre Berhan University (DBU) regulations:
 * <ul>
 *   <li>CGPA &ge; 2.00: Pass (Good Academic Standing)</li>
 *   <li>1.75 &le; CGPA &lt; 2.00: Warning (Academic Warning)</li>
 *   <li>1.50 &le; CGPA &lt; 1.75: Readmission (Academic Readmission)</li>
 *   <li>CGPA &lt; 1.50: Dismissal (Academic Dismissal)</li>
 * </ul>
 */
public enum AcademicStatus {
    PASS("Pass", "Student in good standing (CGPA >= 2.00)", "#10B981", "#E6F4EA"),
    WARNING("Warning", "Academic Warning (1.75 <= CGPA < 2.00)", "#F59E0B", "#FEF3C7"),
    READMISSION("Readmission", "Academic Readmission (1.50 <= CGPA < 1.75)", "#F97316", "#FFEDD5"),
    DISMISSAL("Academic Dismissal", "Academic Dismissal (CGPA < 1.50)", "#EF4444", "#FEE2E2");

    private final String displayName;
    private final String description;
    private final String colorHex;
    private final String backgroundColorHex;

    AcademicStatus(String displayName, String description, String colorHex, String backgroundColorHex) {
        this.displayName = displayName;
        this.description = description;
        this.colorHex = colorHex;
        this.backgroundColorHex = backgroundColorHex;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getColorHex() {
        return colorHex;
    }

    public String getBackgroundColorHex() {
        return backgroundColorHex;
    }

    /**
     * Determines the academic status based on the given CGPA.
     *
     * @param cgpa Cumulative Grade Point Average
     * @return AcademicStatus matching the DBU threshold
     */
    public static AcademicStatus fromCgpa(double cgpa) {
        if (cgpa >= 2.0) {
            return PASS;
        } else if (cgpa >= 1.75) {
            return WARNING;
        } else if (cgpa >= 1.50) {
            return READMISSION;
        } else {
            return DISMISSAL;
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
