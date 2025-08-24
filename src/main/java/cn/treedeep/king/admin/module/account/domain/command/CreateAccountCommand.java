package cn.treedeep.king.admin.module.account.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

/**
 * 创建账户命令
 */
public record CreateAccountCommand(@TargetAggregateIdentifier String accountId, 
                                   String accountNumber, 
                                   String holderName,
                                   String userId,  // 关联的用户ID
                                   BigDecimal initialDeposit) {
}
