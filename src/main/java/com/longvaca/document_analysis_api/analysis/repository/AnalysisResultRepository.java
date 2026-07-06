package com.longvaca.document_analysis_api.analysis.repository;

import com.longvaca.document_analysis_api.analysis.entity.AnalysisResult;
import com.longvaca.document_analysis_api.analysis.entity.AnalysisResultStatus;
import com.longvaca.document_analysis_api.analysis.entity.AnalysisType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * AnalysisResult 엔티티를 위한 Spring Data JPA 레포지토리
 */
public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {

    /**
     * 분석 작업 ID로 분석 결과 검색
     * AnalysisJob과 1:1 관계이므로 Optional<AnalysisResult> 반환
     * 
     * @param jobId 검색할 분석 작업 ID
     * @return 분석 결과 Optional 객체
     */
    Optional<AnalysisResult> findByJobId(Long jobId);

    /**
     * 문서 ID로 모든 분석 결과 검색
     * 
     * @param documentId 검색할 문서 ID
     * @return 문서에 대한 모든 분석 결과 리스트
     */
    @Query("SELECT ar FROM AnalysisResult ar WHERE ar.documentId = :documentId ORDER BY ar.createdAt DESC")
    Page<AnalysisResult> findByDocumentId(@Param("documentId") Long documentId, Pageable pageable);

    /**
     * 분석 유형으로 분석 결과 검색 (최신순)
     * 
     * @param analysisType 검색할 분석 유형
     * @param pageable 페이지 정보
     * @return 페이지된 분석 결과 목록
     */
    @Query("SELECT ar FROM AnalysisResult ar WHERE ar.analysisType = :analysisType ORDER BY ar.createdAt DESC")
    Page<AnalysisResult> findByAnalysisType(@Param("analysisType") AnalysisType analysisType, Pageable pageable);

    /**
     * 결과 상태로 분석 결과 검색
     * 
     * @param status 검색할 결과 상태
     * @param pageable 페이지 정보
     * @return 페이지된 분석 결과 목록
     */
    Page<AnalysisResult> findByStatus(AnalysisResultStatus status, Pageable pageable);

    /**
     * 문서별 최신 분석 결과 검색
     * SQL을 사용하여 최신 분석 결과만 반환
     * 
     * @param documentId 검색할 문서 ID
     * @return 최신 분석 결과 Optional 객체
     */
    @Query(value = "SELECT * FROM analysis_results WHERE document_id = :documentId ORDER BY created_at DESC LIMIT 1", 
           nativeQuery = true)
    Optional<AnalysisResult> findLatestByDocumentId(@Param("documentId") Long documentId);

    /**
     * 특정 문서의 분석 결과 개수
     * 
     * @param documentId 문서 ID
     * @return 분석 결과 개수
     */
    long countByDocumentId(Long documentId);

    /**
     * 특정 결과 상태의 분석 결과 개수
     * 
     * @param status 결과 상태
     * @return 개수
     */
    long countByStatus(AnalysisResultStatus status);
}
