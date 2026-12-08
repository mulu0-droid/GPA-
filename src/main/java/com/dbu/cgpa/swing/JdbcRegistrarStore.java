package com.dbu.cgpa.swing;

import com.dbu.cgpa.student.StudentDatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class JdbcRegistrarStore implements RegistrarStore {
    private static final String INSERT_RECORD =
            "INSERT INTO registrar_records (record_type) VALUES (?)";
    private static final String INSERT_FIELD = """
            INSERT INTO registrar_record_fields (record_id, field_position, field_value)
            VALUES (?, ?, ?)
            """;
    private static final String SELECT_RECORDS = """
            SELECT r.record_id, r.record_type, f.field_position, f.field_value
            FROM registrar_records r
            LEFT JOIN registrar_record_fields f ON f.record_id = r.record_id
            WHERE r.record_type = ?
            ORDER BY r.record_id, f.field_position
            """;
    private static final String SELECT_ALL_RECORDS = """
            SELECT r.record_id, r.record_type, f.field_position, f.field_value
            FROM registrar_records r
            LEFT JOIN registrar_record_fields f ON f.record_id = r.record_id
            ORDER BY r.record_id, f.field_position
            """;
    private static final String DELETE_RECORD = "DELETE FROM registrar_records WHERE record_id = ?";

    private final StudentDatabaseConfig config;

    public JdbcRegistrarStore(StudentDatabaseConfig config) {
        this.config = config;
    }

    @Override
    public List<RegistrarRecord> list(String type) throws SQLException {
        try (Connection connection = config.openConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_RECORDS)) {
            statement.setString(1, type);
            try (ResultSet results = statement.executeQuery()) {
                return readRecords(results).values().stream().map(StoredRecord::record).toList();
            }
        }
    }

    @Override
    public void add(RegistrarRecord record) throws SQLException {
        try (Connection connection = config.openConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement insertRecord = connection.prepareStatement(
                    INSERT_RECORD, Statement.RETURN_GENERATED_KEYS)) {
                insertRecord.setString(1, record.type());
                insertRecord.executeUpdate();
                long recordId;
                try (ResultSet keys = insertRecord.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("The database did not return the new registrar record ID.");
                    }
                    recordId = keys.getLong(1);
                }

                if (!record.fields().isEmpty()) {
                    try (PreparedStatement insertField = connection.prepareStatement(INSERT_FIELD)) {
                        for (int i = 0; i < record.fields().size(); i++) {
                            insertField.setLong(1, recordId);
                            insertField.setInt(2, i);
                            insertField.setString(3, record.fields().get(i));
                            insertField.addBatch();
                        }
                        insertField.executeBatch();
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    @Override
    public int removeIf(Predicate<RegistrarRecord> predicate) throws SQLException {
        try (Connection connection = config.openConnection()) {
            connection.setAutoCommit(false);
            try {
                Map<Long, StoredRecord> records;
                try (PreparedStatement statement = connection.prepareStatement(SELECT_ALL_RECORDS);
                     ResultSet results = statement.executeQuery()) {
                    records = readRecords(results);
                }

                List<Long> recordIds = records.values().stream()
                        .filter(stored -> predicate.test(stored.record()))
                        .map(StoredRecord::id)
                        .toList();
                if (recordIds.isEmpty()) {
                    connection.commit();
                    return 0;
                }

                try (PreparedStatement statement = connection.prepareStatement(DELETE_RECORD)) {
                    for (Long recordId : recordIds) {
                        statement.setLong(1, recordId);
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }
                connection.commit();
                return recordIds.size();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    private static Map<Long, StoredRecord> readRecords(ResultSet results) throws SQLException {
        Map<Long, StoredRecordBuilder> builders = new LinkedHashMap<>();
        while (results.next()) {
            long id = results.getLong("record_id");
            StoredRecordBuilder builder = builders.get(id);
            if (builder == null) {
                builder = new StoredRecordBuilder(id, results.getString("record_type"));
                builders.put(id, builder);
            }
            if (results.getObject("field_position") != null) {
                builder.fields().add(results.getString("field_value"));
            }
        }

        Map<Long, StoredRecord> records = new LinkedHashMap<>();
        for (StoredRecordBuilder builder : builders.values()) {
            records.put(builder.id(), new StoredRecord(
                    builder.id(), new RegistrarRecord(builder.type(), builder.fields())));
        }
        return records;
    }

    private static void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            original.addSuppressed(rollbackFailure);
        }
    }

    private record StoredRecord(long id, RegistrarRecord record) {
    }

    private record StoredRecordBuilder(long id, String type, List<String> fields) {
        private StoredRecordBuilder(long id, String type) {
            this(id, type, new ArrayList<>());
        }
    }
}
