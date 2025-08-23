package cn.treedeep.king.admin.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

/**
 * 创建账户命令
 */
public record CreateAccountCommand(@TargetAggregateIdentifier String accountId, String accountNumber, String holderName,
                                   BigDecimal initialDeposit) {
}
