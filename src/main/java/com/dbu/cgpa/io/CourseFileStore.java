package com.dbu.cgpa.io;

import com.dbu.cgpa.model.Course;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CourseFileStore {

    private CourseFileStore() {
    }

    public static void save(Path path, List<Course> courses) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Course course : courses) {
                writer.write(escape(course.getCode()));
                writer.write('\t');
                writer.write(escape(course.getTitle()));
                writer.write('\t');
                writer.write(Integer.toString(course.getCreditHours()));
                writer.write('\t');
                writer.write(course.getScore() == null ? "" : course.getScore().toString());
                writer.write('\t');
                writer.write(course.getLetterGrade());
                writer.newLine();
            }
        }
    }

    public static List<Course> load(Path path) throws IOException {
        List<Course> courses = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isEmpty()) {
                    continue;
                }

                String[] fields = line.split("\t", -1);
                if (fields.length != 5) {
                    throw malformedLine(lineNumber, "Expected 5 tab-separated fields.");
                }

                try {
                    String code = unescape(fields[0]);
                    String title = unescape(fields[1]);
                    int credits = Integer.parseInt(fields[2]);
                    Double score = fields[3].isEmpty() ? null : Double.valueOf(fields[3]);
                    if (score != null && (!Double.isFinite(score) || score < 0.0 || score > 100.0)) {
                        throw new IllegalArgumentException("Score must be between 0 and 100.");
                    }
                    String letterGrade = fields[4];
                    courses.add(new Course(code, title, credits, score, letterGrade));
                } catch (IOException | IllegalArgumentException e) {
                    throw malformedLine(lineNumber, e.getMessage());
                }
            }
        }
        return courses;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static String unescape(String value) throws IOException {
        StringBuilder decoded = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current != '\\') {
                decoded.append(current);
                continue;
            }
            if (++i >= value.length()) {
                throw new IOException("Incomplete escape sequence.");
            }
            switch (value.charAt(i)) {
                case '\\':
                    decoded.append('\\');
                    break;
                case 't':
                    decoded.append('\t');
                    break;
                case 'n':
                    decoded.append('\n');
                    break;
                case 'r':
                    decoded.append('\r');
                    break;
                default:
                    throw new IOException("Invalid escape sequence.");
            }
        }
        return decoded.toString();
    }

    private static IOException malformedLine(int lineNumber, String message) {
        return new IOException("Invalid course data on line " + lineNumber + ": " + message);
    }
}
