package cn.treedeep.king.admin.module.user.domain.command;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserRole;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * 创建用户命令
 */
public record CreateUserCommand(
        @TargetAggregateIdentifier String userId,
        String username,
        String email,
        String hashedPassword,
        String fullName,
        UserRole role
) {
}
