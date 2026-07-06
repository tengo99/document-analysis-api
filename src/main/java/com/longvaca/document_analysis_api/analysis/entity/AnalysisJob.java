package com.longvaca.document_analysis_api.analysis.entity;

import com.longvaca.document_analysis_api.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * AnalysisJob 엔티티 - AI 분석 작업의 수명 주기 추적 및 상태 관리
 */
@Entity
@Table(name = "analysis_jobs", indexes = {
        @Index(name = "idx_analysis_jobs_status", columnList = "status"),
        @Index(name = "idx_analysis_jobs_status_priority", columnList = "status, priority"),
        @Index(name = "idx_analysis_jobs_user_id_status", columnList = "user_id, status"),
        @Index(name = "idx_analysis_jobs_user_id_created_at", columnList = "user_id, created_at DESC")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisJob extends BaseEntity {

    /**
     * 작업 고유 ID (Primary Key)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_id")
    private Long jobId;

    /**
     * 분석할 문서 ID (Foreign Key to Document)
     */
    @Column(name = "document_id", nullable = false)
    private Long documentId;

    /**
     * 작업 요청자 ID (Foreign Key to User)
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 분석 유형
     */
    @Column(name = "analysis_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private AnalysisType analysisType;

    /**
     * 작업 상태
     */
    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AnalysisJobStatus status = AnalysisJobStatus.PENDING;

    /**
     * 우선순위 (1=최고, 10=최저)
     */
    @Column(name = "priority", nullable = false)
    @Builder.Default
    private Integer priority = 5;

    /**
     * 진행률 (0-100)
     */
    @Column(name = "progress", nullable = false)
    @Builder.Default
    private Integer progress = 0;

    /**
     * 작업 요청 일시 (UTC)
     */
    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    /**
     * 처리 시작 일시 (UTC)
     */
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    /**
     * 처리 완료 일시 (UTC)
     */
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    /**
     * 오류 메시지
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * 실제 처리 시간 (밀리초)
     */
    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    /**
     * 재시도 횟수
     */
    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    private Integer retryCount = 0;

    /**
     * 최대 재시도 횟수
     */
    @Column(name = "max_retries", nullable = false)
    @Builder.Default
    private Integer maxRetries = 3;

    /**
     * 프리퍼시스트 콜백 - 요청 시간 자동 설정
     */
    @PrePersist
    protected void onCreate() {
        if (requestedAt == null) {
            requestedAt = LocalDateTime.now();
        }
    }
}
