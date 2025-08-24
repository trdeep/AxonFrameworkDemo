package cn.treedeep.king.admin.module.user.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * 修改密码命令
 */
public record ChangePasswordCommand(
        @TargetAggregateIdentifier String userId,
        String newHashedPassword
) {
}
