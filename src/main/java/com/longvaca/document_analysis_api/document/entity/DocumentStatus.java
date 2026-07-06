package com.longvaca.document_analysis_api.document.entity;

/**
 * 문서 생명 주기 상태 열거형
 * 문서의 저장소 존재 여부를 추적합니다.
 */
public enum DocumentStatus {
    /**
     * 문서가 저장소에 업로드됨
     */
    UPLOADED("업로드됨"),

    /**
     * 문서가 삭제됨 (소프트 삭제)
     */
    DELETED("삭제됨");

    private final String description;

    DocumentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
