package cn.treedeep.king.admin.module.user.domain.query;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserRole;

/**
 * 按角色查找用户查询
 */
public record FindUsersByRoleQuery(
    UserRole role
) {
}