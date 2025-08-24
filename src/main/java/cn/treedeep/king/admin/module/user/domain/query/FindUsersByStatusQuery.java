package cn.treedeep.king.admin.module.user.domain.query;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserStatus;

/**
 * 按状态查找用户查询
 */
public record FindUsersByStatusQuery(
    UserStatus status
) {
}