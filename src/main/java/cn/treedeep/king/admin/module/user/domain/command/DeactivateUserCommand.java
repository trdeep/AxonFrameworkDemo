package cn.treedeep.king.admin.module.user.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * 停用用户命令
 */
public record DeactivateUserCommand(
        @TargetAggregateIdentifier String userId
) {
}
