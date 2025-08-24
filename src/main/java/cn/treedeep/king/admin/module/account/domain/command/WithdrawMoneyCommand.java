package cn.treedeep.king.admin.module.account.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

/**
 * 取款命令
 */
public record WithdrawMoneyCommand(@TargetAggregateIdentifier String accountId, 
                                   BigDecimal amount, 
                                   String userPassword) {

}
