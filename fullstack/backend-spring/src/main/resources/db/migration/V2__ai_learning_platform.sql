-- AI/RAG/membership support. Flyway baselines legacy databases at version 1.

CREATE TABLE IF NOT EXISTS dictionary_entries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    lemma VARCHAR(100) NOT NULL,
    normalized_lemma VARCHAR(100) NOT NULL,
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    phonetic_us VARCHAR(100) NULL,
    phonetic_uk VARCHAR(100) NULL,
    part_of_speech VARCHAR(50) NULL,
    meaning_cn TEXT NULL,
    meaning_en TEXT NULL,
    synonyms JSON NULL,
    antonyms JSON NULL,
    examples JSON NULL,
    audio_us_url VARCHAR(500) NULL,
    audio_uk_url VARCHAR(500) NULL,
    source_name VARCHAR(100) NOT NULL,
    source_url VARCHAR(500) NULL,
    license_code VARCHAR(100) NULL,
    source_version VARCHAR(100) NULL,
    review_status VARCHAR(20) NOT NULL DEFAULT 'pending',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dictionary_lemma_source (normalized_lemma, language, source_name),
    KEY idx_dictionary_lookup (normalized_lemma, language, review_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ai_quota_usage (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    feature_code VARCHAR(50) NOT NULL,
    usage_date DATE NOT NULL,
    used_units INT NOT NULL DEFAULT 0,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ai_quota_user_feature_date (user_id, feature_code, usage_date),
    CONSTRAINT fk_ai_quota_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ai_usage_ledger (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    feature_code VARCHAR(50) NOT NULL,
    provider VARCHAR(50) NULL,
    model_name VARCHAR(100) NULL,
    input_units INT NOT NULL DEFAULT 0,
    output_units INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL,
    latency_ms INT NULL,
    error_code VARCHAR(50) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ai_usage_request (request_id),
    KEY idx_ai_usage_user_created (user_id, created_at),
    CONSTRAINT fk_ai_usage_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ai_conversations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    scene VARCHAR(30) NOT NULL,
    story_id BIGINT NULL,
    chapter_id BIGINT NULL,
    summary TEXT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'active',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_ai_conversation_user_updated (user_id, updated_at),
    CONSTRAINT fk_ai_conversation_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ai_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    content MEDIUMTEXT NOT NULL,
    citations JSON NULL,
    model_name VARCHAR(100) NULL,
    prompt_version VARCHAR(50) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_ai_message_conversation (conversation_id, id),
    CONSTRAINT fk_ai_message_conversation FOREIGN KEY (conversation_id)
        REFERENCES ai_conversations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS content_sources (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source_type VARCHAR(30) NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NULL,
    source_url VARCHAR(500) NULL,
    license_code VARCHAR(100) NULL,
    license_evidence_url VARCHAR(500) NULL,
    allowed_regions VARCHAR(500) NULL,
    commercial_use TINYINT NOT NULL DEFAULT 0,
    derivative_use TINYINT NOT NULL DEFAULT 0,
    ai_processing_allowed TINYINT NOT NULL DEFAULT 0,
    expires_at DATETIME NULL,
    review_status VARCHAR(20) NOT NULL DEFAULT 'pending',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS content_versions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source_id BIGINT NOT NULL,
    story_id BIGINT NULL,
    chapter_id BIGINT NULL,
    version_no VARCHAR(50) NOT NULL,
    content_hash CHAR(64) NOT NULL,
    parser_version VARCHAR(50) NULL,
    embedding_model VARCHAR(100) NULL,
    index_status VARCHAR(20) NOT NULL DEFAULT 'pending',
    published_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_content_version_hash (source_id, content_hash),
    CONSTRAINT fk_content_version_source FOREIGN KEY (source_id)
        REFERENCES content_sources(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
