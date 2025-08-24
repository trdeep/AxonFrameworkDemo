package cn.treedeep.king.admin.module.user.infrastructure.entity;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserRole;
import cn.treedeep.king.admin.module.user.domain.aggregate.UserStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * 用户摘要实体
 * 
 * 用于CQRS架构的查询侧数据存储，存储用户基本信息用于查询操作
 */
@Entity
@Table(name = "user_summary")
@Comment("用户摘要表")
public class UserSummary {

    @Id
    @Comment("用户ID")
    private String userId;

    @Column(unique = true, nullable = false)
    @Comment("用户名")
    private String username;

    @Column(nullable = false)
    @Comment("邮箱地址")
    private String email;

    @Column(nullable = false)
    @Comment("用户全名")
    private String fullName;

    @Column(nullable = false)
    @Comment("哈希密码（用于密码验证）")
    private String hashedPassword;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Comment("用户角色")
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Comment("用户状态")
    private UserStatus status;

    @Column(nullable = false)
    @Comment("创建时间")
    private LocalDateTime createdAt;

    @Comment("最后登录时间")
    private LocalDateTime lastLoginAt;

    /**
     * 默认构造函数，JPA需要
     */
    public UserSummary() {
    }

    /**
     * 创建用户摘要
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param email 邮箱
     * @param fullName 姓名
     * @param hashedPassword 哈希密码
     * @param role 角色
     * @param status 状态
     * @param createdAt 创建时间
     */
    public UserSummary(String userId, String username, String email, String fullName,
                      String hashedPassword, UserRole role, UserStatus status, LocalDateTime createdAt) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.hashedPassword = hashedPassword;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    /**
     * 更新用户信息
     *
     * @param email 新邮箱
     * @param fullName 新姓名
     */
    public void updateInfo(String email, String fullName) {
        if (email != null) {
            this.email = email;
        }
        if (fullName != null) {
            this.fullName = fullName;
        }
    }

    /**
     * 更新用户状态
     *
     * @param status 新状态
     */
    public void updateStatus(UserStatus status) {
        this.status = status;
    }

    /**
     * 更新用户密码
     *
     * @param hashedPassword 新的哈希密码
     */
    public void updatePassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }

    /**
     * 更新最后登录时间
     *
     * @param lastLoginAt 最后登录时间
     */
    public void updateLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public UserRole getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }
}