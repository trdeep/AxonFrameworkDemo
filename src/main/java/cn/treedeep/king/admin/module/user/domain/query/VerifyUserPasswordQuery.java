package cn.treedeep.king.admin.module.user.domain.query;

/**
 * 验证用户密码查询
 * 
 * 用于跨模块通信，验证用户密码是否正确
 */
public record VerifyUserPasswordQuery(String userId, String plainPassword) {
}