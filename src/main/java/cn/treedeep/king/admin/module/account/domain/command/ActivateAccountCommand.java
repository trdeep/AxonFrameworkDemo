package cn.treedeep.king.admin.module.account.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * 激活账户命令
 */
public record ActivateAccountCommand(@TargetAggregateIdentifier String accountId) {

}
