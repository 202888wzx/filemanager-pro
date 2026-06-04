CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    display_name VARCHAR(64) NOT NULL,
    role VARCHAR(32) NOT NULL,
    avatar VARCHAR(255),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS file_folder (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(128) NOT NULL,
    owner_id BIGINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS file_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    folder_id BIGINT NOT NULL DEFAULT 0,
    owner_id BIGINT NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(255) NOT NULL,
    storage_path VARCHAR(512) NOT NULL,
    file_ext VARCHAR(32),
    content_type VARCHAR(128),
    size_bytes BIGINT NOT NULL DEFAULT 0,
    md5 VARCHAR(64),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    original_path VARCHAR(512),
    file_ext_attr TEXT,
    ai_processed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS file_share (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    share_code VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(64),
    expire_at TIMESTAMP,
    max_visits INT NOT NULL DEFAULT 0,
    visits INT NOT NULL DEFAULT 0,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(64),
    action VARCHAR(64) NOT NULL,
    target VARCHAR(255),
    ip VARCHAR(64),
    user_agent VARCHAR(512),
    success BOOLEAN NOT NULL DEFAULT TRUE,
    message VARCHAR(512),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transfer_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    progress INT NOT NULL DEFAULT 0,
    file_name VARCHAR(255),
    result_path VARCHAR(512),
    error_message VARCHAR(512),
    created_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS job_execution_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_name VARCHAR(128) NOT NULL,
    trigger_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(32) NOT NULL,
    duration_ms BIGINT NOT NULL DEFAULT 0,
    error_message VARCHAR(1024)
);

CREATE TABLE IF NOT EXISTS daily_stat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stat_date DATE NOT NULL UNIQUE,
    upload_count INT NOT NULL DEFAULT 0,
    file_count INT NOT NULL DEFAULT 0,
    export_count INT NOT NULL DEFAULT 0,
    storage_bytes BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ai_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    prompt TEXT,
    result TEXT,
    related_file_id BIGINT,
    created_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO sys_user (username, password, display_name, role)
SELECT 'admin', 'admin123', '系统管理员', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'admin');

INSERT INTO sys_user (username, password, display_name, role)
SELECT 'user', 'user123', '普通用户', 'USER'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'user');

INSERT INTO file_folder (parent_id, name, owner_id)
SELECT 0, '合同文档', 1 WHERE NOT EXISTS (SELECT 1 FROM file_folder WHERE name = '合同文档');
INSERT INTO file_folder (parent_id, name, owner_id)
SELECT 0, '运营报表', 1 WHERE NOT EXISTS (SELECT 1 FROM file_folder WHERE name = '运营报表');
INSERT INTO file_folder (parent_id, name, owner_id)
SELECT 0, '图片素材', 1 WHERE NOT EXISTS (SELECT 1 FROM file_folder WHERE name = '图片素材');
