package cn.treedeep.king.admin.module.user.domain.event;

/**
 * 密码修改事件
 */
public record PasswordChangedEvent(
        String userId,
        String newHashedPassword
) {
}
