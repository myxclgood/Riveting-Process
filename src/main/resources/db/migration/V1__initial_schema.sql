-- Initial database schema
-- This is a placeholder migration file for Flyway

CREATE TABLE IF NOT EXISTS system_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO system_info (version) VALUES ('1.0.0');
