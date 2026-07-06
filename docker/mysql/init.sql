-- MySQL 초기화 스크립트
-- 데이터베이스: document_analysis
-- 용도: 애플리케이션 초기 테이블 생성 (선택사항)
-- JPA ddl-auto: update를 사용하면 자동 생성되지만, 명시적 테이블 설정을 위해 사용 가능

USE document_analysis;

-- ============================================
-- 1. Users 테이블 생성
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NULL,
    last_name VARCHAR(50) NULL,
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    role ENUM('ADMIN', 'USER', 'VIEWER') NOT NULL DEFAULT 'USER',
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status),
    CONSTRAINT chk_email_format CHECK (email LIKE '%@%.%')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- 2. Documents 테이블 생성
-- ============================================
CREATE TABLE IF NOT EXISTS documents (
    document_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    storage_provider ENUM('LOCAL', 'S3') NOT NULL DEFAULT 'LOCAL',
    status ENUM('UPLOADED', 'DELETED') NOT NULL DEFAULT 'UPLOADED',
    description TEXT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY fk_documents_user_id (user_id),
    INDEX idx_documents_status (status),
    INDEX idx_documents_storage_provider (storage_provider),
    INDEX idx_documents_user_id_status (user_id, status),
    INDEX idx_documents_storage_provider_uploaded_at (storage_provider, uploaded_at),
    CONSTRAINT fk_documents_user FOREIGN KEY (user_id) 
        REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_file_size CHECK (file_size > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- 3. Analysis_Jobs 테이블 생성
-- ============================================
CREATE TABLE IF NOT EXISTS analysis_jobs (
    job_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    document_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    analysis_type ENUM('SUMMARY', 'EXTRACTION', 'CLASSIFICATION', 'CUSTOM') NOT NULL,
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED') NOT NULL DEFAULT 'PENDING',
    priority INT NOT NULL DEFAULT 5,
    progress INT NOT NULL DEFAULT 0,
    requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    error_message TEXT NULL,
    processing_time_ms BIGINT NULL,
    retry_count INT NOT NULL DEFAULT 0,
    max_retries INT NOT NULL DEFAULT 3,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY fk_analysis_jobs_document_id (document_id),
    KEY fk_analysis_jobs_user_id (user_id),
    INDEX idx_analysis_jobs_status (status),
    INDEX idx_analysis_jobs_status_priority (status, priority),
    INDEX idx_analysis_jobs_user_id_status (user_id, status),
    INDEX idx_analysis_jobs_user_id_created_at (user_id, created_at DESC),
    CONSTRAINT fk_analysis_jobs_document FOREIGN KEY (document_id) 
        REFERENCES documents(document_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_analysis_jobs_user FOREIGN KEY (user_id) 
        REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_priority CHECK (priority >= 1 AND priority <= 10),
    CONSTRAINT chk_progress CHECK (progress >= 0 AND progress <= 100),
    CONSTRAINT chk_retry_count CHECK (retry_count >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- 4. Analysis_Results 테이블 생성
-- ============================================
CREATE TABLE IF NOT EXISTS analysis_results (
    result_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_id BIGINT NOT NULL UNIQUE,
    document_id BIGINT NOT NULL,
    analysis_type ENUM('SUMMARY', 'EXTRACTION', 'CLASSIFICATION', 'CUSTOM') NOT NULL,
    result_data JSON NOT NULL,
    confidence_score FLOAT NULL,
    tokens_used INT NULL,
    processing_time_ms BIGINT NULL,
    model_used VARCHAR(100) NULL,
    cost DECIMAL(10, 4) NULL,
    status ENUM('SUCCESS', 'PARTIAL', 'FAILED') NOT NULL DEFAULT 'SUCCESS',
    notes TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY fk_analysis_results_job_id (job_id),
    KEY fk_analysis_results_document_id (document_id),
    INDEX idx_analysis_results_analysis_type (analysis_type),
    INDEX idx_analysis_results_created_at (created_at DESC),
    CONSTRAINT fk_analysis_results_job FOREIGN KEY (job_id) 
        REFERENCES analysis_jobs(job_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_analysis_results_document FOREIGN KEY (document_id) 
        REFERENCES documents(document_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_confidence_score CHECK (confidence_score IS NULL OR (confidence_score >= 0 AND confidence_score <= 1.0)),
    CONSTRAINT chk_tokens_used CHECK (tokens_used IS NULL OR tokens_used > 0),
    CONSTRAINT chk_cost CHECK (cost IS NULL OR cost > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- 테이블 생성 완료
-- ============================================
-- 주석: JPA의 ddl-auto: update를 사용하면 이 스크립트는 선택사항입니다.
-- 명시적인 테이블 정의를 원할 경우에만 사용하세요.
