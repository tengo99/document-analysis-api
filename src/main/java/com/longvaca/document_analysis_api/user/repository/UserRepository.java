package com.longvaca.document_analysis_api.user.repository;

import com.longvaca.document_analysis_api.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * User 엔티티를 위한 Spring Data JPA 레포지토리
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 이메일 주소로 사용자 검색
     * 
     * @param email 검색할 이메일
     * @return Optional<User> - 사용자가 있으면 Optional 객체, 없으면 빈 Optional
     */
    Optional<User> findByEmail(String email);

    /**
     * 사용자명으로 사용자 검색
     * 
     * @param username 검색할 사용자명
     * @return Optional<User> - 사용자가 있으면 Optional 객체, 없으면 빈 Optional
     */
    Optional<User> findByUsername(String username);

    /**
     * 이메일 주소가 존재하는지 확인
     * 
     * @param email 확인할 이메일
     * @return true이면 존재, false면 존재하지 않음
     */
    boolean existsByEmail(String email);

    /**
     * 사용자명이 존재하는지 확인
     * 
     * @param username 확인할 사용자명
     * @return true이면 존재, false면 존재하지 않음
     */
    boolean existsByUsername(String username);
}
