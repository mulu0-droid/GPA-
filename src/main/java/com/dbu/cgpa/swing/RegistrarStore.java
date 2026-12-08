package com.dbu.cgpa.swing;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Predicate;

public interface RegistrarStore {
    List<RegistrarRecord> list(String type) throws SQLException;

    void add(RegistrarRecord record) throws SQLException;

    int removeIf(Predicate<RegistrarRecord> predicate) throws SQLException;
}

record RegistrarRecord(String type, List<String> fields) {
    RegistrarRecord {
        if (type == null || type.isBlank() || type.length() > 64) {
            throw new IllegalArgumentException("Record type must contain 1 to 64 characters.");
        }
        fields = List.copyOf(fields);
    }
}
