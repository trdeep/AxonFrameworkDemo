package cn.treedeep.king.admin.module.user.domain.aggregate;

import cn.treedeep.king.admin.module.user.domain.command.*;
import cn.treedeep.king.admin.module.user.domain.event.*;
import cn.treedeep.king.admin.shared.exception.BusinessException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * 用户聚合根
 * 
 * 负责处理用户相关的所有命令和业务逻辑
 */
@Aggregate
public class User {

    @AggregateIdentifier
    private String userId;
    private String username;
    private String email;
    private String hashedPassword;
    private String fullName;
    private UserRole role;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;

    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    /**
     * 默认构造函数，Axon 需要
     */
    public User() {
    }

    /**
     * 处理创建用户命令
     *
     * @param command 创建用户命令
     */
    @CommandHandler
    public User(CreateUserCommand command) {
        // 业务规则验证
        validateUserCreation(command);

        // 应用事件
        AggregateLifecycle.apply(new UserCreatedEvent(
                command.userId(),
                command.username(),
                command.email(),
                command.hashedPassword(),
                command.fullName(),
                command.role()
        ));
    }

    /**
     * 处理更新用户命令
     *
     * @param command 更新用户命令
     */
    @CommandHandler
    public void handle(UpdateUserCommand command) {
        // 业务规则验证
        if (this.status == UserStatus.LOCKED) {
            throw new BusinessException("USER_LOCKED", "用户已被锁定，无法更新信息");
        }

        if (command.email() != null && !EMAIL_PATTERN.matcher(command.email()).matches()) {
            throw new BusinessException("INVALID_EMAIL", "邮箱格式不正确");
        }

        // 应用事件
        AggregateLifecycle.apply(new UserUpdatedEvent(
                command.userId(),
                command.email(),
                command.fullName()
        ));
    }

    /**
     * 处理激活用户命令
     *
     * @param command 激活用户命令
     */
    @CommandHandler
    public void handle(ActivateUserCommand command) {
        if (this.status == UserStatus.ACTIVE) {
            throw new BusinessException("USER_ALREADY_ACTIVE", "用户已经是激活状态");
        }

        // 应用事件
        AggregateLifecycle.apply(new UserActivatedEvent(command.userId()));
    }

    /**
     * 处理停用用户命令
     *
     * @param command 停用用户命令
     */
    @CommandHandler
    public void handle(DeactivateUserCommand command) {
        if (this.status == UserStatus.INACTIVE) {
            throw new BusinessException("USER_ALREADY_INACTIVE", "用户已经是非激活状态");
        }

        if (this.status == UserStatus.LOCKED) {
            throw new BusinessException("USER_LOCKED", "用户已被锁定，无法停用");
        }

        // 应用事件
        AggregateLifecycle.apply(new UserDeactivatedEvent(command.userId()));
    }

    /**
     * 处理修改密码命令
     *
     * @param command 修改密码命令
     */
    @CommandHandler
    public void handle(ChangePasswordCommand command) {
        if (this.status != UserStatus.ACTIVE) {
            throw new BusinessException("USER_NOT_ACTIVE", "只有激活状态的用户才能修改密码");
        }

        // 应用事件
        AggregateLifecycle.apply(new PasswordChangedEvent(
                command.userId(),
                command.newHashedPassword()
        ));
    }

    /**
     * 处理用户创建事件
     *
     * @param event 用户创建事件
     */
    @EventSourcingHandler
    public void on(UserCreatedEvent event) {
        this.userId = event.userId();
        this.username = event.username();
        this.email = event.email();
        this.hashedPassword = event.hashedPassword();
        this.fullName = event.fullName();
        this.role = event.role();
        this.status = UserStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * 处理用户更新事件
     *
     * @param event 用户更新事件
     */
    @EventSourcingHandler
    public void on(UserUpdatedEvent event) {
        if (event.email() != null) {
            this.email = event.email();
        }
        if (event.fullName() != null) {
            this.fullName = event.fullName();
        }
    }

    /**
     * 处理用户激活事件
     *
     * @param event 用户激活事件
     */
    @EventSourcingHandler
    public void on(UserActivatedEvent event) {
        this.status = UserStatus.ACTIVE;
    }

    /**
     * 处理用户停用事件
     *
     * @param event 用户停用事件
     */
    @EventSourcingHandler
    public void on(UserDeactivatedEvent event) {
        this.status = UserStatus.INACTIVE;
    }

    /**
     * 处理密码修改事件
     *
     * @param event 密码修改事件
     */
    @EventSourcingHandler
    public void on(PasswordChangedEvent event) {
        this.hashedPassword = event.newHashedPassword();
    }

    /**
     * 验证用户创建的业务规则
     */
    private void validateUserCreation(CreateUserCommand command) {
        if (command.username() == null || command.username().trim().isEmpty()) {
            throw new BusinessException("INVALID_USERNAME", "用户名不能为空");
        }

        if (!USERNAME_PATTERN.matcher(command.username()).matches()) {
            throw new BusinessException("INVALID_USERNAME", "用户名格式不正确，只能包含字母、数字和下划线，长度3-20位");
        }

        if (command.email() == null || !EMAIL_PATTERN.matcher(command.email()).matches()) {
            throw new BusinessException("INVALID_EMAIL", "邮箱格式不正确");
        }

        if (command.hashedPassword() == null || command.hashedPassword().trim().isEmpty()) {
            throw new BusinessException("INVALID_PASSWORD", "密码不能为空");
        }

        if (command.fullName() == null || command.fullName().trim().isEmpty()) {
            throw new BusinessException("INVALID_FULL_NAME", "姓名不能为空");
        }

        if (command.role() == null) {
            throw new BusinessException("INVALID_ROLE", "用户角色不能为空");
        }
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public String getFullName() {
        return fullName;
    }

    public UserRole getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }
}