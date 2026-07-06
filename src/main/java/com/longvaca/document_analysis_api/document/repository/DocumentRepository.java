package com.longvaca.document_analysis_api.document.repository;

import com.longvaca.document_analysis_api.document.entity.Document;
import com.longvaca.document_analysis_api.document.entity.DocumentStatus;
import com.longvaca.document_analysis_api.document.entity.StorageProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Document 엔티티를 위한 Spring Data JPA 레포지토리
 */
public interface DocumentRepository extends JpaRepository<Document, Long> {

    /**
     * 사용자 ID로 모든 문서 검색
     * 
     * @param userId 검색할 사용자 ID
     * @return 사용자가 소유한 모든 문서 리스트
     */
    List<Document> findByUserId(Long userId);

    /**
     * 사용자 ID로 문서를 페이지 단위로 검색
     * 
     * @param userId 검색할 사용자 ID
     * @param pageable 페이지 정보
     * @return 페이지된 문서 목록
     */
    Page<Document> findByUserId(Long userId, Pageable pageable);

    /**
     * 사용자 ID와 상태로 문서 검색
     * 
     * @param userId 검색할 사용자 ID
     * @param status 검색할 문서 상태
     * @return 조건에 맞는 문서 리스트
     */
    List<Document> findByUserIdAndStatus(Long userId, DocumentStatus status);

    /**
     * 사용자 ID와 상태로 문서를 페이지 단위로 검색
     * 
     * @param userId 검색할 사용자 ID
     * @param status 검색할 문서 상태
     * @param pageable 페이지 정보
     * @return 페이지된 문서 목록
     */
    Page<Document> findByUserIdAndStatus(Long userId, DocumentStatus status, Pageable pageable);

    /**
     * 저장소 제공자로 모든 문서 검색
     * 
     * @param storageProvider 저장소 타입
     * @return 저장소에 저장된 모든 문서 리스트
     */
    List<Document> findByStorageProvider(StorageProvider storageProvider);

    /**
     * 상태가 UPLOADED인 사용자의 최신 문서 검색 (페이지 단위)
     * 
     * @param userId 검색할 사용자 ID
     * @param status 문서 상태 (UPLOADED)
     * @param pageable 페이지 정보 (정렬 포함)
     * @return 페이지된 문서 목록
     */
    @Query("SELECT d FROM Document d WHERE d.userId = :userId AND d.status = :status ORDER BY d.uploadedAt DESC")
    Page<Document> findRecentDocuments(@Param("userId") Long userId, 
                                       @Param("status") DocumentStatus status, 
                                       Pageable pageable);

    /**
     * 특정 사용자의 UPLOADED 상태 문서 개수
     * 
     * @param userId 사용자 ID
     * @param status 문서 상태
     * @return 문서 개수
     */
    long countByUserIdAndStatus(Long userId, DocumentStatus status);
}
