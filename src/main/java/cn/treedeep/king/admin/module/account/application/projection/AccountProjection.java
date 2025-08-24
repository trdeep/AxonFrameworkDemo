package cn.treedeep.king.admin.module.account.application.projection;

import cn.treedeep.king.admin.module.account.application.dto.response.AccountEventHistoryDto;
import cn.treedeep.king.admin.module.account.domain.aggregate.AccountStatus;
import cn.treedeep.king.admin.module.account.domain.command.CreateAccountCommand;
import cn.treedeep.king.admin.shared.common.PageResponse;
import cn.treedeep.king.admin.module.account.infrastructure.entity.AccountSummary;
import cn.treedeep.king.admin.module.account.infrastructure.entity.TransactionEntry;
import cn.treedeep.king.admin.module.account.domain.event.*;
import cn.treedeep.king.admin.module.account.domain.query.*;
import cn.treedeep.king.admin.module.account.infrastructure.repository.AccountSummaryRepository;
import cn.treedeep.king.admin.module.account.infrastructure.repository.TransactionEntryRepository;
import cn.treedeep.king.admin.module.user.domain.event.UserCreatedEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DomainEventMessage;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.queryhandling.QueryHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.stream.Collectors;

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
    private final CommandGateway commandGateway;
    private final EventStore eventStore;
    private final ObjectMapper objectMapper;

    public AccountProjection(AccountSummaryRepository accountSummaryRepository,
                           TransactionEntryRepository transactionEntryRepository,
                           CommandGateway commandGateway,
                           EventStore eventStore,
                           ObjectMapper objectMapper) {
        this.accountSummaryRepository = accountSummaryRepository;
        this.transactionEntryRepository = transactionEntryRepository;
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
        this.objectMapper = objectMapper;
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
                event.userId(),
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
     * 处理用户创建事件 - 跨模块通信
     * 当用户创建时，自动为用户创建一个默认账户
     *
     * @param event 用户创建事件
     */
    @EventHandler
    public void on(UserCreatedEvent event) {
        logger.info("处理用户创建事件，为用户自动创建账户: {}", event);

        try {
            // 生成账户ID和账户号
            String accountId = java.util.UUID.randomUUID().toString();
            String accountNumber = "ACC" + System.currentTimeMillis(); // 简单的账户号生成规则

            // 发送创建账户命令
            CreateAccountCommand createAccountCommand = new CreateAccountCommand(
                    accountId,
                    accountNumber,
                    event.fullName(), // 使用用户全名作为持卡人姓名
                    event.userId(),   // 关联用户ID
                    java.math.BigDecimal.ZERO // 初始余额为0
            );

            commandGateway.sendAndWait(createAccountCommand);
            logger.info("成功为用户 {} 创建账户 {}", event.userId(), accountId);

        } catch (Exception e) {
            logger.error("为用户 {} 创建账户失败: {}", event.userId(), e.getMessage(), e);
            // 注意：在实际生产环境中，这里可能需要更复杂的错误处理，
            // 比如发布补偿事件或者重试机制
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
     * 处理按用户ID查找账户查询
     *
     * @param query 按用户ID查找账户查询
     * @return 账户摘要列表
     */
    @QueryHandler
    public List<AccountSummary> handle(FindAccountsByUserQuery query) {
        logger.info("处理按用户ID查找账户查询: {}", query);
        return accountSummaryRepository.findByUserId(query.userId());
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
    public PageResponse handle(FindTransactionHistoryPageQuery query) {
        logger.info("处理分页查找交易历史查询: {}", query);

        cn.treedeep.king.admin.shared.common.PageRequest pageRequest = query.pageRequest();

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

    /**
     * 处理账户事件历史查询
     *
     * @param query 账户事件历史查询
     * @return 事件历史列表
     */
    @QueryHandler
    public List handle(FindAccountEventHistoryQuery query) {
        logger.info("处理账户事件历史查询: accountId={}", query.accountId());

        try {
            // 从事件存储中读取该聚合的所有事件
            List<? extends DomainEventMessage<?>> events = eventStore
                    .readEvents(query.accountId())
                    .asStream()
                    .toList();

            logger.info("找到 {} 个事件用于账户 {}", events.size(), query.accountId());

            // 转换为响应对象
            return events.stream()
                    .map(this::convertToEventHistoryDto)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("查询账户事件历史失败: accountId={}", query.accountId(), e);
            throw new RuntimeException("查询事件历史失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将领域事件消息转换为事件历史DTO
     *
     * @param event 领域事件消息
     * @return 事件历史DTO
     */
    private AccountEventHistoryDto convertToEventHistoryDto(DomainEventMessage<?> event) {
        try {
            // 将事件负载转换为Map
            Map<String, Object> eventPayload = objectMapper.convertValue(
                    event.getPayload(),
                    objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class)
            );

            // 提取元数据
            Map<String, String> eventMetadata = event.getMetaData().entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            entry -> entry.getValue() != null ? entry.getValue().toString() : null
                    ));

            return new AccountEventHistoryDto(
                    event.getIdentifier(),
                    event.getAggregateIdentifier(),
                    event.getPayloadType().getSimpleName(),
                    event.getSequenceNumber(),
                    event.getTimestamp(),
                    eventPayload,
                    eventMetadata
            );

        } catch (Exception e) {
            logger.warn("转换事件响应失败，使用默认格式: eventType={}",
                    event.getPayloadType().getSimpleName(), e);

            // 降级处理
            return new AccountEventHistoryDto(
                    event.getIdentifier(),
                    event.getAggregateIdentifier(),
                    event.getPayloadType().getSimpleName(),
                    event.getSequenceNumber(),
                    event.getTimestamp(),
                    Map.of("payload", event.getPayload().toString()),
                    Map.of()
            );
        }
    }
}
