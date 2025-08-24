package cn.treedeep.king.admin.module.user.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * 激活用户命令
 */
public record ActivateUserCommand(
        @TargetAggregateIdentifier String userId
) {
}
