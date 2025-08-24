package cn.treedeep.king.admin.module.account.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

/**
 * 存款命令
 */
public record DepositMoneyCommand(@TargetAggregateIdentifier String accountId, BigDecimal amount) {

}
