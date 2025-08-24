package cn.treedeep.king.admin.module.account.domain.event;

import java.math.BigDecimal;

/**
 * 事务回滚事件
 * 
 * 记录账户事务的回滚操作，包含被回滚事务的信息和补偿金额
 */
public record TransactionRolledBackEvent(
        String accountId,
        Long rolledBackSequenceNumber,
        String rolledBackEventType,
        BigDecimal compensationAmount,
        BigDecimal newBalance,
        String rollbackReason
) {
}