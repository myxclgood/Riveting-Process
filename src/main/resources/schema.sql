-- Process Cards Table
CREATE TABLE IF NOT EXISTS process_card (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL,
    version VARCHAR(50) NOT NULL,
    owner VARCHAR(100) NOT NULL,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    approval_state VARCHAR(50),
    deleted TINYINT DEFAULT 0,
    INDEX idx_pc_status (status),
    INDEX idx_pc_version (version),
    INDEX idx_pc_owner (owner),
    INDEX idx_pc_created_date (created_date),
    INDEX idx_pc_updated_date (updated_date),
    INDEX idx_pc_approval_state (approval_state),
    INDEX idx_pc_composite_search (status, version, owner)
);

-- Documents Table
CREATE TABLE IF NOT EXISTS document (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT,
    document_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    version VARCHAR(50) NOT NULL,
    owner VARCHAR(100) NOT NULL,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    file_path VARCHAR(500),
    deleted TINYINT DEFAULT 0,
    INDEX idx_doc_status (status),
    INDEX idx_doc_version (version),
    INDEX idx_doc_owner (owner),
    INDEX idx_doc_created_date (created_date),
    INDEX idx_doc_updated_date (updated_date),
    INDEX idx_doc_document_type (document_type),
    INDEX idx_doc_composite_search (status, version, owner)
);

-- ITP Plans Table
CREATE TABLE IF NOT EXISTS itp_plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_name VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL,
    version VARCHAR(50) NOT NULL,
    owner VARCHAR(100) NOT NULL,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    inspection_date TIMESTAMP,
    test_type VARCHAR(100),
    deleted TINYINT DEFAULT 0,
    INDEX idx_itp_status (status),
    INDEX idx_itp_version (version),
    INDEX idx_itp_owner (owner),
    INDEX idx_itp_created_date (created_date),
    INDEX idx_itp_updated_date (updated_date),
    INDEX idx_itp_test_type (test_type),
    INDEX idx_itp_composite_search (status, version, owner)
);
