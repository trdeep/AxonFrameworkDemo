package cn.treedeep.king.admin.module.account.domain.event;

import java.math.BigDecimal;

/**
 * 账户已创建事件
 */
public record AccountCreatedEvent(String accountId, 
                                  String accountNumber, 
                                  String holderName, 
                                  String userId,  // 关联的用户ID
                                  BigDecimal initialBalance) {

}
