package cn.treedeep.king.admin.module.account.interfaces.web;

import cn.treedeep.king.admin.shared.common.PageRequest;
import cn.treedeep.king.admin.module.account.interfaces.dto.response.AccountResponse;
import cn.treedeep.king.admin.shared.common.PageResponse;
import cn.treedeep.king.admin.module.account.interfaces.dto.response.TransactionResponse;
import cn.treedeep.king.admin.module.account.infrastructure.entity.AccountSummary;
import cn.treedeep.king.admin.module.account.infrastructure.entity.TransactionEntry;
import cn.treedeep.king.admin.module.account.domain.query.*;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 账户查询控制器
 */
@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "*")
public class AccountQueryController {

    private static final Logger logger = LoggerFactory.getLogger(AccountQueryController.class);

    private final QueryGateway queryGateway;

    public AccountQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    /**
     * 获取所有账户
     *
     * @return 账户列表
     */
    @GetMapping
    public CompletableFuture<ResponseEntity<List<AccountResponse>>> getAllAccounts() {
        logger.info("接收到查询所有账户请求");

        return queryGateway.query(
                new FindAllAccountsQuery(),
                ResponseTypes.multipleInstancesOf(AccountSummary.class)
        ).thenApply(accounts -> {
            List<AccountResponse> responses = accounts.stream()
                    .map(AccountResponse::from)
                    .collect(Collectors.toList());
            logger.info("查询到 {} 个账户", responses.size());
            return ResponseEntity.ok(responses);
        }).exceptionally(throwable -> {
            logger.error("查询所有账户失败: {}", throwable.getMessage());
            return ResponseEntity.internalServerError().build();
        });
    }

    /**
     * 获取账户详情
     *
     * @param accountId 账户ID
     * @return 账户详情
     */
    @GetMapping("/{accountId}")
    public CompletableFuture<ResponseEntity<AccountResponse>> getAccount(@PathVariable String accountId) {
        logger.info("接收到查询账户请求，账户ID: {}", accountId);

        CompletableFuture<ResponseEntity<AccountResponse>> result = new CompletableFuture<>();

        queryGateway.query(
                new FindAccountQuery(accountId),
                ResponseTypes.instanceOf(AccountSummary.class)
        ).thenAccept(account -> {
            if (account != null) {
                AccountResponse response = AccountResponse.from(account);
                logger.info("查询到账户信息: {}", response.getAccountNumber());
                result.complete(ResponseEntity.ok(response));
            } else {
                logger.warn("未找到账户，ID: {}", accountId);
                result.complete(ResponseEntity.notFound().build());
            }
        }).exceptionally(throwable -> {
            logger.error("查询账户失败: {}", throwable.getMessage());
            result.complete(ResponseEntity.internalServerError().build());
            return null;
        });

        return result;
    }

    /**
     * 获取交易历史
     *
     * @param accountId 账户ID
     * @return 交易历史列表
     */
    @GetMapping("/{accountId}/transactions")
    public CompletableFuture<ResponseEntity<List<TransactionResponse>>> getTransactionHistory(@PathVariable String accountId) {
        logger.info("接收到查询交易历史请求，账户ID: {}", accountId);

        return queryGateway.query(
                new FindTransactionHistoryQuery(accountId),
                ResponseTypes.multipleInstancesOf(TransactionEntry.class)
        ).thenApply(transactions -> {
            List<TransactionResponse> responses = transactions.stream()
                    .map(TransactionResponse::from)
                    .collect(Collectors.toList());
            logger.info("查询到 {} 条交易记录", responses.size());
            return ResponseEntity.ok(responses);
        }).exceptionally(throwable -> {
            logger.error("查询交易历史失败: {}", throwable.getMessage());
            return ResponseEntity.internalServerError().build();
        });
    }

    /**
     * 分页查询所有账户
     *
     * @param page 页码，从0开始
     * @param size 每页大小，默认10
     * @param sort 排序字段，默认createdAt
     * @param direction 排序方向，默认desc
     * @return 分页账户列表
     */
    @GetMapping("/page")
    public CompletableFuture<ResponseEntity<PageResponse<AccountResponse>>> getAllAccountsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        logger.info("接收到分页查询所有账户请求: page={}, size={}, sort={}, direction={}",
                   page, size, sort, direction);

        return queryGateway.query(
                new FindAllAccountsPageQuery(page, size, sort, direction),
                ResponseTypes.instanceOf(PageResponse.class)
        ).thenApply(pageResponse -> {
            // 转换为 AccountResponse
            @SuppressWarnings("unchecked")
            PageResponse<AccountSummary> accountPage = (PageResponse<AccountSummary>) pageResponse;

            List<AccountResponse> responses = accountPage.getContent().stream()
                    .map(AccountResponse::from)
                    .collect(Collectors.toList());

            PageResponse<AccountResponse> result = new PageResponse<>(
                responses,
                accountPage.getPage(),
                accountPage.getSize(),
                accountPage.getTotalElements()
            );

            logger.info("分页查询结果: 当前页={}, 每页大小={}, 总记录数={}, 总页数={}",
                       result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());

            return ResponseEntity.ok(result);
        }).exceptionally(throwable -> {
            logger.error("分页查询所有账户失败: {}", throwable.getMessage());
            return ResponseEntity.internalServerError().build();
        });
    }

    /**
     * 分页查询交易历史
     *
     * @param accountId 账户ID
     * @param page 页码，从0开始
     * @param size 每页大小，默认10
     * @param sort 排序字段，默认timestamp
     * @param direction 排序方向，默认desc
     * @return 分页交易历史列表
     */
    @GetMapping("/{accountId}/transactions/page")
    public CompletableFuture<ResponseEntity<PageResponse<TransactionResponse>>> getTransactionHistoryPage(
            @PathVariable String accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "timestamp") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        logger.info("接收到分页查询交易历史请求: accountId={}, page={}, size={}, sort={}, direction={}",
                   accountId, page, size, sort, direction);

        PageRequest pageRequest = new PageRequest(page, size, sort, direction);

        return queryGateway.query(
                new FindTransactionHistoryPageQuery(accountId, pageRequest),
                ResponseTypes.instanceOf(PageResponse.class)
        ).thenApply(pageResponse -> {
            // 转换为 TransactionResponse
            @SuppressWarnings("unchecked")
            PageResponse<TransactionEntry> transactionPage = (PageResponse<TransactionEntry>) pageResponse;

            List<TransactionResponse> responses = transactionPage.getContent().stream()
                    .map(TransactionResponse::from)
                    .collect(Collectors.toList());

            PageResponse<TransactionResponse> result = new PageResponse<>(
                responses,
                transactionPage.getPage(),
                transactionPage.getSize(),
                transactionPage.getTotalElements()
            );

            logger.info("分页查询交易历史结果: 当前页={}, 每页大小={}, 总记录数={}, 总页数={}",
                       result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());

            return ResponseEntity.ok(result);
        }).exceptionally(throwable -> {
            logger.error("分页查询交易历史失败: {}", throwable.getMessage());
            return ResponseEntity.internalServerError().build();
        });
    }
}
