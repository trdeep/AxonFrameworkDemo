package cn.treedeep.king.admin.module.user.domain.event;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserRole;

/**
 * 用户创建事件
 */
public record UserCreatedEvent(
        String userId,
        String username,
        String email,
        String hashedPassword,
        String fullName,
        UserRole role
) {
}
