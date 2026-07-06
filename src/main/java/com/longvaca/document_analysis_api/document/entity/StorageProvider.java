package com.longvaca.document_analysis_api.document.entity;

/**
 * 저장소 제공자 열거형
 * 문서가 저장되는 위치를 나타냅니다.
 */
public enum StorageProvider {
    /**
     * 로컬 파일 시스템에 저장
     */
    LOCAL("로컬 저장소"),

    /**
     * AWS S3에 저장
     */
    S3("AWS S3");

    private final String description;

    StorageProvider(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
