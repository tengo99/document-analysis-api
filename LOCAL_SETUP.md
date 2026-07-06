# 로컬 개발 환경 설정 가이드

## Docker Compose를 이용한 빠른 시작

### 1. 사전 요구사항

- Docker 20.10 이상
- Docker Compose 2.0 이상
- Windows/Mac/Linux (선택사항 - Spring Boot만으로도 실행 가능)

### 2. Docker 서비스 시작

```bash
# 백그라운드에서 MySQL과 Redis 시작
docker-compose up -d

# 또는 포그라운드 모드 (로그 확인 용이)
docker-compose up
```

### 3. 서비스 상태 확인

```bash
# 실행 중인 컨테이너 확인
docker-compose ps

# MySQL 헬스 확인
docker-compose exec mysql mysqladmin ping -u document_user -pdocument_password

# Redis 헬스 확인
docker-compose exec redis redis-cli ping
```

### 4. 데이터베이스 접속

#### MySQL 직접 접속
```bash
# MySQL CLI로 접속
mysql -h localhost -u document_user -p document_analysis
# 암호: document_password

# 또는 Docker를 통해 접속
docker-compose exec mysql mysql -u document_user -pdocument_password document_analysis
```

#### Redis 접속
```bash
# Redis CLI로 접속
redis-cli -h localhost

# 또는 Docker를 통해 접속
docker-compose exec redis redis-cli
```

### 5. Spring Boot 애플리케이션 실행

```bash
# Gradle을 사용한 실행
./gradlew bootRun

# 또는 IDE (IntelliJ IDEA, VS Code)에서 DocumentAnalysisApiApplication 실행
```

### 6. 애플리케이션 접근

- **API 기본 경로**: `http://localhost:8080/api`
- **Actuator**: `http://localhost:8080/api/actuator`
- **Actuator Health**: `http://localhost:8080/api/actuator/health`

---

## 환경 설정

### application.yml 주요 설정

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/document_analysis
    username: document_user
    password: document_password
  
  redis:
    host: localhost
    port: 6379
  
  jpa:
    hibernate:
      ddl-auto: update  # 자동 테이블 생성/수정
      
server:
  port: 8080
```

### 프로필별 설정 (선택사항)

```bash
# 로컬 개발
./gradlew bootRun --args='--spring.profiles.active=local'

# 프로덕션 (프로필 추가 시)
./gradlew bootRun --args='--spring.profiles.active=prod'
```

---

## 서비스 포트 정보

| 서비스 | 포트 | 설명 |
|--------|------|------|
| Spring Boot API | 8080 | REST API 서버 |
| MySQL | 3306 | 관계형 데이터베이스 |
| Redis | 6379 | 메모리 캐시 |

---

## 데이터베이스 정보

### MySQL

- **호스트**: localhost
- **포트**: 3306
- **데이터베이스**: document_analysis
- **사용자명**: document_user
- **암호**: document_password
- **루트 암호**: root_password

### 테이블

- `users` - 사용자 정보
- `documents` - 업로드된 문서
- `analysis_jobs` - 분석 작업
- `analysis_results` - 분석 결과

---

## Redis 설정

- **호스트**: localhost
- **포트**: 6379
- **최대 메모리**: 256MB
- **메모리 정책**: allkeys-lru (메모리 부족 시 가장 오래된 키 제거)

---

## Docker 명령어

### 컨테이너 관리

```bash
# 모든 서비스 시작
docker-compose up -d

# 모든 서비스 중지
docker-compose stop

# 모든 서비스 재실행
docker-compose restart

# 모든 서비스 제거 (데이터는 유지)
docker-compose down

# 모든 서비스 및 데이터 제거
docker-compose down -v

# 로그 확인
docker-compose logs -f

# 특정 서비스 로그만 확인
docker-compose logs -f mysql
docker-compose logs -f redis
```

### 데이터 초기화

```bash
# MySQL 데이터 볼륨 제거 (주의: 모든 데이터 삭제)
docker volume rm document-analysis-mysql_mysql-data

# Redis 데이터 볼륨 제거
docker volume rm document-analysis-mysql_redis-data
```

---

## 문제 해결

### MySQL 연결 실패

```
문제: "Access denied for user 'document_user'@'localhost'"
해결:
  1. docker-compose down -v
  2. docker-compose up -d
  3. 잠시 기다린 후 다시 시도
```

### Redis 연결 실패

```
문제: "Cannot get a resource from the pool."
해결:
  1. redis-cli ping으로 Redis 상태 확인
  2. docker-compose logs redis로 로그 확인
  3. docker-compose restart redis
```

### 포트 충돌

```
문제: "bind: address already in use"
해결:
  1. docker-compose.yml에서 포트 변경
  2. 또는 기존 프로세스 종료:
     - Windows: netstat -ano | findstr :3306
     - Linux/Mac: lsof -i :3306
```

### JPA 테이블 생성 안 됨

```
문제: "Table doesn't exist"
해결:
  1. application.yml의 ddl-auto를 'create' 또는 'update'로 설정
  2. Spring Boot 재시작
  3. 또는 docker/mysql/init.sql 스크립트 수동 실행:
     docker-compose exec mysql mysql -u root -proot_password < docker/mysql/init.sql
```

---

## 모니터링 및 로깅

### 로그 파일

```
logs/application.log  # 애플리케이션 로그 (자동 생성)
```

### SQL 로깅 활성화

application.yml에 이미 설정되어 있습니다:
```yaml
show-sql: true
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

### 메트릭 조회

```bash
# 애플리케이션 헬스 확인
curl http://localhost:8080/api/actuator/health

# 메트릭 확인
curl http://localhost:8080/api/actuator/metrics
```

---

## 개발 팁

### 1. 핫 리로드 활성화 (DevTools)

```bash
# Gradle 빌드 시 자동으로 포함됨
./gradlew bootRun

# IDE에서 "Build on Save" 옵션 활성화
```

### 2. SQL 쿼리 최적화

application.yml의 JPA 설정으로 생성된 SQL 확인:
```yaml
hibernate:
  format_sql: true  # SQL 포매팅
  use_sql_comments: true  # 쿼리 주석 추가
```

### 3. 데이터 초기화

```bash
# 모든 데이터 삭제 후 재시작
docker-compose down -v
docker-compose up -d
```

---

## 다음 단계

1. [ARCHITECTURE.md](../ARCHITECTURE.md) - 전체 아키텍처 문서
2. [DEVELOPER_GUIDE.md](../DEVELOPER_GUIDE.md) - 개발자 가이드
3. [docs/ERD.md](../docs/ERD.md) - 데이터베이스 설계

---

**작성일**: 2026년 7월  
**대상**: 로컬 개발 환경  
**상태**: 완성
