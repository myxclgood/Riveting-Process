-- Process Cards Table
CREATE TABLE IF NOT EXISTS process_card (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    version INT NOT NULL DEFAULT 1,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

-- Process Steps Table
CREATE TABLE IF NOT EXISTS process_step (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    process_card_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    step_order INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    FOREIGN KEY (process_card_id) REFERENCES process_card(id) ON DELETE CASCADE
);

-- Process Parameters Table
CREATE TABLE IF NOT EXISTS process_parameter (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    step_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    parameter_type VARCHAR(50) NOT NULL,
    default_value TEXT,
    required BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    FOREIGN KEY (step_id) REFERENCES process_step(id) ON DELETE CASCADE
);

-- Process Dependencies Table
CREATE TABLE IF NOT EXISTS process_dependency (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    step_id BIGINT NOT NULL,
    predecessor_step_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    FOREIGN KEY (step_id) REFERENCES process_step(id) ON DELETE CASCADE,
    FOREIGN KEY (predecessor_step_id) REFERENCES process_step(id) ON DELETE CASCADE,
    UNIQUE KEY unique_dependency (step_id, predecessor_step_id)
);

-- Indexes for performance
CREATE INDEX idx_process_step_card_id ON process_step(process_card_id);
CREATE INDEX idx_process_parameter_step_id ON process_parameter(step_id);
CREATE INDEX idx_process_dependency_step_id ON process_dependency(step_id);
CREATE INDEX idx_process_dependency_predecessor_id ON process_dependency(predecessor_step_id);
