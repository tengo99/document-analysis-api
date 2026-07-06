package com.longvaca.document_analysis_api.user.entity;

import com.longvaca.document_analysis_api.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * User 엔티티 - 시스템 사용자 정보 관리
 */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username", name = "uk_users_username"),
        @UniqueConstraint(columnNames = "email", name = "uk_users_email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    /**
     * 사용자 고유 ID (Primary Key)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    /**
     * 로그인 사용자명
     */
    @Column(name = "username", nullable = false, length = 50)
    private String username;

    /**
     * 이메일 주소
     */
    @Column(name = "email", nullable = false, length = 100)
    private String email;

    /**
     * bcrypt 암호화된 비밀번호
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /**
     * 사용자 이름
     */
    @Column(name = "first_name", length = 50)
    private String firstName;

    /**
     * 사용자 성
     */
    @Column(name = "last_name", length = 50)
    private String lastName;

    /**
     * 사용자 계정 상태
     */
    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    /**
     * 사용자 역할
     */
    @Column(name = "role", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private UserRole role = UserRole.USER;

    /**
     * 마지막 로그인 시간
     */
    @Column(name = "last_login_at")
    private java.time.LocalDateTime lastLoginAt;
}
