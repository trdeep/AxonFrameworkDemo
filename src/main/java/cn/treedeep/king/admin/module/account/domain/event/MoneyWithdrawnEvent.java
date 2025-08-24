package cn.treedeep.king.admin.module.account.domain.event;

import java.math.BigDecimal;

/**
 * 已取款事件
 */
public record MoneyWithdrawnEvent(String accountId, BigDecimal amount, BigDecimal newBalance) {

}
