package cn.treedeep.king.admin.module.user.domain.aggregate;

/**
 * 用户状态枚举
 */
public enum UserStatus {
    /**
     * 活跃状态
     */
    ACTIVE,
    
    /**
     * 非活跃状态
     */
    INACTIVE,
    
    /**
     * 锁定状态
     */
    LOCKED,
    
    /**
     * 待验证状态
     */
    PENDING_VERIFICATION
}