CREATE TABLE IF NOT EXISTS diagnostic_sessions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    cefr_level VARCHAR(2) NOT NULL,
    correct_count INT NOT NULL,
    total_count INT NOT NULL,
    accuracy INT NOT NULL,
    duration_seconds INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_diagnostic_session_user_created (user_id, created_at),
    CONSTRAINT fk_diagnostic_session_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
