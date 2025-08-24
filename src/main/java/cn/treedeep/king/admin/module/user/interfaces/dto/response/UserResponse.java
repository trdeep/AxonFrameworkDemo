package cn.treedeep.king.admin.module.user.interfaces.dto.response;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserRole;
import cn.treedeep.king.admin.module.user.domain.aggregate.UserStatus;
import cn.treedeep.king.admin.module.user.infrastructure.entity.UserSummary;

import java.time.LocalDateTime;

/**
 * 用户响应DTO
 */
public record UserResponse(
        String userId,
        String username,
        String email,
        String fullName,
        UserRole role,
        UserStatus status,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt
) {
    
    /**
     * 从UserSummary实体转换为UserResponse
     *
     * @param userSummary 用户摘要实体
     * @return 用户响应DTO
     */
    public static UserResponse from(UserSummary userSummary) {
        return new UserResponse(
                userSummary.getUserId(),
                userSummary.getUsername(),
                userSummary.getEmail(),
                userSummary.getFullName(),
                userSummary.getRole(),
                userSummary.getStatus(),
                userSummary.getCreatedAt(),
                userSummary.getLastLoginAt()
        );
    }
}