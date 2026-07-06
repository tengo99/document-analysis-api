# Swagger/OpenAPI 통합 완료

## Swagger UI 접근

애플리케이션을 실행한 후 다음 URL에서 Swagger UI를 확인할 수 있습니다:

- 🔍 **Swagger UI**: http://localhost:8080/swagger-ui.html
- 📋 **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- 📄 **OpenAPI YAML**: http://localhost:8080/v3/api-docs.yaml

---

## API 정보

| 항목 | 값 |
|------|-----|
| **제목** | AI Document Analysis API |
| **버전** | 1.0.0 |
| **설명** | OpenAI를 활용한 AI 문서 분석 백엔드 API |
| **연락처** | support@document-analysis.com |
| **라이선스** | Apache 2.0 |

---

## 서버 설정

### 로컬 개발
- `http://localhost:8080` - 기본 서버
- `http://localhost:8080/api` - API 경로 포함

### 향후 배포 예정
- `https://api.staging.document-analysis.com` - 스테이징
- `https://api.document-analysis.com` - 프로덕션

---

## 기능 (Planned)

### 사용자 관리
- 회원가입
- 로그인
- 프로필 관리

### 문서 관리
- 문서 업로드
- 문서 다운로드
- 문서 목록 조회

### AI 분석
- OpenAI API 활용
- 문서 요약 (SUMMARY)
- 정보 추출 (EXTRACTION)
- 문서 분류 (CLASSIFICATION)

### 분석 결과
- 결과 저장
- 결과 조회
- 히스토리 관리

---

## Swagger UI 사용 방법

1. **Swagger UI 열기**
   ```
   http://localhost:8080/swagger-ui.html
   ```

2. **API 탐색**
   - 왼쪽 메뉴에서 엔드포인트 확인
   - 각 엔드포인트 클릭하면 상세 정보 표시

3. **API 테스트**
   - "Try it out" 버튼 클릭
   - 파라미터 입력
   - "Execute" 버튼으로 테스트 실행
   - 응답 결과 확인

4. **OpenAPI 스펙 다운로드**
   ```
   http://localhost:8080/v3/api-docs
   http://localhost:8080/v3/api-docs.yaml
   ```

---

## Springdoc OpenAPI 버전

- **springdoc-openapi-starter-webmvc-ui**: 2.4.0
- **호환 버전**: Spring Boot 3.5.16
- **OpenAPI 버전**: 3.0.1

---

## 설정 파일

### application.yml에서 SpringDoc 설정

```yaml
springdoc:
  swagger-ui:
    path: /swagger-ui.html              # Swagger UI 경로
    tags-sorter: alpha                  # 태그 알파벳순 정렬
    operations-sorter: method           # 작업 메서드순 정렬
    display-request-duration: true      # 요청 시간 표시
  
  api-docs:
    path: /v3/api-docs                  # OpenAPI JSON 경로
  
  show-actuator: true                   # Actuator 엔드포인트 표시
  show-login-endpoint: true             # 로그인 엔드포인트 표시
```

---

## 애너테이션으로 API 문서화 (예시)

### 컨트롤러 클래스
```java
@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "사용자 관리 API")
public class UserController {
    
    @GetMapping("/{id}")
    @Operation(summary = "사용자 조회", description = "ID로 사용자 정보 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiResponse(responseCode = "404", description = "사용자 없음")
    public ResponseEntity<UserResponse> getUser(
        @Parameter(description = "사용자 ID") @PathVariable Long id) {
        // ...
    }
}
```

### 주요 애너테이션

| 애너테이션 | 설명 |
|----------|------|
| `@Tag` | 엔드포인트 그룹화 (컨트롤러 레벨) |
| `@Operation` | API 작업 설명 |
| `@ApiResponse` | HTTP 응답 설명 |
| `@Parameter` | 파라미터 설명 |
| `@RequestBody` | 요청 바디 설명 |
| `@Schema` | DTO 필드 설명 |

---

## 다음 단계

1. **DTO 생성** - API 요청/응답 모델 작성
2. **컨트롤러 구현** - REST 엔드포인트 개발
3. **API 주석 추가** - @Operation, @ApiResponse 등으로 문서화
4. **테스트** - Swagger UI에서 API 테스트

---

## 참고

- [OpenAPI Specification](https://spec.openapis.org/oas/v3.0.1)
- [Springdoc OpenAPI Documentation](https://springdoc.org/)
- [Swagger UI Documentation](https://swagger.io/tools/swagger-ui/)

---

**작성일**: 2026년 7월  
**상태**: Swagger/OpenAPI 통합 완료
