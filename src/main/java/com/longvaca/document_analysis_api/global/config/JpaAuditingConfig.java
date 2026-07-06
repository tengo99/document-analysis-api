package com.longvaca.document_analysis_api.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA 감시(Auditing) 설정
 * BaseEntity의 @CreatedDate, @LastModifiedDate 애너테이션을 활성화합니다.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
    // JPA 감시 기능 활성화
    // 모든 @CreatedDate, @LastModifiedDate 필드가 자동으로 업데이트됨
}
