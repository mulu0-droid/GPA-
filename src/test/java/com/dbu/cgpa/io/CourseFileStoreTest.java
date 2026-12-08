package com.dbu.cgpa.io;

import com.dbu.cgpa.model.Course;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseFileStoreTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void savesAndLoadsCoursesAsTabDelimitedUtf8AndPreservesOptionalScore() throws IOException {
        Path file = temporaryDirectory.resolve("course.txt");
        List<Course> original = List.of(
                new Course("CS\\101", "Data\tStructures\nLab", 4, 87.5, "A"),
                new Course("MATH101", "Calculus", 3, "B+"));

        CourseFileStore.save(file, original);
        assertTrue(Files.readString(file).contains("\t"));
        List<Course> loaded = CourseFileStore.load(file);

        assertEquals(2, loaded.size());
        assertEquals(original.get(0).getCode(), loaded.get(0).getCode());
        assertEquals(original.get(0).getTitle(), loaded.get(0).getTitle());
        assertEquals(original.get(0).getCreditHours(), loaded.get(0).getCreditHours());
        assertEquals(original.get(0).getScore(), loaded.get(0).getScore());
        assertEquals(original.get(0).getLetterGrade(), loaded.get(0).getLetterGrade());
        assertEquals(original.get(0).getWeightedGradePoint(), loaded.get(0).getWeightedGradePoint());
        assertEquals(original.get(1).getCode(), loaded.get(1).getCode());
        assertEquals(original.get(1).getTitle(), loaded.get(1).getTitle());
        assertEquals(original.get(1).getCreditHours(), loaded.get(1).getCreditHours());
        assertEquals(original.get(1).getScore(), loaded.get(1).getScore());
        assertEquals(original.get(1).getLetterGrade(), loaded.get(1).getLetterGrade());
    }

    @Test
    void rejectsMalformedRowsWithTheirLineNumber() throws IOException {
        Path file = temporaryDirectory.resolve("course.txt");
        java.nio.file.Files.writeString(file, "CS101\tIntro\tthree\t\tA\n");

        IOException error = assertThrows(IOException.class, () -> CourseFileStore.load(file));
        assertTrue(error.getMessage().contains("line 1"));
    }
}
