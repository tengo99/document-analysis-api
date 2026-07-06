# Entity Relationship Diagram (ERD)

## 개요

Document Analysis API의 초기 도메인 모델을 설계한 문서입니다. MySQL을 기반으로 한 4개의 핵심 엔티티와 그들 간의 관계를 정의합니다.

---

## 1. 도메인 모델 아키텍처

```
┌───────────────┐
│     User      │
└───────┬───────┘
        │ 1:N
        │
        ├─────────────────────┬──────────────────────┐
        │                     │                      │
        ▼                     ▼                      ▼
   ┌─────────────┐    ┌──────────────┐    ┌────────────────┐
   │  Document   │    │AnalysisJob   │    │AnalysisResult  │
   └─────────────┘    └──────────────┘    └────────────────┘
        │ 1:N              │ 1:N                  │ 1:N
        │                  │                      │
        └──────────────────┼──────────────────────┘
                           │
                      N:1 관계 정의

```

### ERD (Entity-Relationship)
```
USER (1) ──────────── (N) DOCUMENT
 │                          │
 │                          │
 └─── (1) ───────────── (N) ANALYSIS_JOB ───── (N) ANALYSIS_RESULT
      │                                              │
      └────────────────── (1) ──────────────────────┘
```

---

## 2. 엔티티 상세 설계

### 2.1 User 테이블

**목적**: 시스템 사용자 정보 관리

| 컬럼명 | 데이터 타입 | 제약 조건 | 설명 |
|--------|-----------|---------|------|
| `user_id` | BIGINT | PK, AUTO_INCREMENT | 사용자 고유 ID |
| `username` | VARCHAR(50) | UNIQUE, NOT NULL | 로그인 사용자명 |
| `email` | VARCHAR(100) | UNIQUE, NOT NULL | 이메일 주소 |
| `password_hash` | VARCHAR(255) | NOT NULL | bcrypt 암호화된 비밀번호 |
| `first_name` | VARCHAR(50) | NULL | 사용자 이름 |
| `last_name` | VARCHAR(50) | NULL | 사용자 성 |
| `status` | ENUM('ACTIVE','INACTIVE','SUSPENDED') | DEFAULT 'ACTIVE' | 사용자 상태 |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 계정 생성일 |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE | 마지막 수정일 |
| `last_login_at` | TIMESTAMP | NULL | 마지막 로그인 시간 |

**DDL**:
```sql
CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP NULL,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 2.2 Document 테이블

**목적**: 업로드된 문서의 메타데이터 관리

| 컬럼명 | 데이터 타입 | 제약 조건 | 설명 |
|--------|-----------|---------|------|
| `document_id` | BIGINT | PK, AUTO_INCREMENT | 문서 고유 ID |
| `user_id` | BIGINT | FK(users.user_id), NOT NULL | 문서 소유자 |
| `file_name` | VARCHAR(255) | NOT NULL | 원본 파일명 |
| `file_type` | VARCHAR(50) | NOT NULL | 파일 확장자 (pdf, docx, txt 등) |
| `file_size` | BIGINT | NOT NULL | 파일 크기 (바이트) |
| `storage_path` | VARCHAR(500) | NOT NULL | 저장소 경로 (로컬/S3 경로) |
| `storage_provider` | ENUM('LOCAL','S3') | DEFAULT 'LOCAL' | 저장소 타입 |
| `status` | ENUM('UPLOADED','DELETED') | DEFAULT 'UPLOADED' | 문서 생명 주기 상태 |
| `description` | TEXT | NULL | 문서 설명 |
| `uploaded_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 업로드 일시 |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 레코드 생성일 |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE | 마지막 수정일 |

**DDL**:
```sql
CREATE TABLE documents (
    document_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    storage_provider ENUM('LOCAL', 'S3') DEFAULT 'LOCAL',
    status ENUM('UPLOADED', 'DELETED') DEFAULT 'UPLOADED',
    description TEXT,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY fk_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_storage_provider (storage_provider),
    INDEX idx_user_id_status (user_id, status),
    CONSTRAINT fk_documents_user FOREIGN KEY (user_id) 
        REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 2.3 AnalysisJob 테이블

**목적**: AI 분석 작업의 수명 주기 추적 및 상태 관리

| 컬럼명 | 데이터 타입 | 제약 조건 | 설명 |
|--------|-----------|---------|------|
| `job_id` | BIGINT | PK, AUTO_INCREMENT | 작업 고유 ID |
| `document_id` | BIGINT | FK(documents.document_id), NOT NULL | 분석할 문서 |
| `user_id` | BIGINT | FK(users.user_id), NOT NULL | 작업 요청자 |
| `analysis_type` | ENUM('SUMMARY','EXTRACTION','CLASSIFICATION','CUSTOM') | NOT NULL | 분석 유형 |
| `status` | ENUM('PENDING','PROCESSING','COMPLETED','FAILED') | DEFAULT 'PENDING' | 작업 상태 |
| `priority` | INT | DEFAULT 5 | 우선순위 (1=최고, 10=최저) |
| `progress` | INT | DEFAULT 0 | 진행률 (0-100) |
| `requested_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 요청 일시 |
| `started_at` | TIMESTAMP | NULL | 처리 시작 일시 |
| `completed_at` | TIMESTAMP | NULL | 처리 완료 일시 |
| `error_message` | TEXT | NULL | 오류 메시지 |
| `processing_time_ms` | BIGINT | NULL | 처리 시간 (밀리초) |
| `retry_count` | INT | DEFAULT 0 | 재시도 횟수 |
| `max_retries` | INT | DEFAULT 3 | 최대 재시도 횟수 |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 레코드 생성일 |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE | 마지막 수정일 |

**DDL**:
```sql
CREATE TABLE analysis_jobs (
    job_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    document_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    analysis_type ENUM('SUMMARY', 'EXTRACTION', 'CLASSIFICATION', 'CUSTOM') NOT NULL,
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED') DEFAULT 'PENDING',
    priority INT DEFAULT 5,
    progress INT DEFAULT 0,
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    error_message TEXT,
    processing_time_ms BIGINT NULL,
    retry_count INT DEFAULT 0,
    max_retries INT DEFAULT 3,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY fk_document_id (document_id),
    KEY fk_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_status_priority (status, priority),
    INDEX idx_user_job_status (user_id, status),
    CONSTRAINT fk_analysis_jobs_document FOREIGN KEY (document_id) 
        REFERENCES documents(document_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_analysis_jobs_user FOREIGN KEY (user_id) 
        REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 2.4 AnalysisResult 테이블

**목적**: AI 분석 결과 저장 및 조회

| 컬럼명 | 데이터 타입 | 제약 조건 | 설명 |
|--------|-----------|---------|------|
| `result_id` | BIGINT | PK, AUTO_INCREMENT | 결과 고유 ID |
| `job_id` | BIGINT | FK(analysis_jobs.job_id), NOT NULL, UNIQUE | 분석 작업 ID |
| `document_id` | BIGINT | FK(documents.document_id), NOT NULL | 원본 문서 |
| `analysis_type` | ENUM('SUMMARY','EXTRACTION','CLASSIFICATION','CUSTOM') | NOT NULL | 분석 유형 |
| `result_data` | JSON | NOT NULL | 분석 결과 (JSON 형식) |
| `confidence_score` | FLOAT | NULL | 신뢰도 점수 (0.0-1.0) |
| `tokens_used` | INT | NULL | 사용된 토큰 수 |
| `processing_time_ms` | BIGINT | NULL | 실제 처리 시간 |
| `model_used` | VARCHAR(100) | NULL | 사용된 AI 모델명 |
| `cost` | DECIMAL(10, 4) | NULL | 사용 비용 (USD) |
| `status` | ENUM('SUCCESS','PARTIAL','FAILED') | DEFAULT 'SUCCESS' | 결과 상태 |
| `notes` | TEXT | NULL | 추가 메모 |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 생성일시 |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE | 마지막 수정일 |

**DDL**:
```sql
CREATE TABLE analysis_results (
    result_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_id BIGINT NOT NULL UNIQUE,
    document_id BIGINT NOT NULL,
    analysis_type ENUM('SUMMARY', 'EXTRACTION', 'CLASSIFICATION', 'CUSTOM') NOT NULL,
    result_data JSON NOT NULL,
    confidence_score FLOAT,
    tokens_used INT,
    processing_time_ms BIGINT,
    model_used VARCHAR(100),
    cost DECIMAL(10, 4),
    status ENUM('SUCCESS', 'PARTIAL', 'FAILED') DEFAULT 'SUCCESS',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY fk_job_id (job_id),
    KEY fk_document_id (document_id),
    INDEX idx_analysis_type (analysis_type),
    INDEX idx_created_at (created_at),
    CONSTRAINT fk_analysis_results_job FOREIGN KEY (job_id) 
        REFERENCES analysis_jobs(job_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_analysis_results_document FOREIGN KEY (document_id) 
        REFERENCES documents(document_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

## 3. 테이블 분리 설계 이유

### 3.1 왜 AnalysisJob과 AnalysisResult를 분리했는가?

**1비정규화(Denormalization) 방지**
- Analysis 작업의 생명 주기와 최종 결과는 서로 다른 관심사
- 작업 상태 추적과 결과 저장은 별개의 프로세스

**2비동기 작업 처리 지원**
- AnalysisJob: 큐 시스템, 재시도 로직, 작업 스케줄링 관리
- AnalysisResult: 최종 결과만 저장 (작업 완료 후 기록)

**3성능 최적화**
- Job 테이블은 자주 업데이트 (상태, 진행률, 타임스탬프)
- Result 테이블은 주로 조회 전용 (한 번 기록된 후 변경 없음)
- 각각 다른 인덱싱 전략 적용 가능

**4확장성**
- 향후 여러 결과 데이터를 저장할 수 있도록 설계 가능
  (예: 중간 검사점, 여러 버전의 분석 결과)

### 3.2 왜 Document를 별도 테이블로 분리했는가?

**1문서 생명 주기 vs 분석 진행 상태**
- **Document 상태** (UPLOADED, DELETED): 문서 자체의 존재 여부만 추적
- **AnalysisJob 상태** (PENDING, PROCESSING, COMPLETED, FAILED): AI 분석 작업의 진행 상황 추적
- 동일 문서 → 여러 분석 작업 동시 진행 가능 (각각 다른 상태)
- 예시:
  ```
  Document status: UPLOADED (저장됨)
  ├─ AnalysisJob 1 (SUMMARY): PROCESSING
  ├─ AnalysisJob 2 (EXTRACTION): COMPLETED
  └─ AnalysisJob 3 (CLASSIFICATION): FAILED
  ```

**2저장소 유연성**
- `storage_provider` 필드로 저장소 종류 구분 (LOCAL, S3)
- 로컬 저장소에서 시작 후 AWS S3로 마이그레이션 가능
- `storage_path`는 해당 저장소에 맞는 경로 형식 포함
  - LOCAL: `/uploads/2026/documents/doc_123.pdf`
  - S3: `s3://bucket-name/documents/doc_123.pdf`

**3다중 사용자 접근**
- 문서 공유 기능 추가 시 변경 최소화
- 접근 제어 정책 적용 용이

### 3.3 왜 User를 별도로 분리했는가?

**1인증/인가 표준화**
- 사용자 정보는 보안상 중요
- 암호화, 해싱 표준화 필요

**2감시(Audit) 추적**
- 모든 작업의 요청자 기록
- 누가 언제 무엇을 했는지 추적 가능

**3향후 확장성**
- 사용자 역할(Role), 팀(Team) 기능 추가 편함
- 소셜 로그인, OAuth 통합 용이

---

## 4. 상태 열거형(Enum) 정의

### 4.1 User Status
```
ACTIVE      : 정상 활동 중인 사용자
INACTIVE    : 계정 비활성화 (자발적)
SUSPENDED   : 계정 일시 정지 (관리자)
```

### 4.2 Document Status
```
UPLOADED    : 문서가 저장소에 업로드됨
DELETED     : 문서가 삭제됨 (소프트 딜리트)
```

**주의**: Document 상태는 문서의 생명 주기만 표현합니다.
분석 진행 상황은 AnalysisJob 상태로 관리됩니다.

### 4.3 AnalysisJob Status
```
PENDING     : 작업 요청됨, 처리 대기 중
PROCESSING  : OpenAI API 호출 중 또는 AI 분석 진행 중
COMPLETED   : 분석 완료 (성공, AnalysisResult 생성)
FAILED      : 분석 실패 (오류 메시지는 error_message 필드에 기록)
```

### 4.4 AnalysisJob Analysis Type
```
SUMMARY         : 문서 요약
EXTRACTION      : 주요 정보 추출 (예: 이름, 날짜, 금액)
CLASSIFICATION  : 문서 분류 (예: 카테고리, 주제)
CUSTOM          : 사용자 정의 분석
```

### 4.5 AnalysisResult Status
```
SUCCESS     : 분석 성공
PARTIAL     : 부분 성공 (일부 오류 있음)
FAILED      : 완전 실패
```

---

## 5. 관계 정의

### 5.1 User → Document (1:N)
- 한 사용자는 여러 문서 업로드 가능
- ON DELETE CASCADE: 사용자 삭제 시 해당 문서도 삭제

### 5.2 User → AnalysisJob (1:N)
- 한 사용자는 여러 분석 작업 요청 가능
- 작업 출처 추적 가능

### 5.3 Document → AnalysisJob (1:N)
- 한 문서는 여러 분석 작업 생성 가능
- 예: 동일 문서에 대해 SUMMARY, EXTRACTION 분석 동시 진행

### 5.4 AnalysisJob → AnalysisResult (1:1)
- 한 작업 = 한 결과
- UNIQUE 제약조건으로 1:1 관계 강제

---

## 6. 인덱싱 전략

### 필수 인덱스
```
users:
  - PRIMARY KEY: user_id
  - UNIQUE: username, email
  - INDEX: status (활성 사용자 조회)

documents:
  - PRIMARY KEY: document_id
  - FOREIGN KEY: user_id
  - INDEX: status (삭제되지 않은 문서 조회)
  - INDEX: storage_provider (저장소별 문서 조회)
  - COMPOSITE: (user_id, status) - 사용자의 문서 조회
  - COMPOSITE: (storage_provider, uploaded_at) - 저장소별 최신 문서 조회

analysis_jobs:
  - PRIMARY KEY: job_id
  - FOREIGN KEY: document_id, user_id
  - INDEX: status (작업 상태 조회)
  - COMPOSITE: (status, priority) - 처리 대기 중인 작업 큐 필터링
  - COMPOSITE: (user_id, status) - 사용자의 작업 상태별 조회
  - COMPOSITE: (user_id, created_at DESC) - 사용자의 최신 작업 조회

analysis_results:
  - PRIMARY KEY: result_id
  - FOREIGN KEY: job_id, document_id
  - UNIQUE: job_id (1:1 관계)
  - INDEX: analysis_type (분석 유형별 조회)
  - INDEX: created_at (최신 결과 조회)
```

---

## 7. 마이그레이션 및 확장 계획

### Phase 1 (현재)
- 기본 테이블 4개 생성
- 기본 관계 정의
- 필수 인덱스만 생성

### Phase 2 (향후)
추가할 테이블:
```
analysis_configurations
  - 사용자 정의 분석 설정 저장
  - 분석 파라미터 버전 관리

audit_logs
  - 모든 사용자 행동 기록
  - 보안/컴플라이언스 추적

api_usage
  - OpenAI API 호출 기록
  - 비용 및 사용량 추적

file_chunks
  - 대용량 파일 청킹 저장
  - RAG(Retrieval-Augmented Generation) 지원
```

---

## 8. 데이터 타입 선택 근거

| 필드 | 타입 | 근거 |
|-----|-----|------|
| ID 필드들 | BIGINT | 확장성 (최대 약 900경 개 레코드) |
| 텍스트 필드 | VARCHAR | 고정 길이로 성능 최적화 |
| 설명/메모 | TEXT | 가변 길이 텍스트 |
| 상태 필드 | ENUM | 메모리 효율적, 성능 우수 |
| 결과 | JSON | 유연한 데이터 구조 (문석 유형별로 다른 결과) |
| 신뢰도 | FLOAT | 0.0-1.0 실수값 |
| 비용 | DECIMAL(10,4) | 금융 데이터 정확성 |
| 타임스탬프 | TIMESTAMP | 자동 업데이트, UTC 기준 |

---

## 9. 샘플 쿼리

### 특정 사용자의 최신 분석 결과 조회
```sql
SELECT 
    ar.result_id,
    ar.analysis_type,
    ar.result_data,
    d.file_name,
    ar.created_at
FROM analysis_results ar
JOIN analysis_jobs aj ON ar.job_id = aj.job_id
JOIN documents d ON ar.document_id = d.document_id
WHERE aj.user_id = ? 
ORDER BY ar.created_at DESC
LIMIT 10;
```

### 처리 대기 중이거나 진행 중인 작업 목록
```sql
SELECT 
    job_id,
    document_id,
    analysis_type,
    progress,
    status,
    requested_at
FROM analysis_jobs
WHERE status IN ('PENDING', 'PROCESSING')
ORDER BY priority ASC, requested_at ASC;
```

### 사용자별 완료된 분석 결과 최신순 조회
```sql
SELECT 
    u.username,
    COUNT(*) as total_analyses,
    SUM(ar.cost) as total_cost,
    AVG(ar.processing_time_ms) as avg_processing_time
FROM analysis_results ar
JOIN analysis_jobs aj ON ar.job_id = aj.job_id
JOIN users u ON aj.user_id = u.user_id
WHERE ar.created_at >= DATE_SUB(NOW(), INTERVAL 1 MONTH)
GROUP BY u.user_id, u.username
ORDER BY total_cost DESC;
```

---

## 10. 주요 설계 결정 사항

| 결정 사항 | 선택 | 이유 |
|---------|------|------|
| 데이터베이스 | MySQL 8.0+ | 안정성, ENUM/JSON 지원, 생태계 |
| 엔진 | InnoDB | 트랜잭션, 외래키 제약조건 지원 |
| 문자집합 | utf8mb4 | 이모지, 다언어 지원 |
| PK 자료형 | BIGINT AUTO_INCREMENT | 대규모 확장성 |
| Document 삭제 | Soft Delete (상태 플래그) | 문서 데이터 물리 삭제 방지, 분석 이력 보존 |
| 저장소 확장성 | storage_provider 필드 | 향후 LOCAL → S3 마이그레이션 용이 |
| 파티셔닝 | 미사용 (향후) | 현재는 필요 없음, 필요시 created_at으로 파티셔닝 |
| 감시(Audit) | created_at, updated_at | 기본 감시, 향후 전용 audit_logs 테이블 추가 |

---

## 도움말

- 모든 타임스탬프는 **UTC 기준**
- 모든 파일 크기는 **바이트 단위**
- 모든 시간 측정은 **밀리초 단위**
- JSON 데이터는 **애플리케이션에서 직렬화/역직렬화**
- **Cascade Delete** 사용: 부모 삭제 시 자식 자동 삭제

---

**작성일**: 2026년 7월  
**버전**: 1.0 (초기 설계)  
**상태**: 검토 대기
