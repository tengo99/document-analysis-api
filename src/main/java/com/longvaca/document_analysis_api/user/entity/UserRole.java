package com.longvaca.document_analysis_api.user.entity;

/**
 * 사용자 역할 (Role) 열거형
 */
public enum UserRole {
    /**
     * 관리자 역할
     */
    ADMIN("관리자"),

    /**
     * 일반 사용자 역할
     */
    USER("사용자"),

    /**
     * 뷰어 역할 (읽기 전용)
     */
    VIEWER("뷰어");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
