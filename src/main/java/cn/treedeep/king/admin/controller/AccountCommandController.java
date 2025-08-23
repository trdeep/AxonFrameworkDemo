package cn.treedeep.king.admin.controller;

import cn.treedeep.king.admin.command.*;
import cn.treedeep.king.admin.dto.request.CreateAccountRequest;
import cn.treedeep.king.admin.dto.request.DepositRequest;
import cn.treedeep.king.admin.dto.request.WithdrawRequest;
import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * 账户命令控制器
 * 
 * 负责处理所有的写操作（命令），包括创建账户、存款、取款、冻结和激活账户。
 * 这是 CQRS 架构中的命令侧入口。
 */
@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "*")
public class AccountCommandController {

    private static final Logger logger = LoggerFactory.getLogger(AccountCommandController.class);

    private final CommandGateway commandGateway;

    public AccountCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    /**
     * 创建账户
     * 
     * @param request 创建账户请求
     * @return 账户ID
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<String>> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        logger.info("接收到创建账户请求: {}", request);
        
        String accountId = UUID.randomUUID().toString();
        CreateAccountCommand command = new CreateAccountCommand(
                accountId,
                request.getAccountNumber(),
                request.getHolderName(),
                request.getInitialDeposit()
        );

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("账户创建成功，ID: {}", accountId);
                    return ResponseEntity.status(HttpStatus.CREATED).body(accountId);
                })
                .exceptionally(throwable -> {
                    logger.error("创建账户失败: {}", throwable.getMessage());
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("创建账户失败: " + throwable.getMessage());
                });
    }

    /**
     * 存款
     * 
     * @param accountId 账户ID
     * @param request 存款请求
     * @return 操作结果
     */
    @PostMapping("/{accountId}/deposit")
    public CompletableFuture<ResponseEntity<String>> deposit(@PathVariable String accountId, 
                                                           @Valid @RequestBody DepositRequest request) {
        logger.info("接收到存款请求，账户ID: {}, 金额: {}", accountId, request.getAmount());
        
        DepositMoneyCommand command = new DepositMoneyCommand(accountId, request.getAmount());

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("存款成功，账户ID: {}, 金额: {}", accountId, request.getAmount());
                    return ResponseEntity.ok("存款成功");
                })
                .exceptionally(throwable -> {
                    logger.error("存款失败: {}", throwable.getMessage());
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("存款失败: " + throwable.getMessage());
                });
    }

    /**
     * 取款
     * 
     * @param accountId 账户ID
     * @param request 取款请求
     * @return 操作结果
     */
    @PostMapping("/{accountId}/withdraw")
    public CompletableFuture<ResponseEntity<String>> withdraw(@PathVariable String accountId, 
                                                            @Valid @RequestBody WithdrawRequest request) {
        logger.info("接收到取款请求，账户ID: {}, 金额: {}", accountId, request.getAmount());
        
        WithdrawMoneyCommand command = new WithdrawMoneyCommand(accountId, request.getAmount());

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("取款成功，账户ID: {}, 金额: {}", accountId, request.getAmount());
                    return ResponseEntity.ok("取款成功");
                })
                .exceptionally(throwable -> {
                    logger.error("取款失败: {}", throwable.getMessage());
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("取款失败: " + throwable.getMessage());
                });
    }

    /**
     * 冻结账户
     * 
     * @param accountId 账户ID
     * @return 操作结果
     */
    @PostMapping("/{accountId}/freeze")
    public CompletableFuture<ResponseEntity<String>> freezeAccount(@PathVariable String accountId) {
        logger.info("接收到冻结账户请求，账户ID: {}", accountId);
        
        FreezeAccountCommand command = new FreezeAccountCommand(accountId);

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("冻结账户成功，账户ID: {}", accountId);
                    return ResponseEntity.ok("账户冻结成功");
                })
                .exceptionally(throwable -> {
                    logger.error("冻结账户失败: {}", throwable.getMessage());
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("冻结账户失败: " + throwable.getMessage());
                });
    }

    /**
     * 激活账户
     * 
     * @param accountId 账户ID
     * @return 操作结果
     */
    @PostMapping("/{accountId}/activate")
    public CompletableFuture<ResponseEntity<String>> activateAccount(@PathVariable String accountId) {
        logger.info("接收到激活账户请求，账户ID: {}", accountId);
        
        ActivateAccountCommand command = new ActivateAccountCommand(accountId);

        return commandGateway.send(command)
                .thenApply(result -> {
                    logger.info("激活账户成功，账户ID: {}", accountId);
                    return ResponseEntity.ok("账户激活成功");
                })
                .exceptionally(throwable -> {
                    logger.error("激活账户失败: {}", throwable.getMessage());
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("激活账户失败: " + throwable.getMessage());
                });
    }
}