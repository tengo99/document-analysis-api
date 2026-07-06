package com.longvaca.document_analysis_api.analysis.entity;

import com.longvaca.document_analysis_api.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AnalysisResult 엔티티 - AI 분석 결과 저장 및 조회
 */
@Entity
@Table(name = "analysis_results", indexes = {
        @Index(name = "idx_analysis_results_analysis_type", columnList = "analysis_type"),
        @Index(name = "idx_analysis_results_created_at", columnList = "created_at DESC"),
        @Index(name = "idx_analysis_results_job_id", columnList = "job_id"),
        @Index(name = "idx_analysis_results_document_id", columnList = "document_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisResult extends BaseEntity {

    /**
     * 결과 고유 ID (Primary Key)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "result_id")
    private Long resultId;

    /**
     * 분석 작업 ID (Foreign Key to AnalysisJob, UNIQUE)
     */
    @Column(name = "job_id", nullable = false, unique = true)
    private Long jobId;

    /**
     * 원본 문서 ID (Foreign Key to Document)
     */
    @Column(name = "document_id", nullable = false)
    private Long documentId;

    /**
     * 분석 유형
     */
    @Column(name = "analysis_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private AnalysisType analysisType;

    /**
     * 분석 결과 (JSON 형식)
     * 분석 유형에 따라 다른 구조로 저장됨
     */
    @Column(name = "result_data", nullable = false, columnDefinition = "JSON")
    private String resultData;

    /**
     * 신뢰도 점수 (0.0 ~ 1.0)
     */
    @Column(name = "confidence_score")
    private Float confidenceScore;

    /**
     * 사용된 토큰 수 (OpenAI API)
     */
    @Column(name = "tokens_used")
    private Integer tokensUsed;

    /**
     * 실제 처리 시간 (밀리초)
     */
    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    /**
     * 사용된 AI 모델명 (예: gpt-4)
     */
    @Column(name = "model_used", length = 100)
    private String modelUsed;

    /**
     * 사용 비용 (USD)
     */
    @Column(name = "cost", precision = 10, scale = 4)
    private BigDecimal cost;

    /**
     * 결과 상태
     */
    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AnalysisResultStatus status = AnalysisResultStatus.SUCCESS;

    /**
     * 추가 메모
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
