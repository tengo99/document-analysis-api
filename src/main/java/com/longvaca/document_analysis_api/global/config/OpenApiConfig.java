package com.longvaca.document_analysis_api.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger/OpenAPI 설정
 * springdoc-openapi를 사용하여 API 문서화를 자동 생성합니다.
 */
@Configuration
public class OpenApiConfig {

    /**
     * OpenAPI 설정 Bean
     * Swagger UI에 표시될 API 정보를 정의합니다.
     * 
     * @return OpenAPI 객체 (API 정보, 서버, 연락처 등 포함)
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(serverList());
    }

    /**
     * API 정보 설정
     * 
     * @return Info 객체 (제목, 설명, 버전, 연락처, 라이선스)
     */
    private Info apiInfo() {
        return new Info()
                .title("AI Document Analysis API")
                .description("OpenAI를 활용한 AI 문서 분석 백엔드 API\n\n" +
                        "## 주요 기능\n" +
                        "- 사용자 관리: 회원가입, 로그인, 프로필 관리\n" +
                        "- 문서 관리: 문서 업로드, 다운로드, 목록 조회\n" +
                        "- AI 분석: OpenAI API를 활용한 문서 요약, 정보 추출, 분류\n" +
                        "- 분석 결과: 분석 결과 저장, 조회, 히스토리 관리\n\n" +
                        "## 인증\n" +
                        "JWT 토큰 기반 인증 사용 (향후 구현 예정)")
                .version("1.0.0")
                .contact(contactInfo())
                .license(licenseInfo());
    }

    /**
     * API 연락처 정보
     * 
     * @return Contact 객체 (이름, 이메일, URL)
     */
    private Contact contactInfo() {
        return new Contact()
                .name("AI Document Analysis Team")
                .email("support@document-analysis.com")
                .url("https://github.com/longvaca/document-analysis-api");
    }

    /**
     * API 라이선스 정보
     * 
     * @return License 객체 (라이선스 이름, URL)
     */
    private License licenseInfo() {
        return new License()
                .name("Apache 2.0")
                .url("https://www.apache.org/licenses/LICENSE-2.0.html");
    }

    /**
     * 서버 목록 설정
     * 로컬 개발, 스테이징, 프로덕션 환경별 서버 설정
     * 
     * @return 서버 목록
     */
    private List<Server> serverList() {
        return List.of(
                new Server()
                        .url("http://localhost:8080")
                        .description("로컬 개발 서버"),
                new Server()
                        .url("http://localhost:8080/api")
                        .description("로컬 개발 서버 (API 경로 포함)"),
                new Server()
                        .url("https://api.staging.document-analysis.com")
                        .description("스테이징 서버 (향후 배포 예정)"),
                new Server()
                        .url("https://api.document-analysis.com")
                        .description("프로덕션 서버 (향후 배포 예정)")
        );
    }
}
