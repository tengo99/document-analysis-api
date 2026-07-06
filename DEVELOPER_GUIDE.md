# Developer Quick Start Guide

## Project Structure Overview

```
src/main/java/com/longvaca/document_analysis_api/
├── global/                          # Cross-cutting concerns
│   ├── config/                      # Spring configurations
│   │   └── [WebConfig, SecurityConfig, OpenAIConfig, etc.]
│   ├── exception/                   # Exception handling
│   │   └── [GlobalExceptionHandler, CustomExceptions, etc.]
│   └── response/                    # Common response structures
│       └── [ApiResponse, ErrorResponse, PaginationDto, etc.]
│
├── auth/                            # Authentication Module
│   ├── controller/                  # REST endpoints
│   ├── service/                     # Business logic
│   ├── repository/                  # Data access
│   ├── dto/                         # Request/Response DTOs
│   └── entity/                      # JPA entities
│
├── user/                            # User Management Module
│   ├── controller/                  # User endpoints
│   ├── service/                     # User operations
│   ├── repository/                  # User data access
│   ├── dto/                         # User DTOs
│   └── entity/                      # User entity
│
├── document/                        # Document Management Module
│   ├── controller/                  # Document endpoints
│   ├── service/                     # Document operations
│   ├── repository/                  # Document data access
│   ├── dto/                         # Document DTOs
│   └── entity/                      # Document entity
│
├── analysis/                        # Analysis Results Module
│   ├── controller/                  # Analysis endpoints
│   ├── service/                     # Analysis operations
│   ├── repository/                  # Analysis data access
│   ├── dto/                         # Analysis DTOs
│   └── entity/                      # Analysis entity
│
├── ai/                              # AI Integration Module
│   ├── service/                     # OpenAI service
│   ├── dto/                         # AI-related DTOs
│   └── exception/                   # AI exceptions
│
└── storage/                         # Storage Module
    ├── service/                     # Storage service
    └── config/                      # Storage configuration
```

## Class Naming Conventions

| Layer | Naming Pattern | Example |
|-------|---|---|
| Entity | `{Entity}` | `User`, `Document`, `AnalysisResult` |
| Repository | `{Entity}Repository` | `UserRepository`, `DocumentRepository` |
| Service | `{Entity}Service` | `UserService`, `DocumentService` |
| Controller | `{Entity}Controller` | `UserController`, `DocumentController` |
| DTO | `{Entity}{Purpose}Dto` or `{Entity}Response` | `UserLoginDto`, `UserResponse`, `DocumentUploadResponse` |
| Exception | `{Issue}Exception` | `ResourceNotFoundException`, `UnauthorizedException` |
| Configuration | `{Feature}Config` | `SecurityConfig`, `OpenAIConfig` |

## Key Files to Know

| File | Purpose |
|------|---------|
| `DocumentAnalysisApiApplication.java` | Spring Boot entry point |
| `ARCHITECTURE.md` | Full architecture documentation |
| `DEVELOPER_GUIDE.md` | This file |
| `build.gradle` | Dependencies and build configuration |
| `application.properties` | Application configuration |

## Development Workflow

### 1. Creating a New Feature

Example: Creating a new User endpoint

**Step 1**: Create Entity in `user/entity/`
```java
@Entity
@Table(name = "users")
public class User {
    // Fields and methods
}
```

**Step 2**: Create Repository in `user/repository/`
```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
```

**Step 3**: Create DTO in `user/dto/`
```java
@Data
public class UserResponse {
    private Long id;
    private String email;
    // Other fields
}
```

**Step 4**: Create Service in `user/service/`
```java
@Service
public class UserService {
    private final UserRepository userRepository;
    // Business logic methods
}
```

**Step 5**: Create Controller in `user/controller/`
```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    // Endpoints
}
```

### 2. Building the Project

```bash
# Clean build without tests
./gradlew clean build -x test

# Build with tests
./gradlew clean build

# Run application
./gradlew bootRun
```

### 3. Testing Locally

```bash
# Run all tests
./gradlew test

# Run specific test
./gradlew test --tests UserServiceTest
```

## Configuration Files

### application.properties (Root Configuration)

```properties
# Basic settings
spring.application.name=document-analysis-api
server.port=8080

# Database settings (to be configured)
# spring.datasource.url=jdbc:mysql://localhost:3306/document_analysis
# spring.datasource.username=root
# spring.datasource.password=

# Redis settings (to be configured)
# spring.redis.host=localhost
# spring.redis.port=6379

# OpenAI API (to be configured)
# openai.api.key=
# openai.api.model=gpt-4

# JWT settings (to be configured)
# jwt.secret=
# jwt.expiration=86400000
```

## Technology Stack Details

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 21 | Language |
| Spring Boot | 3.5.16 | Framework |
| Spring Security | Latest | Authentication/Authorization |
| Spring Data JPA | Latest | ORM |
| Spring Data Redis | Latest | Caching |
| MySQL | 8.0+ | Database |
| Redis | 7.0+ | Cache Store |
| Gradle | Latest | Build Tool |
| Lombok | Latest | Reduce Boilerplate |
| SLF4J | Latest | Logging |

## Common Annotations

| Annotation | Purpose |
|-----------|---------|
| `@SpringBootApplication` | Marks entry point |
| `@RestController` | REST controller |
| `@Service` | Service component |
| `@Repository` | Data access component |
| `@Entity` | JPA entity |
| `@Autowired` | Dependency injection |
| `@Configuration` | Configuration class |
| `@Bean` | Define beans |
| `@Data` | Lombok: generate getters/setters/toString |
| `@RequestMapping` | Map HTTP requests |
| `@GetMapping` / `@PostMapping` | HTTP method shortcuts |
| `@PathVariable` | Extract from URL path |
| `@RequestBody` | Request body binding |
| `@ResponseStatus` | HTTP response status |
| `@ExceptionHandler` | Handle exceptions |
| `@ControllerAdvice` | Global advice |

## Response Format (Planned)

### Success Response
```json
{
    "statusCode": 200,
    "message": "Success",
    "data": {
        // Response data
    },
    "timestamp": "2026-07-06T10:30:00Z"
}
```

### Error Response
```json
{
    "statusCode": 400,
    "message": "Bad Request",
    "error": "Invalid input",
    "timestamp": "2026-07-06T10:30:00Z"
}
```

## Environment Setup

### Prerequisites
- Java 21 JDK
- MySQL 8.0+
- Redis 7.0+
- Docker & Docker Compose (optional)

### Local Development Setup

1. Clone repository
2. Configure `application-dev.properties` with local database credentials
3. Run `./gradlew bootRun`
4. API available at `http://localhost:8080`

### Docker Deployment

```bash
# Build Docker image
./gradlew bootBuildImage

# Run with Docker Compose
docker-compose up
```

## Important Notes

⚠️ **For Future Implementation**:
- JWT authentication is planned but NOT yet implemented
- Database configuration is minimal - configure connection details when ready
- OpenAI API key management needs security consideration
- Input validation and error handling framework is ready but handlers need implementation
- Async processing and job scheduling to be implemented

## Useful Links

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Guide](https://spring.io/guides/gs/securing-web/)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Project Architecture](./ARCHITECTURE.md)

---

**Last Updated**: July 2026  
**Status**: Initial Skeleton Setup Complete
