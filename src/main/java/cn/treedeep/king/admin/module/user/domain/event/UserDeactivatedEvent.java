package cn.treedeep.king.admin.module.user.domain.event;

/**
 * 用户停用事件
 */
public record UserDeactivatedEvent(
        String userId
) {
}
