CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    phone VARCHAR(20) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    avatar VARCHAR(255) NULL,
    gender TINYINT NOT NULL DEFAULT 0,
    birth_date DATE NULL,
    font_size_mode VARCHAR(20) NOT NULL DEFAULT 'standard',
    voice_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    dark_mode BOOLEAN NOT NULL DEFAULT FALSE,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE calc_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    calc_type VARCHAR(30) NOT NULL,
    input_data JSON NOT NULL,
    result_data JSON NOT NULL,
    summary VARCHAR(500) NOT NULL,
    score INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_calc_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_calc_records_user_created (user_id, created_at),
    INDEX idx_calc_records_type (calc_type)
);

CREATE TABLE favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    calc_record_id BIGINT NOT NULL,
    calc_type VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_favorites_record FOREIGN KEY (calc_record_id) REFERENCES calc_records(id),
    UNIQUE KEY uk_favorites_user_record (user_id, calc_record_id),
    INDEX idx_favorites_user_created (user_id, created_at)
);

CREATE TABLE chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    sources_json JSON NOT NULL,
    related_questions_json JSON NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_messages_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_chat_messages_user_created (user_id, created_at)
);