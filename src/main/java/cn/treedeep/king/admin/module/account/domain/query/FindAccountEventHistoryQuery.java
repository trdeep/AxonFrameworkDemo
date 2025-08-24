package cn.treedeep.king.admin.module.account.domain.query;

/**
 * 查询账户事件历史查询
 * 
 * 用于事件溯源，获取特定账户的所有历史事件
 */
public record FindAccountEventHistoryQuery(String accountId) {
}