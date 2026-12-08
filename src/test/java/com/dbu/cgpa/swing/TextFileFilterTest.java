package com.dbu.cgpa.swing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextFileFilterTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void acceptsDirectoriesAndTextFilesButRejectsOtherFiles() throws IOException {
        File directory = temporaryDirectory.toFile();
        File textFile = Files.createFile(temporaryDirectory.resolve("notes.TXT")).toFile();
        File otherFile = Files.createFile(temporaryDirectory.resolve("notes.pdf")).toFile();
        TextFileFilter filter = new TextFileFilter();

        assertTrue(filter.accept(directory));
        assertTrue(filter.accept(textFile));
        assertFalse(filter.accept(otherFile));
        assertTrue(filter.getDescription().contains("*.txt"));
    }
}
