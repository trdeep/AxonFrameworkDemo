package cn.treedeep.king.admin.event;

import java.math.BigDecimal;

/**
 * 账户已创建事件
 */
public record AccountCreatedEvent(String accountId, String accountNumber, String holderName, BigDecimal initialBalance) {

}
