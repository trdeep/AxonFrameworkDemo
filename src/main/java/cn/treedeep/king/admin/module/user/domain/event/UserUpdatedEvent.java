package cn.treedeep.king.admin.module.user.domain.event;

/**
 * 用户更新事件
 */
public record UserUpdatedEvent(
        String userId,
        String email,
        String fullName
) {
}
