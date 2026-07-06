package com.longvaca.document_analysis_api.user.entity;

/**
 * 사용자 계정 상태 열거형
 */
public enum UserStatus {
    /**
     * 정상 활동 중인 사용자
     */
    ACTIVE("활성"),

    /**
     * 계정 비활성화 (자발적)
     */
    INACTIVE("비활성"),

    /**
     * 계정 일시 정지 (관리자)
     */
    SUSPENDED("정지됨");

    private final String description;

    UserStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
