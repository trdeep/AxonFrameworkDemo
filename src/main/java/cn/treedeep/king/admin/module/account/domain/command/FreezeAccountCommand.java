package cn.treedeep.king.admin.module.account.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * 冻结账户命令
 */
public record FreezeAccountCommand(@TargetAggregateIdentifier String accountId) {

}
