package cn.treedeep.king.admin.query;

import cn.treedeep.king.admin.dto.request.PageRequest;

/**
 * 分页查询交易历史
 */
public record FindTransactionHistoryPageQuery(String accountId, PageRequest pageRequest) {
}
