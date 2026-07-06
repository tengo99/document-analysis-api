package com.longvaca.document_analysis_api.auth.dto;

public record SignupResponse(
        Long userId,
        String email,
        String username
) {
}
