package cn.treedeep.king.admin.aggregate;

import cn.treedeep.king.admin.command.*;
import cn.treedeep.king.admin.event.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Account 聚合单元测试
 * 
 * 使用 Axon Test Fixture 测试聚合的命令处理和事件产生逻辑
 */
class AccountTest {

    private FixtureConfiguration<Account> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(Account.class);
    }

    @Test
    void testCreateAccount() {
        String accountId = UUID.randomUUID().toString();
        String accountNumber = "ACC001";
        String holderName = "张三";
        BigDecimal initialDeposit = new BigDecimal("1000.00");

        fixture.given()
                .when(new CreateAccountCommand(accountId, accountNumber, holderName, initialDeposit))
                .expectEvents(new AccountCreatedEvent(accountId, accountNumber, holderName, initialDeposit));
    }

    @Test
    void testCreateAccountWithNegativeAmount() {
        String accountId = UUID.randomUUID().toString();
        String accountNumber = "ACC001";
        String holderName = "张三";
        BigDecimal initialDeposit = new BigDecimal("-100.00");

        fixture.given()
                .when(new CreateAccountCommand(accountId, accountNumber, holderName, initialDeposit))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testDepositMoney() {
        String accountId = UUID.randomUUID().toString();
        BigDecimal depositAmount = new BigDecimal("500.00");
        BigDecimal initialBalance = new BigDecimal("1000.00");
        BigDecimal expectedBalance = new BigDecimal("1500.00");

        fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", initialBalance))
                .when(new DepositMoneyCommand(accountId, depositAmount))
                .expectEvents(new MoneyDepositedEvent(accountId, depositAmount, expectedBalance));
    }

    @Test
    void testDepositNegativeAmount() {
        String accountId = UUID.randomUUID().toString();
        BigDecimal initialBalance = new BigDecimal("1000.00");
        BigDecimal negativeAmount = new BigDecimal("-100.00");

        fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", initialBalance))
                .when(new DepositMoneyCommand(accountId, negativeAmount))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testWithdrawMoney() {
        String accountId = UUID.randomUUID().toString();
        BigDecimal withdrawAmount = new BigDecimal("300.00");
        BigDecimal initialBalance = new BigDecimal("1000.00");
        BigDecimal expectedBalance = new BigDecimal("700.00");

        fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", initialBalance))
                .when(new WithdrawMoneyCommand(accountId, withdrawAmount))
                .expectEvents(new MoneyWithdrawnEvent(accountId, withdrawAmount, expectedBalance));
    }

    @Test
    void testWithdrawInsufficientFunds() {
        String accountId = UUID.randomUUID().toString();
        BigDecimal withdrawAmount = new BigDecimal("1500.00");
        BigDecimal initialBalance = new BigDecimal("1000.00");

        fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", initialBalance))
                .when(new WithdrawMoneyCommand(accountId, withdrawAmount))
                .expectException(IllegalStateException.class);
    }

    @Test
    void testWithdrawFromFrozenAccount() {
        String accountId = UUID.randomUUID().toString();
        BigDecimal withdrawAmount = new BigDecimal("300.00");
        BigDecimal initialBalance = new BigDecimal("1000.00");

        fixture.given(
                new AccountCreatedEvent(accountId, "ACC001", "张三", initialBalance),
                new AccountFrozenEvent(accountId)
        )
        .when(new WithdrawMoneyCommand(accountId, withdrawAmount))
        .expectException(IllegalStateException.class);
    }

    @Test
    void testFreezeAccount() {
        String accountId = UUID.randomUUID().toString();
        BigDecimal initialBalance = new BigDecimal("1000.00");

        fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", initialBalance))
                .when(new FreezeAccountCommand(accountId))
                .expectEvents(new AccountFrozenEvent(accountId));
    }

    @Test
    void testActivateAccount() {
        String accountId = UUID.randomUUID().toString();
        BigDecimal initialBalance = new BigDecimal("1000.00");

        fixture.given(
                new AccountCreatedEvent(accountId, "ACC001", "张三", initialBalance),
                new AccountFrozenEvent(accountId)
        )
        .when(new ActivateAccountCommand(accountId))
        .expectEvents(new AccountActivatedEvent(accountId));
    }

    @Test
    void testFreezeAlreadyFrozenAccount() {
        String accountId = UUID.randomUUID().toString();
        BigDecimal initialBalance = new BigDecimal("1000.00");

        fixture.given(
                new AccountCreatedEvent(accountId, "ACC001", "张三", initialBalance),
                new AccountFrozenEvent(accountId)
        )
        .when(new FreezeAccountCommand(accountId))
        .expectException(IllegalStateException.class);
    }

    @Test
    void testActivateAlreadyActiveAccount() {
        String accountId = UUID.randomUUID().toString();
        BigDecimal initialBalance = new BigDecimal("1000.00");

        fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", initialBalance))
                .when(new ActivateAccountCommand(accountId))
                .expectException(IllegalStateException.class);
    }
}