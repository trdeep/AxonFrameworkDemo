package cn.treedeep.king.admin.module.user.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * 更新用户命令
 */
public record UpdateUserCommand(
        @TargetAggregateIdentifier String userId,
        String email,
        String fullName
) {
}
