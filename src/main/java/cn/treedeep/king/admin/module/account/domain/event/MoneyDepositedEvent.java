package cn.treedeep.king.admin.module.account.domain.event;

import java.math.BigDecimal;

/**
 * 已存款事件
 */
public record MoneyDepositedEvent(String accountId, BigDecimal amount, BigDecimal newBalance) {

}
