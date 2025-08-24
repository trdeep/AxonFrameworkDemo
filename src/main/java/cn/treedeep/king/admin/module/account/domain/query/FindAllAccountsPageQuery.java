package cn.treedeep.king.admin.module.account.domain.query;

/**
 * 分页查询所有账户
 */
public record FindAllAccountsPageQuery(int page, int size, String sort, String direction) {
}
