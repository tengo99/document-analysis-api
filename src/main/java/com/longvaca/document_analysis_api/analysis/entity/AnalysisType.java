package com.longvaca.document_analysis_api.analysis.entity;

/**
 * 분석 유형 열거형
 */
public enum AnalysisType {
    /**
     * 문서 요약 분석
     */
    SUMMARY("요약"),

    /**
     * 주요 정보 추출 (이름, 날짜, 금액 등)
     */
    EXTRACTION("추출"),

    /**
     * 문서 분류 (카테고리, 주제 등)
     */
    CLASSIFICATION("분류"),

    /**
     * 사용자 정의 분석
     */
    CUSTOM("사용자 정의");

    private final String description;

    AnalysisType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
