package com.longvaca.document_analysis_api.analysis.entity;

/**
 * AI 분석 작업 상태 열거형
 */
public enum AnalysisJobStatus {
    /**
     * 작업 요청됨, 처리 대기 중
     */
    PENDING("대기 중"),

    /**
     * OpenAI API 호출 중 또는 AI 분석 진행 중
     */
    PROCESSING("처리 중"),

    /**
     * 분석 완료 (성공)
     */
    COMPLETED("완료"),

    /**
     * 분석 실패
     */
    FAILED("실패");

    private final String description;

    AnalysisJobStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
