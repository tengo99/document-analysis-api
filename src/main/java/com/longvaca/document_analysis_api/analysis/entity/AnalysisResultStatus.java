package com.longvaca.document_analysis_api.analysis.entity;

/**
 * AI 분석 결과 상태 열거형
 */
public enum AnalysisResultStatus {
    /**
     * 분석 성공
     */
    SUCCESS("성공"),

    /**
     * 부분 성공 (일부 오류 있음)
     */
    PARTIAL("부분 성공"),

    /**
     * 완전 실패
     */
    FAILED("실패");

    private final String description;

    AnalysisResultStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
