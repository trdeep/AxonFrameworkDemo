package cn.treedeep.king.admin.projection;

import cn.treedeep.king.admin.aggregate.AccountStatus;
import cn.treedeep.king.admin.dto.request.PageRequest;
import cn.treedeep.king.admin.dto.response.PageResponse;
import cn.treedeep.king.admin.entity.AccountSummary;
import cn.treedeep.king.admin.entity.TransactionEntry;
import cn.treedeep.king.admin.event.*;
import cn.treedeep.king.admin.query.*;
import cn.treedeep.king.admin.repository.AccountSummaryRepository;
import cn.treedeep.king.admin.repository.TransactionEntryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 账户投影
 *
 * 投影类负责监听事件并更新查询侧的数据模型。
 * 这是 CQRS 架构中的重要组件，实现了命令侧和查询侧的数据同步。
 */
@Component
public class AccountProjection {

    private static final Logger logger = LoggerFactory.getLogger(AccountProjection.class);

    private final AccountSummaryRepository accountSummaryRepository;
    private final TransactionEntryRepository transactionEntryRepository;

    public AccountProjection(AccountSummaryRepository accountSummaryRepository,
                           TransactionEntryRepository transactionEntryRepository) {
        this.accountSummaryRepository = accountSummaryRepository;
        this.transactionEntryRepository = transactionEntryRepository;
    }

    /**
     * 处理账户创建事件
     *
     * @param event 账户创建事件
     */
    @EventHandler
    public void on(AccountCreatedEvent event) {
        logger.info("处理账户创建事件: {}", event);

        AccountSummary accountSummary = new AccountSummary(
                event.accountId(),
                event.accountNumber(),
                event.holderName(),
                event.initialBalance(),
                AccountStatus.ACTIVE
        );

        accountSummaryRepository.save(accountSummary);

        // 如果有初始存款，记录交易
        if (event.initialBalance().compareTo(java.math.BigDecimal.ZERO) > 0) {
            TransactionEntry transaction = new TransactionEntry(
                    event.accountId(),
                    "INITIAL_DEPOSIT",
                    event.initialBalance(),
                    event.initialBalance(),
                    "账户开户初始存款"
            );
            transactionEntryRepository.save(transaction);
        }
    }

    /**
     * 处理存款事件
     *
     * @param event 存款事件
     */
    @EventHandler
    public void on(MoneyDepositedEvent event) {
        logger.info("处理存款事件: {}", event);

        // 更新账户余额
        Optional<AccountSummary> accountOpt = accountSummaryRepository.findById(event.accountId());
        if (accountOpt.isPresent()) {
            AccountSummary account = accountOpt.get();
            account.updateBalance(event.newBalance());
            accountSummaryRepository.save(account);
        }

        // 记录交易
        TransactionEntry transaction = new TransactionEntry(
                event.accountId(),
                "DEPOSIT",
                event.amount(),
                event.newBalance(),
                "账户存款"
        );
        transactionEntryRepository.save(transaction);
    }

    /**
     * 处理取款事件
     *
     * @param event 取款事件
     */
    @EventHandler
    public void on(MoneyWithdrawnEvent event) {
        logger.info("处理取款事件: {}", event);

        // 更新账户余额
        Optional<AccountSummary> accountOpt = accountSummaryRepository.findById(event.accountId());
        if (accountOpt.isPresent()) {
            AccountSummary account = accountOpt.get();
            account.updateBalance(event.newBalance());
            accountSummaryRepository.save(account);
        }

        // 记录交易
        TransactionEntry transaction = new TransactionEntry(
                event.accountId(),
                "WITHDRAW",
                event.amount(),
                event.newBalance(),
                "账户取款"
        );
        transactionEntryRepository.save(transaction);
    }

    /**
     * 处理账户冻结事件
     *
     * @param event 账户冻结事件
     */
    @EventHandler
    public void on(AccountFrozenEvent event) {
        logger.info("处理账户冻结事件: {}", event);

        Optional<AccountSummary> accountOpt = accountSummaryRepository.findById(event.accountId());
        if (accountOpt.isPresent()) {
            AccountSummary account = accountOpt.get();
            account.updateStatus(AccountStatus.FROZEN);
            accountSummaryRepository.save(account);
        }
    }

    /**
     * 处理账户激活事件
     *
     * @param event 账户激活事件
     */
    @EventHandler
    public void on(AccountActivatedEvent event) {
        logger.info("处理账户激活事件: {}", event);

        Optional<AccountSummary> accountOpt = accountSummaryRepository.findById(event.accountId());
        if (accountOpt.isPresent()) {
            AccountSummary account = accountOpt.get();
            account.updateStatus(AccountStatus.ACTIVE);
            accountSummaryRepository.save(account);
        }
    }

    /**
     * 处理查找账户查询
     *
     * @param query 查找账户查询
     * @return 账户摘要
     */
    @QueryHandler
    public AccountSummary handle(FindAccountQuery query) {
        logger.info("处理查找账户查询: {}", query);
        return accountSummaryRepository.findById(query.accountId()).orElse(null);
    }

    /**
     * 处理查找所有账户查询
     *
     * @param query 查找所有账户查询
     * @return 账户摘要列表
     */
    @QueryHandler
    public List<AccountSummary> handle(FindAllAccountsQuery query) {
        logger.info("处理查找所有账户查询: {}", query);
        return accountSummaryRepository.findAll();
    }

    /**
     * 处理查找交易历史查询
     *
     * @param query 查找交易历史查询
     * @return 交易记录列表
     */
    @QueryHandler
    public List<TransactionEntry> handle(FindTransactionHistoryQuery query) {
        logger.info("处理查找交易历史查询: {}", query);
        return transactionEntryRepository.findByAccountIdOrderByTimestampDesc(query.accountId());
    }

    /**
     * 处理分页查找所有账户查询
     *
     * @param query 分页查找所有账户查询
     * @return 分页账户摘要
     */
    @QueryHandler
    public PageResponse handle(FindAllAccountsPageQuery query) {
        logger.info("处理分页查找所有账户查询: {}", query);


        // 创建 Spring 分页请求
        Sort sort = Sort.by(
            "desc".equalsIgnoreCase(query.direction()) ? Sort.Direction.DESC : Sort.Direction.ASC,
                query.sort() != null ? query.sort() : "createdAt"
        );

        org.springframework.data.domain.PageRequest springPageRequest = org.springframework.data.domain.PageRequest.of(
                query.page(),
                query.size(),
            sort
        );

        // 执行分页查询
        Page<AccountSummary> page = accountSummaryRepository.findAll(springPageRequest);

        // 转换为自定义分页响应
        return new PageResponse<>(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements()
        );
    }

    /**
     * 处理分页查找交易历史查询
     *
     * @param query 分页查找交易历史查询
     * @return 分页交易记录
     */
    @QueryHandler
    public PageResponse<TransactionEntry> handle(FindTransactionHistoryPageQuery query) {
        logger.info("处理分页查找交易历史查询: {}", query);

        cn.treedeep.king.admin.dto.request.PageRequest pageRequest = query.pageRequest();

        // 创建 Spring 分页请求
        Sort sort = Sort.by(
            "desc".equalsIgnoreCase(pageRequest.getDirection()) ? Sort.Direction.DESC : Sort.Direction.ASC,
            pageRequest.getSort() != null ? pageRequest.getSort() : "timestamp"
        );

        org.springframework.data.domain.PageRequest springPageRequest = org.springframework.data.domain.PageRequest.of(
            pageRequest.getPage(),
            pageRequest.getSize(),
            sort
        );

        // 执行分页查询
        Page<TransactionEntry> page = transactionEntryRepository.findByAccountId(query.accountId(), springPageRequest);

        // 转换为自定义分页响应
        return new PageResponse<>(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements()
        );
    }
}
