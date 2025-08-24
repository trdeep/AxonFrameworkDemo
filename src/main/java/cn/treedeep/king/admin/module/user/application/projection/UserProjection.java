package cn.treedeep.king.admin.module.user.application.projection;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserRole;
import cn.treedeep.king.admin.module.user.domain.aggregate.UserStatus;
import cn.treedeep.king.admin.module.user.domain.event.*;
import cn.treedeep.king.admin.module.user.domain.query.*;
import cn.treedeep.king.admin.module.user.infrastructure.entity.UserSummary;
import cn.treedeep.king.admin.module.user.infrastructure.repository.UserSummaryRepository;
import cn.treedeep.king.admin.shared.common.PageResponse;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户投影
 * 
 * 投影类负责监听事件并更新查询侧的数据模型。
 * 这是CQRS架构中的重要组件，实现了命令侧和查询侧的数据同步。
 */
@Component
public class UserProjection {

    private static final Logger logger = LoggerFactory.getLogger(UserProjection.class);

    private final UserSummaryRepository userSummaryRepository;

    public UserProjection(UserSummaryRepository userSummaryRepository) {
        this.userSummaryRepository = userSummaryRepository;
    }

    /**
     * 处理用户创建事件
     *
     * @param event 用户创建事件
     */
    @EventHandler
    public void on(UserCreatedEvent event) {
        logger.info("处理用户创建事件: {}", event);

        UserSummary userSummary = new UserSummary(
                event.userId(),
                event.username(),
                event.email(),
                event.fullName(),
                event.hashedPassword(),
                event.role(),
                UserStatus.ACTIVE,
                LocalDateTime.now()
        );

        userSummaryRepository.save(userSummary);
    }

    /**
     * 处理用户更新事件
     *
     * @param event 用户更新事件
     */
    @EventHandler
    public void on(UserUpdatedEvent event) {
        logger.info("处理用户更新事件: {}", event);

        Optional<UserSummary> userOpt = userSummaryRepository.findById(event.userId());
        if (userOpt.isPresent()) {
            UserSummary user = userOpt.get();
            user.updateInfo(event.email(), event.fullName());
            userSummaryRepository.save(user);
        }
    }

    /**
     * 处理用户激活事件
     *
     * @param event 用户激活事件
     */
    @EventHandler
    public void on(UserActivatedEvent event) {
        logger.info("处理用户激活事件: {}", event);

        Optional<UserSummary> userOpt = userSummaryRepository.findById(event.userId());
        if (userOpt.isPresent()) {
            UserSummary user = userOpt.get();
            user.updateStatus(UserStatus.ACTIVE);
            userSummaryRepository.save(user);
        }
    }

    /**
     * 处理用户停用事件
     *
     * @param event 用户停用事件
     */
    @EventHandler
    public void on(UserDeactivatedEvent event) {
        logger.info("处理用户停用事件: {}", event);

        Optional<UserSummary> userOpt = userSummaryRepository.findById(event.userId());
        if (userOpt.isPresent()) {
            UserSummary user = userOpt.get();
            user.updateStatus(UserStatus.INACTIVE);
            userSummaryRepository.save(user);
        }
    }

    /**
     * 处理密码修改事件
     * 更新查询侧的用户密码信息
     *
     * @param event 密码修改事件
     */
    @EventHandler
    public void on(PasswordChangedEvent event) {
        logger.info("处理密码修改事件: {}", event);
        
        Optional<UserSummary> userOpt = userSummaryRepository.findById(event.userId());
        if (userOpt.isPresent()) {
            UserSummary user = userOpt.get();
            user.updatePassword(event.newHashedPassword());
            userSummaryRepository.save(user);
        }
    }

    /**
     * 处理查找用户查询
     *
     * @param query 查找用户查询
     * @return 用户摘要
     */
    @QueryHandler
    public UserSummary handle(FindUserQuery query) {
        logger.info("处理查找用户查询: {}", query);
        return userSummaryRepository.findById(query.userId()).orElse(null);
    }

    /**
     * 处理查找所有用户查询
     *
     * @param query 查找所有用户查询
     * @return 用户摘要列表
     */
    @QueryHandler
    public List<UserSummary> handle(FindAllUsersQuery query) {
        logger.info("处理查找所有用户查询: {}", query);
        return userSummaryRepository.findAll();
    }

    /**
     * 处理按状态查找用户查询
     *
     * @param query 按状态查找用户查询
     * @return 用户摘要列表
     */
    @QueryHandler
    public List<UserSummary> handle(FindUsersByStatusQuery query) {
        logger.info("处理按状态查找用户查询: {}", query);
        return userSummaryRepository.findByStatus(query.status());
    }

    /**
     * 处理按角色查找用户查询
     *
     * @param query 按角色查找用户查询
     * @return 用户摘要列表
     */
    @QueryHandler
    public List<UserSummary> handle(FindUsersByRoleQuery query) {
        logger.info("处理按角色查找用户查询: {}", query);
        return userSummaryRepository.findByRole(query.role());
    }

    /**
     * 处理用户密码验证查询 - 跨模块通信
     * 用于账户模块在取款时验证用户密码
     *
     * @param query 密码验证查询
     * @return 是否验证成功
     */
    @QueryHandler
    public Boolean handle(VerifyUserPasswordQuery query) {
        logger.info("处理用户密码验证查询: userId={}", query.userId());
        
        try {
            Optional<UserSummary> userOpt = userSummaryRepository.findById(query.userId());
            if (userOpt.isEmpty()) {
                logger.warn("用户不存在: {}", query.userId());
                return false;
            }
            
            UserSummary user = userOpt.get();
            
            // 检查用户状态
            if (user.getStatus() != UserStatus.ACTIVE) {
                logger.warn("用户状态不正常: userId={}, status={}", query.userId(), user.getStatus());
                return false;
            }
            
            // 这里应该使用安全的密码比较方法，比如BCrypt
            // 为了简化示例，这里使用直接比较。实际生产中应该使用哈希比较
            String hashedInput = hashPassword(query.plainPassword());
            boolean isValid = hashedInput.equals(user.getHashedPassword());
            
            if (isValid) {
                logger.info("用户密码验证成功: userId={}", query.userId());
            } else {
                logger.warn("用户密码验证失败: userId={}", query.userId());
            }
            
            return isValid;
            
        } catch (Exception e) {
            logger.error("密码验证过程中发生错误: userId={}", query.userId(), e);
            return false;
        }
    }
    
    /**
     * 简单的密码哈希方法（仅作为示例）
     * 实际生产中应该使用BCrypt等安全的哈希算法
     */
    private String hashPassword(String plainPassword) {
        // 这里仅作为示例，实际应该使用更安全的哈希方法
        return "hashed_" + plainPassword;
    }
}