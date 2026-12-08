CREATE DATABASE IF NOT EXISTS dbu_registrar
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dbu_registrar;

CREATE TABLE IF NOT EXISTS students (
    student_pk BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    student_id VARCHAR(64) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    department VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    photo MEDIUMBLOB NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (student_pk),
    UNIQUE KEY uq_students_student_id (student_id),
    UNIQUE KEY uq_students_email (email)
) ENGINE=InnoDB
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS registrar_records (
    record_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    record_type VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (record_id),
    KEY idx_registrar_records_type_record (record_type, record_id)
) ENGINE=InnoDB
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS registrar_record_fields (
    record_id BIGINT UNSIGNED NOT NULL,
    field_position INT UNSIGNED NOT NULL,
    field_value LONGTEXT NOT NULL,
    PRIMARY KEY (record_id, field_position),
    CONSTRAINT fk_registrar_record_fields_record
        FOREIGN KEY (record_id) REFERENCES registrar_records (record_id)
        ON DELETE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
