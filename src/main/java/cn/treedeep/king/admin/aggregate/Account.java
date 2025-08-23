package cn.treedeep.king.admin.aggregate;

import cn.treedeep.king.admin.command.*;
import cn.treedeep.king.admin.event.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

/**
 * 账户聚合
 *
 * 聚合是 CQRS 架构中的核心概念，它封装了业务逻辑和状态。
 * 聚合通过处理命令（Command）产生事件（Event），并通过事件来维护自身状态。
 */
@Aggregate
public class Account {

    @AggregateIdentifier
    private String accountId;
    private String accountNumber;
    private String holderName;
    private BigDecimal balance;
    private AccountStatus status;

    /**
     * 默认构造函数，Axon 需要
     */
    public Account() {
    }

    /**
     * 处理创建账户命令
     *
     * @param command 创建账户命令
     */
    @CommandHandler
    public Account(CreateAccountCommand command) {
        // 业务规则验证
        if (command.initialDeposit().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("初始存款金额不能为负数");
        }

        // 应用事件
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.accountId(),
                command.accountNumber(),
                command.holderName(),
                command.initialDeposit()
        ));
    }

    /**
     * 处理存款命令
     *
     * @param command 存款命令
     */
    @CommandHandler
    public void handle(DepositMoneyCommand command) {
        // 业务规则验证
        if (command.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("存款金额必须大于0");
        }

        // 计算新余额
        BigDecimal newBalance = this.balance.add(command.amount());

        // 应用事件
        AggregateLifecycle.apply(new MoneyDepositedEvent(
                command.accountId(),
                command.amount(),
                newBalance
        ));
    }

    /**
     * 处理取款命令
     *
     * @param command 取款命令
     */
    @CommandHandler
    public void handle(WithdrawMoneyCommand command) {
        // 业务规则验证
        if (command.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("取款金额必须大于0");
        }

        if (this.status == AccountStatus.FROZEN) {
            throw new IllegalStateException("账户已冻结，无法取款");
        }

        if (this.balance.compareTo(command.amount()) < 0) {
            throw new IllegalStateException("余额不足");
        }

        // 计算新余额
        BigDecimal newBalance = this.balance.subtract(command.amount());

        // 应用事件
        AggregateLifecycle.apply(new MoneyWithdrawnEvent(
                command.accountId(),
                command.amount(),
                newBalance
        ));
    }

    /**
     * 处理冻结账户命令
     *
     * @param command 冻结账户命令
     */
    @CommandHandler
    public void handle(FreezeAccountCommand command) {
        if (this.status == AccountStatus.FROZEN) {
            throw new IllegalStateException("账户已经是冻结状态");
        }

        // 应用事件
        AggregateLifecycle.apply(new AccountFrozenEvent(command.accountId()));
    }

    /**
     * 处理激活账户命令
     *
     * @param command 激活账户命令
     */
    @CommandHandler
    public void handle(ActivateAccountCommand command) {
        if (this.status == AccountStatus.ACTIVE) {
            throw new IllegalStateException("账户已经是激活状态");
        }

        // 应用事件
        AggregateLifecycle.apply(new AccountActivatedEvent(command.accountId()));
    }

    /**
     * 处理账户创建事件
     *
     * @param event 账户创建事件
     */
    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.accountId();
        this.accountNumber = event.accountNumber();
        this.holderName = event.holderName();
        this.balance = event.initialBalance();
        this.status = AccountStatus.ACTIVE;
    }

    /**
     * 处理存款事件
     *
     * @param event 存款事件
     */
    @EventSourcingHandler
    public void on(MoneyDepositedEvent event) {
        this.balance = event.newBalance();
    }

    /**
     * 处理取款事件
     *
     * @param event 取款事件
     */
    @EventSourcingHandler
    public void on(MoneyWithdrawnEvent event) {
        this.balance = event.newBalance();
    }

    /**
     * 处理账户冻结事件
     *
     * @param event 账户冻结事件
     */
    @EventSourcingHandler
    public void on(AccountFrozenEvent event) {
        this.status = AccountStatus.FROZEN;
    }

    /**
     * 处理账户激活事件
     *
     * @param event 账户激活事件
     */
    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        this.status = AccountStatus.ACTIVE;
    }

    // Getters
    public String getAccountId() {
        return accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }
}
