package cn.treedeep.king.admin.module.user.infrastructure.repository;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserRole;
import cn.treedeep.king.admin.module.user.domain.aggregate.UserStatus;
import cn.treedeep.king.admin.module.user.infrastructure.entity.UserSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户摘要仓储接口
 * 
 * 提供用户查询侧的数据访问操作
 */
@Repository
public interface UserSummaryRepository extends JpaRepository<UserSummary, String> {

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 用户摘要
     */
    Optional<UserSummary> findByUsername(String username);

    /**
     * 根据邮箱查找用户
     *
     * @param email 邮箱
     * @return 用户摘要
     */
    Optional<UserSummary> findByEmail(String email);

    /**
     * 根据用户状态查找用户列表
     *
     * @param status 用户状态
     * @return 用户摘要列表
     */
    List<UserSummary> findByStatus(UserStatus status);

    /**
     * 根据用户角色查找用户列表
     *
     * @param role 用户角色
     * @return 用户摘要列表
     */
    List<UserSummary> findByRole(UserRole role);

    /**
     * 分页查询指定状态的用户
     *
     * @param status 用户状态
     * @param pageable 分页参数
     * @return 分页用户摘要
     */
    Page<UserSummary> findByStatus(UserStatus status, Pageable pageable);

    /**
     * 分页查询指定角色的用户
     *
     * @param role 用户角色
     * @param pageable 分页参数
     * @return 分页用户摘要
     */
    Page<UserSummary> findByRole(UserRole role, Pageable pageable);

    /**
     * 根据用户名模糊查询
     *
     * @param username 用户名关键字
     * @return 用户摘要列表
     */
    List<UserSummary> findByUsernameContaining(String username);

    /**
     * 根据姓名模糊查询
     *
     * @param fullName 姓名关键字
     * @return 用户摘要列表
     */
    List<UserSummary> findByFullNameContaining(String fullName);

    /**
     * 检查用户名是否已存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否已存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);
}