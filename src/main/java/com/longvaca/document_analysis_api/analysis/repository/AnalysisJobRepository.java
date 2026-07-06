package com.longvaca.document_analysis_api.analysis.repository;

import com.longvaca.document_analysis_api.analysis.entity.AnalysisJob;
import com.longvaca.document_analysis_api.analysis.entity.AnalysisJobStatus;
import com.longvaca.document_analysis_api.analysis.entity.AnalysisType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * AnalysisJob 엔티티를 위한 Spring Data JPA 레포지토리
 */
public interface AnalysisJobRepository extends JpaRepository<AnalysisJob, Long> {

    /**
     * 문서 ID로 모든 분석 작업 검색
     * 
     * @param documentId 검색할 문서 ID
     * @return 문서에 대한 모든 분석 작업 리스트
     */
    List<AnalysisJob> findByDocumentId(Long documentId);

    /**
     * 문서 ID로 분석 작업을 페이지 단위로 검색
     * 
     * @param documentId 검색할 문서 ID
     * @param pageable 페이지 정보
     * @return 페이지된 분석 작업 목록
     */
    Page<AnalysisJob> findByDocumentId(Long documentId, Pageable pageable);

    /**
     * 상태로 모든 분석 작업 검색
     * 
     * @param status 검색할 작업 상태
     * @return 상태에 맞는 모든 분석 작업 리스트
     */
    List<AnalysisJob> findByStatus(AnalysisJobStatus status);

    /**
     * 상태로 분석 작업을 페이지 단위로 검색
     * (우선순위로 정렬, 요청 시간 순)
     * 
     * @param status 검색할 작업 상태
     * @param pageable 페이지 정보
     * @return 페이지된 분석 작업 목록
     */
    Page<AnalysisJob> findByStatus(AnalysisJobStatus status, Pageable pageable);

    /**
     * 사용자 ID로 모든 분석 작업 검색
     * 
     * @param userId 검색할 사용자 ID
     * @return 사용자가 요청한 모든 분석 작업 리스트
     */
    List<AnalysisJob> findByUserId(Long userId);

    /**
     * 사용자 ID로 분석 작업을 페이지 단위로 검색 (최신순)
     * 
     * @param userId 검색할 사용자 ID
     * @param pageable 페이지 정보
     * @return 페이지된 분석 작업 목록
     */
    @Query("SELECT aj FROM AnalysisJob aj WHERE aj.userId = :userId ORDER BY aj.requestedAt DESC")
    Page<AnalysisJob> findUserJobsRecentFirst(@Param("userId") Long userId, Pageable pageable);

    /**
     * 사용자 ID와 상태로 분석 작업 검색
     * 
     * @param userId 검색할 사용자 ID
     * @param status 검색할 작업 상태
     * @return 조건에 맞는 분석 작업 리스트
     */
    List<AnalysisJob> findByUserIdAndStatus(Long userId, AnalysisJobStatus status);

    /**
     * 사용자 ID와 상태로 분석 작업을 페이지 단위로 검색
     * 
     * @param userId 검색할 사용자 ID
     * @param status 검색할 작업 상태
     * @param pageable 페이지 정보
     * @return 페이지된 분석 작업 목록
     */
    Page<AnalysisJob> findByUserIdAndStatus(Long userId, AnalysisJobStatus status, Pageable pageable);

    /**
     * 분석 유형으로 분석 작업 검색
     * 
     * @param analysisType 검색할 분석 유형
     * @return 분석 유형에 맞는 모든 분석 작업 리스트
     */
    List<AnalysisJob> findByAnalysisType(AnalysisType analysisType);

    /**
     * 처리 대기 중이거나 진행 중인 작업 검색 (우선순위, 요청 시간 순)
     * 
     * @param pendingStatus PENDING 상태
     * @param processingStatus PROCESSING 상태
     * @param pageable 페이지 정보 (우선순위 ASC, 요청 시간 ASC)
     * @return 페이지된 분석 작업 목록
     */
    @Query("SELECT aj FROM AnalysisJob aj WHERE aj.status IN (:statuses) ORDER BY aj.priority ASC, aj.requestedAt ASC")
    Page<AnalysisJob> findPendingAndProcessingJobs(@Param("statuses") List<AnalysisJobStatus> statuses, Pageable pageable);

    /**
     * 특정 상태의 작업 개수 조회
     * 
     * @param status 작업 상태
     * @return 작업 개수
     */
    long countByStatus(AnalysisJobStatus status);

    /**
     * 사용자의 진행 중인 작업 개수
     * 
     * @param userId 사용자 ID
     * @param status 작업 상태
     * @return 진행 중인 작업 개수
     */
    long countByUserIdAndStatus(Long userId, AnalysisJobStatus status);
}
