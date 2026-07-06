package com.longvaca.document_analysis_api.document.entity;

import com.longvaca.document_analysis_api.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Document 엔티티 - 업로드된 문서의 메타데이터 관리
 */
@Entity
@Table(name = "documents", indexes = {
        @Index(name = "idx_documents_status", columnList = "status"),
        @Index(name = "idx_documents_storage_provider", columnList = "storage_provider"),
        @Index(name = "idx_documents_user_id_status", columnList = "user_id, status"),
        @Index(name = "idx_documents_storage_provider_uploaded_at", columnList = "storage_provider, uploaded_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document extends BaseEntity {

    /**
     * 문서 고유 ID (Primary Key)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    private Long documentId;

    /**
     * 문서 소유자 ID (Foreign Key to User)
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 원본 파일명
     */
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    /**
     * 파일 확장자 (pdf, docx, txt 등)
     */
    @Column(name = "file_type", nullable = false, length = 50)
    private String fileType;

    /**
     * 파일 크기 (바이트)
     */
    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    /**
     * 저장소 경로
     * LOCAL: /uploads/2026/documents/doc_123.pdf
     * S3: s3://bucket-name/documents/doc_123.pdf
     */
    @Column(name = "storage_path", nullable = false, length = 500)
    private String storagePath;

    /**
     * 저장소 제공자 (로컬 또는 S3)
     */
    @Column(name = "storage_provider", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StorageProvider storageProvider = StorageProvider.LOCAL;

    /**
     * 문서 생명 주기 상태 (업로드됨 또는 삭제됨)
     */
    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.UPLOADED;

    /**
     * 문서 설명
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 업로드 일시 (UTC)
     */
    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    /**
     * 프리퍼시스트 콜백 - 업로드 시간 자동 설정
     */
    @PrePersist
    protected void onCreate() {
        if (uploadedAt == null) {
            uploadedAt = LocalDateTime.now();
        }
    }
}
