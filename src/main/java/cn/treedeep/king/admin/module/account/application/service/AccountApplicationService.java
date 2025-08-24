package cn.treedeep.king.admin.module.account.application.service;

import cn.treedeep.king.admin.module.account.domain.command.WithdrawMoneyCommand;
import cn.treedeep.king.admin.module.account.infrastructure.entity.AccountSummary;
import cn.treedeep.king.admin.module.account.infrastructure.repository.AccountSummaryRepository;
import cn.treedeep.king.admin.module.user.domain.query.VerifyUserPasswordQuery;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * 账户应用服务
 * 
 * 处理需要跨模块通信的复杂业务逻辑，比如取款时的密码验证
 */
@Service
public class AccountApplicationService {

    private static final Logger logger = LoggerFactory.getLogger(AccountApplicationService.class);

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final AccountSummaryRepository accountSummaryRepository;

    public AccountApplicationService(CommandGateway commandGateway,
                                   QueryGateway queryGateway,
                                   AccountSummaryRepository accountSummaryRepository) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.accountSummaryRepository = accountSummaryRepository;
    }

    /**
     * 执行取款操作，包含密码验证
     *
     * @param accountId 账户ID
     * @param amount 取款金额
     * @param userPassword 用户密码
     * @return 取款结果
     */
    public CompletableFuture<String> withdrawMoney(String accountId, BigDecimal amount, String userPassword) {
        logger.info("开始执行取款操作: accountId={}, amount={}", accountId, amount);

        return findUserIdByAccountId(accountId)
                .thenCompose(userId -> verifyUserPassword(userId, userPassword))
                .thenCompose(isValid -> {
                    if (!isValid) {
                        throw new IllegalArgumentException("用户密码验证失败");
                    }
                    
                    // 密码验证成功，执行取款命令
                    WithdrawMoneyCommand command = new WithdrawMoneyCommand(accountId, amount, userPassword);
                    return commandGateway.send(command);
                })
                .thenApply(result -> {
                    logger.info("取款操作成功完成: accountId={}, amount={}", accountId, amount);
                    return "取款成功";
                })
                .exceptionally(throwable -> {
                    logger.error("取款操作失败: accountId={}, amount={}, error={}", 
                               accountId, amount, throwable.getMessage());
                    throw new RuntimeException("取款失败: " + throwable.getMessage(), throwable);
                });
    }

    /**
     * 根据账户ID查找用户ID
     */
    private CompletableFuture<String> findUserIdByAccountId(String accountId) {
        return CompletableFuture.supplyAsync(() -> {
            Optional<AccountSummary> accountOpt = accountSummaryRepository.findById(accountId);
            if (accountOpt.isEmpty()) {
                throw new IllegalArgumentException("账户不存在: " + accountId);
            }
            return accountOpt.get().getUserId();
        });
    }

    /**
     * 验证用户密码 - 跨模块通信
     */
    private CompletableFuture<Boolean> verifyUserPassword(String userId, String userPassword) {
        VerifyUserPasswordQuery query = new VerifyUserPasswordQuery(userId, userPassword);
        return queryGateway.query(query, Boolean.class);
    }
}