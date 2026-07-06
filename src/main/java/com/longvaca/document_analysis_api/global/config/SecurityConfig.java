package com.longvaca.document_analysis_api.global.config;

import com.longvaca.document_analysis_api.auth.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정
 * 
 * 개발 환경을 위한 보안 설정으로, 향후 JWT 구현 시 수정예정입니다.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * HTTP 보안 설정
     * 
     * CSRF는 개발 단계에서 비활성화하고,
     * Swagger UI, API 문서, 인증 엔드포인트는 공개로 설정합니다.
     * 
     * @param http HttpSecurity 객체
     * @return SecurityFilterChain - 보안 필터 체인
     * @throws Exception 설정 중 발생 가능한 예외
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider daoAuthenticationProvider
    ) throws Exception {
        http
                // CSRF 비활성화 (개발 단계)
                // 주의: 프로덕션에서는 CSRF 보호를 활성화해야 합니다
                .csrf(csrf -> csrf.disable())
                .authenticationProvider(daoAuthenticationProvider)
                
                // 권한 설정
                .authorizeHttpRequests(authz -> authz
                        // Swagger UI 접근 허용
                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/swagger-ui.html").permitAll()
                        
                        // OpenAPI 문서 접근 허용
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/v3/api-docs.yaml").permitAll()
                        
                        // Webjars (Swagger가 필요로 하는 리소스) 접근 허용
                        .requestMatchers("/webjars/**").permitAll()
                        
                        // 인증 관련 엔드포인트 공개
                        // 회원가입, 로그인 등
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        
                        // 헬스 체크 (선택사항)
                        .requestMatchers("/api/actuator/health").permitAll()
                        
                        // 나머지 모든 요청은 인증 필요
                        .anyRequest().authenticated()
                )
                
                // HTTP Basic 인증 활성화 (테스트 용도)
                // 향후 JWT 토큰 기반 인증으로 변경될 예정
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(formLogin -> formLogin.disable())
                
                // 기본 설정
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));
        
        return http.build();
    }

    /**
     * 비밀번호 인코더 Bean
     * 
     * BCrypt를 사용하여 사용자 비밀번호를 암호화합니다.
     * 강도(strength)는 12로 설정하여 보안성과 성능의 균형을 맞춥니다.
     * 
     * @return PasswordEncoder - BCrypt 기반 비밀번호 인코더
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(
            CustomUserDetailsService customUserDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(customUserDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder);
        return authenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
