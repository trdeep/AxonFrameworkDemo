package cn.treedeep.king.admin.module.account.domain.aggregate;

/**
 * 账户状态枚举
 */
public enum AccountStatus {
    /**
     * 激活状态
     */
    ACTIVE,
    
    /**
     * 冻结状态
     */
    FROZEN,
    
    /**
     * 关闭状态
     */
    CLOSED
}