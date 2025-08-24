package cn.treedeep.king.admin.module.account.domain.query;

import cn.treedeep.king.admin.shared.common.PageRequest;

/**
 * 分页查询交易历史
 */
public record FindTransactionHistoryPageQuery(String accountId, PageRequest pageRequest) {
}
