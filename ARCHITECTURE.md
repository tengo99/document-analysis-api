# Document Analysis API - Architecture Guide

## Project Overview

**AI Document Analysis API** is a Spring Boot backend service that leverages AI (OpenAI) to automatically analyze, extract insights, and generate summaries from various document types. The system provides a secure, scalable platform for document management and AI-powered analysis.

## Main Features

- **User Management**: Secure user registration, authentication, and profile management
- **Document Upload & Storage**: Support for multiple document formats (PDF, DOCX, TXT, etc.)
- **AI-Powered Analysis**: Integration with OpenAI API for intelligent document analysis
- **Result Management**: Persistent storage and retrieval of analysis results
- **Authentication & Authorization**: JWT-based security with role-based access control
- **Caching**: Redis integration for performance optimization
- **Scalability**: Docker-ready containerization via Docker Compose

## Technology Stack

- **Java 21**: Latest LTS version with modern language features
- **Spring Boot 3.5.16**: Latest GA version with minimal config approach
- **Spring Security**: Authentication and authorization framework
- **Spring Data JPA**: ORM and database abstraction
- **Spring Data Redis**: Caching and session management
- **MySQL**: Primary relational database
- **Redis**: In-memory cache and session store
- **Gradle**: Dependency management and build automation
- **Lombok**: Reduce boilerplate code
- **OpenAI API**: External AI integration
- **Docker & Docker Compose**: Containerization and orchestration

## Planned Architecture

### 1. **Package Structure**

```
com.longvaca.document_analysis_api
├── global/                    # Cross-cutting concerns
│   ├── config/               # Spring configurations
│   ├── exception/            # Custom exceptions & error handling
│   └── response/             # Common DTOs & response wrappers
├── auth/                     # Authentication & Authorization
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── dto/
│   └── entity/
├── user/                     # User Management Module
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── dto/
│   └── entity/
├── document/                 # Document Management Module
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── dto/
│   └── entity/
├── analysis/                 # Analysis Results Module
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── dto/
│   └── entity/
├── ai/                       # AI Integration Module
│   ├── service/
│   ├── client/
│   ├── dto/
│   └── exception/
└── storage/                  # File Storage Module
    ├── service/
    ├── config/
    └── exception/
```

### 2. **Layered Architecture**

```
┌─────────────────────────────────────┐
│      REST API Controllers           │ ← HTTP Requests
├─────────────────────────────────────┤
│      Service Layer (Business Logic) │ ← Core Logic
├─────────────────────────────────────┤
│   Repository Layer (Data Access)    │ ← Database
├─────────────────────────────────────┤
│    Entities & Domain Models         │ ← JPA
└─────────────────────────────────────┘

External Services:
├── OpenAI API (Analysis)
├── AWS S3 / Cloud Storage (File Storage)
└── Redis Cache (Performance)
```

### 3. **Core Modules**

#### **Global Module** (`global/`)
- **config/** - Spring Bean configurations, Security config, OpenAI client setup
- **exception/** - Custom exceptions (ResourceNotFoundException, UnauthorizedException, etc.)
- **response/** - API response wrapper, error response DTO, pagination support

#### **Auth Module** (`auth/`)
- Login/Registration endpoints
- JWT token generation and validation (planned)
- OAuth2 integration (future enhancement)
- Role-based access control

#### **User Module** (`user/`)
- User entity (username, email, profile info, roles)
- User repository for database operations
- User service for CRUD operations
- User controller with REST endpoints

#### **Document Module** (`document/`)
- Document entity (title, path, upload date, file metadata)
- Document repository
- Document service for file operations
- Document controller for upload/download/listing

#### **Analysis Module** (`analysis/`)
- Analysis result entity (document id, analysis type, result data, timestamp)
- Analysis repository
- Analysis service for result management
- Analysis controller for retrieval and querying

#### **AI Module** (`ai/`)
- OpenAI API client wrapper
- Analysis orchestration service
- Strategy pattern for different analysis types
- Error handling for external API calls

#### **Storage Module** (`storage/`)
- File storage service abstraction
- Local file storage implementation
- Cloud storage adapter (future: S3, Azure Blob)
- Upload/download utilities

### 4. **Data Models (Planned)**

#### User Entity
```
- userId (PK)
- username (unique)
- email (unique)
- passwordHash
- firstName
- lastName
- roles (relationship to Role)
- createdAt
- updatedAt
```

#### Document Entity
```
- documentId (PK)
- userId (FK)
- fileName
- fileType
- fileSize
- uploadedAt
- storagePath
- status (PENDING, PROCESSING, COMPLETED, ERROR)
- createdAt
- updatedAt
```

#### Analysis Result Entity
```
- analysisId (PK)
- documentId (FK)
- analysisType (SUMMARY, EXTRACTION, CLASSIFICATION)
- result (JSON blob)
- status (PENDING, COMPLETED, ERROR)
- errorMessage
- processingTime
- createdAt
- completedAt
```

### 5. **Security Design**

- **Authentication**: JWT tokens with configurable expiration
- **Authorization**: Role-based access control (ADMIN, USER, VIEWER)
- **Encryption**: Password hashing with bcrypt
- **Validation**: Input validation and sanitization
- **CORS**: Configurable CORS policy for frontend integration

### 6. **API Endpoints (Planned)**

| Module | Method | Endpoint | Description |
|--------|--------|----------|----|
| auth | POST | `/api/auth/register` | User registration |
| auth | POST | `/api/auth/login` | User login |
| user | GET | `/api/users/{id}` | Get user profile |
| user | PUT | `/api/users/{id}` | Update user profile |
| document | POST | `/api/documents/upload` | Upload document |
| document | GET | `/api/documents` | List documents |
| document | GET | `/api/documents/{id}` | Get document |
| document | DELETE | `/api/documents/{id}` | Delete document |
| analysis | POST | `/api/analysis/{docId}` | Trigger analysis |
| analysis | GET | `/api/analysis/{id}` | Get analysis result |
| analysis | GET | `/api/analysis/document/{docId}` | Get all analysis for document |

### 7. **Configuration Management**

**Environment-specific properties** (`application.properties`, `application-dev.properties`, `application-prod.properties`):
- Database connection settings
- Redis configuration
- OpenAI API key and model selection
- JWT secret and expiration
- CORS allowed origins
- File storage paths
- Logging levels

### 8. **Error Handling Strategy**

Centralized exception handling via `@ControllerAdvice`:
- `GlobalExceptionHandler` - Maps exceptions to appropriate HTTP responses
- Custom exceptions with meaningful error codes
- Structured error response format with timestamp, code, message

### 9. **Performance Optimization**

- **Caching**: Redis for frequently accessed data (user profiles, analysis results)
- **Pagination**: Efficient document and analysis result pagination
- **Indexing**: Database indexes on frequently queried fields
- **Async Processing**: Asynchronous analysis job processing (future)

### 10. **Database Schema (Planned)**

```sql
-- Users table
CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Documents table
CREATE TABLE documents (
    document_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(50),
    file_size BIGINT,
    storage_path VARCHAR(500),
    status VARCHAR(50) DEFAULT 'PENDING',
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Analysis Results table
CREATE TABLE analysis_results (
    analysis_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    document_id BIGINT NOT NULL,
    analysis_type VARCHAR(50),
    result JSON,
    status VARCHAR(50) DEFAULT 'PENDING',
    error_message TEXT,
    processing_time_ms BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    FOREIGN KEY (document_id) REFERENCES documents(document_id)
);

-- Roles table
CREATE TABLE roles (
    role_id INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) UNIQUE NOT NULL
);

-- User Roles join table
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (role_id) REFERENCES roles(role_id)
);
```

### 11. **Development Workflow**

1. **Feature Branch**: Create feature branch from `main`
2. **Development**: Implement feature with TDD principles
3. **Testing**: Unit and integration tests
4. **Code Review**: Peer review and approval
5. **Merge**: Merge to `main` and deploy

### 12. **Deployment Strategy**

- **Docker**: Containerized application via `Dockerfile`
- **Docker Compose**: Multi-container orchestration (app + MySQL + Redis)
- **Environments**: Dev, Staging, Production configurations
- **CI/CD**: Automated testing and deployment pipeline

## Next Steps

1. Implement authentication module with JWT
2. Create user management endpoints
3. Set up database schemas and migrations
4. Implement file upload and storage services
5. Integrate OpenAI API client
6. Create analysis orchestration service
7. Add comprehensive error handling
8. Build API documentation (Swagger/SpringDoc)
9. Implement caching strategy
10. Add unit and integration tests

---

**Last Updated**: July 2026  
**Java Version**: 21  
**Spring Boot Version**: 3.5.16
