package cn.treedeep.king.admin.module.user.domain.event;

/**
 * 用户激活事件
 */
public record UserActivatedEvent(
        String userId
) {
}
