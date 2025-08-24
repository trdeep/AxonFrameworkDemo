package cn.treedeep.king.admin.module.user.interfaces.web;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserRole;
import cn.treedeep.king.admin.module.user.domain.aggregate.UserStatus;
import cn.treedeep.king.admin.module.user.domain.command.*;
import cn.treedeep.king.admin.module.user.domain.query.*;
import cn.treedeep.king.admin.module.user.infrastructure.entity.UserSummary;
import cn.treedeep.king.admin.module.user.interfaces.dto.request.*;
import cn.treedeep.king.admin.module.user.interfaces.dto.response.UserResponse;
import cn.treedeep.king.admin.shared.common.ApiResponse;
import cn.treedeep.king.admin.shared.exception.BusinessException;
import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    public UserController(CommandGateway commandGateway, QueryGateway queryGateway) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
    }

    /**
     * 创建用户
     *
     * @param request 创建用户请求
     * @return 统一API响应格式，包含用户ID
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<ApiResponse<String>>> createUser(@Valid @RequestBody CreateUserRequest request) {
        logger.info("创建用户请求: {}", request);

        String userId = UUID.randomUUID().toString();
        String hashedPassword = hashPassword(request.password()); // 实际项目中应使用安全的密码哈希算法

        CreateUserCommand command = new CreateUserCommand(
                userId,
                request.username(),
                request.email(),
                hashedPassword,
                request.fullName(),
                request.role()
        );

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("用户创建成功，用户ID: {}", userId);
                    return ResponseEntity.status(HttpStatus.CREATED)
                            .body(ApiResponse.success(userId, "用户创建成功"));
                })
                .exceptionally(throwable -> {
                    logger.error("创建用户失败", throwable);
                    if (throwable.getCause() instanceof BusinessException be) {
                        return ResponseEntity.badRequest()
                                .body(ApiResponse.badRequest(be.getMessage()));
                    }
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(ApiResponse.error("创建用户失败"));
                });
    }

    /**
     * 更新用户信息
     *
     * @param userId  用户ID
     * @param request 更新用户请求
     * @return 操作结果
     */
    @PutMapping("/{userId}")
    public CompletableFuture<ResponseEntity<String>> updateUser(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserRequest request) {
        logger.info("更新用户请求: userId={}, request={}", userId, request);

        UpdateUserCommand command = new UpdateUserCommand(
                userId,
                request.email(),
                request.fullName()
        );

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("用户更新成功，用户ID: {}", userId);
                    return ResponseEntity.ok("用户更新成功");
                })
                .exceptionally(throwable -> {
                    logger.error("更新用户失败", throwable);
                    if (throwable.getCause() instanceof BusinessException) {
                        throw (BusinessException) throwable.getCause();
                    }
                    throw new BusinessException("UPDATE_USER_FAILED", "更新用户失败");
                });
    }

    /**
     * 激活用户
     *
     * @param userId 用户ID
     * @return 操作结果
     */
    @PostMapping("/{userId}/activate")
    public CompletableFuture<ResponseEntity<String>> activateUser(@PathVariable String userId) {
        logger.info("激活用户请求: userId={}", userId);

        ActivateUserCommand command = new ActivateUserCommand(userId);

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("用户激活成功，用户ID: {}", userId);
                    return ResponseEntity.ok("用户激活成功");
                })
                .exceptionally(throwable -> {
                    logger.error("激活用户失败", throwable);
                    if (throwable.getCause() instanceof BusinessException) {
                        throw (BusinessException) throwable.getCause();
                    }
                    throw new BusinessException("ACTIVATE_USER_FAILED", "激活用户失败");
                });
    }

    /**
     * 停用用户
     *
     * @param userId 用户ID
     * @return 操作结果
     */
    @PostMapping("/{userId}/deactivate")
    public CompletableFuture<ResponseEntity<String>> deactivateUser(@PathVariable String userId) {
        logger.info("停用用户请求: userId={}", userId);

        DeactivateUserCommand command = new DeactivateUserCommand(userId);

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("用户停用成功，用户ID: {}", userId);
                    return ResponseEntity.ok("用户停用成功");
                })
                .exceptionally(throwable -> {
                    logger.error("停用用户失败", throwable);
                    if (throwable.getCause() instanceof BusinessException) {
                        throw (BusinessException) throwable.getCause();
                    }
                    throw new BusinessException("DEACTIVATE_USER_FAILED", "停用用户失败");
                });
    }

    /**
     * 修改密码
     *
     * @param userId  用户ID
     * @param request 修改密码请求
     * @return 操作结果
     */
    @PostMapping("/{userId}/change-password")
    public CompletableFuture<ResponseEntity<String>> changePassword(
            @PathVariable String userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        logger.info("修改密码请求: userId={}", userId);

        String hashedPassword = hashPassword(request.newPassword());
        ChangePasswordCommand command = new ChangePasswordCommand(userId, hashedPassword);

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("密码修改成功，用户ID: {}", userId);
                    return ResponseEntity.ok("密码修改成功");
                })
                .exceptionally(throwable -> {
                    logger.error("修改密码失败", throwable);
                    if (throwable.getCause() instanceof BusinessException) {
                        throw (BusinessException) throwable.getCause();
                    }
                    throw new BusinessException("CHANGE_PASSWORD_FAILED", "修改密码失败");
                });
    }

    /**
     * 根据ID查找用户
     *
     * @param userId 用户ID
     * @return 统一API响应格式，包含用户信息
     */
    @GetMapping("/{userId}")
    public CompletableFuture<ResponseEntity<ApiResponse<UserResponse>>> getUserById(@PathVariable String userId) {
        logger.info("查找用户请求: userId={}", userId);

        return queryGateway.query(
                new FindUserQuery(userId),
                ResponseTypes.instanceOf(UserSummary.class)
        ).thenApply(userSummary -> {
            if (userSummary != null) {
                ApiResponse<UserResponse> successResponse = ApiResponse.success(
                        UserResponse.from(userSummary), "查询用户成功"
                );
                return ResponseEntity.ok(successResponse);
            } else {
                ApiResponse<UserResponse> notFoundResponse = ApiResponse.notFound("用户不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse);
            }
        }).exceptionally(throwable -> {
            logger.error("查询用户失败", throwable);
            ApiResponse<UserResponse> errorResponse = ApiResponse.error("查询用户失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        });
    }

    /**
     * 获取所有用户
     *
     * @return 用户列表
     */
    @GetMapping
    public CompletableFuture<ResponseEntity<List<UserResponse>>> getAllUsers() {
        logger.info("查找所有用户请求");

        return queryGateway.query(
                new FindAllUsersQuery(),
                ResponseTypes.multipleInstancesOf(UserSummary.class)
        ).thenApply(users -> {
            List<UserResponse> userResponses = users.stream()
                    .map(UserResponse::from)
                    .toList();
            return ResponseEntity.ok(userResponses);
        });
    }

    /**
     * 根据状态查找用户
     *
     * @param status 用户状态
     * @return 用户列表
     */
    @GetMapping("/by-status/{status}")
    public CompletableFuture<ResponseEntity<List<UserResponse>>> getUsersByStatus(@PathVariable UserStatus status) {
        logger.info("按状态查找用户请求: status={}", status);

        return queryGateway.query(
                new FindUsersByStatusQuery(status),
                ResponseTypes.multipleInstancesOf(UserSummary.class)
        ).thenApply(users -> {
            List<UserResponse> userResponses = users.stream()
                    .map(UserResponse::from)
                    .toList();
            return ResponseEntity.ok(userResponses);
        });
    }

    /**
     * 根据角色查找用户
     *
     * @param role 用户角色
     * @return 用户列表
     */
    @GetMapping("/by-role/{role}")
    public CompletableFuture<ResponseEntity<List<UserResponse>>> getUsersByRole(@PathVariable UserRole role) {
        logger.info("按角色查找用户请求: role={}", role);

        return queryGateway.query(
                new FindUsersByRoleQuery(role),
                ResponseTypes.multipleInstancesOf(UserSummary.class)
        ).thenApply(users -> {
            List<UserResponse> userResponses = users.stream()
                    .map(UserResponse::from)
                    .toList();
            return ResponseEntity.ok(userResponses);
        });
    }

    /**
     * 简单的密码哈希方法（生产环境应使用BCrypt等安全算法）
     *
     * @param password 原始密码
     * @return 哈希后的密码
     */
    private String hashPassword(String password) {
        // 这里使用简单的实现，生产环境应使用BCrypt、Argon2等安全算法
        return "hashed_" + password;
    }
}
