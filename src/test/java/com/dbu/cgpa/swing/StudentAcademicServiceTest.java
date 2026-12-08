package com.dbu.cgpa.swing;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentAcademicServiceTest {
    @Test
    void savesCourseGradesAndCalculatesStudentCgpaAndStatus() throws SQLException {
        RegistrarStore store = new InMemoryRegistrarStore();
        StudentAcademicService service = new StudentAcademicService();
        store.add(new RegistrarRecord("student", List.of("S-101", "Student One", "")));

        service.addGrade(store, "S-101", "CS101", "Programming", 3, 90);
        service.addGrade(store, "S-101", "MA101", "Mathematics", 3, 50);

        StudentAcademicService.AcademicSummary summary = service.summaryFor(store, "S-101");
        assertEquals(6, summary.totalCredits());
        assertEquals(18.0, summary.totalWeightedGradePoints());
        assertEquals(3.0, summary.cgpa());
        assertEquals("Pass", summary.status().getDisplayName());
        assertEquals(2, summary.courseCount());
    }

    @Test
    void rejectsDuplicateCourseCodesAndInvalidScores() throws SQLException {
        RegistrarStore store = new InMemoryRegistrarStore();
        StudentAcademicService service = new StudentAcademicService();
        service.addGrade(store, "S-101", "CS101", "Programming", 3, 90);

        assertThrows(IllegalArgumentException.class,
                () -> service.addGrade(store, "S-101", "cs101", "Different course", 3, 80));
        assertThrows(IllegalArgumentException.class,
                () -> service.addGrade(store, "S-101", "CS102", "Algorithms", 3, Double.NaN));
        assertEquals(1, service.gradesFor(store, "S-101").size());
    }

    @Test
    void deletingGradeRemovesItAndRecalculatesCgpa() throws SQLException {
        RegistrarStore store = new InMemoryRegistrarStore();
        StudentAcademicService service = new StudentAcademicService();
        service.addGrade(store, "S-101", "CS101", "Programming", 3, 90);
        service.addGrade(store, "S-101", "MA101", "Mathematics", 3, 50);

        assertEquals(1, service.removeGrade(store, "S-101", "CS101"));
        StudentAcademicService.AcademicSummary summary = service.summaryFor(store, "S-101");

        assertEquals(3, summary.totalCredits());
        assertEquals(2.0, summary.cgpa());
        assertEquals("Pass", summary.status().getDisplayName());
    }

    private static final class InMemoryRegistrarStore implements RegistrarStore {
        private final List<RegistrarRecord> records = new ArrayList<>();

        @Override
        public List<RegistrarRecord> list(String type) {
            return records.stream().filter(record -> record.type().equals(type)).toList();
        }

        @Override
        public void add(RegistrarRecord record) {
            records.add(record);
        }

        @Override
        public int removeIf(Predicate<RegistrarRecord> predicate) {
            int previousSize = records.size();
            records.removeIf(predicate);
            return previousSize - records.size();
        }
    }
}
