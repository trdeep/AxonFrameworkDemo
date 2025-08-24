package cn.treedeep.king.admin.module.account.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * 回滚事务命令
 * 
 * 用于生成补偿事件来撤销之前的操作
 * 在事件溯源中，我们不能删除已发生的事件，而是通过补偿事件来撤销影响
 */
public record RollbackTransactionCommand(
        @TargetAggregateIdentifier String accountId,
        Long targetSequenceNumber,
        String rollbackReason
) {
}