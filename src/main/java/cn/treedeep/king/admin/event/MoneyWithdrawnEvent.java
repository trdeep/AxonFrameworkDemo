package cn.treedeep.king.admin.event;

import java.math.BigDecimal;

/**
 * 已取款事件
 */
public record MoneyWithdrawnEvent(String accountId, BigDecimal amount, BigDecimal newBalance) {

}
