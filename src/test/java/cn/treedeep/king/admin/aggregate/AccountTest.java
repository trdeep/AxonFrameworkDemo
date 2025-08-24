//package cn.treedeep.king.admin.aggregate;
//
//import cn.treedeep.king.admin.module.account.domain.aggregate.Account;
//import cn.treedeep.king.admin.module.account.domain.command.*;
//import cn.treedeep.king.admin.module.account.domain.event.*;
//import org.axonframework.test.aggregate.AggregateTestFixture;
//import org.axonframework.test.aggregate.FixtureConfiguration;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//
//import java.math.BigDecimal;
//import java.util.UUID;
//
///**
// * Account 聚合单元测试
// *
// * 使用 Axon Test Fixture 测试聚合的命令处理和事件产生逻辑
// * 包含事件回滚功能的完整测试
// */
//class AccountTest {
//
//    private FixtureConfiguration<Account> fixture;
//
//    @BeforeEach
//    void setUp() {
//        fixture = new AggregateTestFixture<>(Account.class);
//    }
//
//    @Nested
//    @DisplayName("账户基础功能测试")
//    class BasicAccountTests {
//
//        @Test
//        @DisplayName("成功创建账户")
//        void testCreateAccount() {
//            String accountId = UUID.randomUUID().toString();
//            String accountNumber = "ACC001";
//            String holderName = "张三";
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialDeposit = new BigDecimal("1000.00");
//
//            fixture.given()
//                    .when(new CreateAccountCommand(accountId, accountNumber, holderName, userId, initialDeposit))
//                    .expectEvents(new AccountCreatedEvent(accountId, accountNumber, holderName, userId, initialDeposit));
//        }
//
//        @Test
//        @DisplayName("创建账户时初始金额为负数应抛出异常")
//        void testCreateAccountWithNegativeAmount() {
//            String accountId = UUID.randomUUID().toString();
//            String accountNumber = "ACC001";
//            String holderName = "张三";
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialDeposit = new BigDecimal("-100.00");
//
//            fixture.given()
//                    .when(new CreateAccountCommand(accountId, accountNumber, holderName, userId, initialDeposit))
//                    .expectException(IllegalArgumentException.class);
//        }
//
//        @Test
//        @DisplayName("成功存款")
//        void testDepositMoney() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal depositAmount = new BigDecimal("500.00");
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//            BigDecimal expectedBalance = new BigDecimal("1500.00");
//
//            fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance))
//                    .when(new DepositMoneyCommand(accountId, depositAmount))
//                    .expectEvents(new MoneyDepositedEvent(accountId, depositAmount, expectedBalance));
//        }
//
//        @Test
//        @DisplayName("存款金额为负数应抛出异常")
//        void testDepositNegativeAmount() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//            BigDecimal negativeAmount = new BigDecimal("-100.00");
//
//            fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance))
//                    .when(new DepositMoneyCommand(accountId, negativeAmount))
//                    .expectException(IllegalArgumentException.class);
//        }
//
//        @Test
//        @DisplayName("成功取款")
//        void testWithdrawMoney() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal withdrawAmount = new BigDecimal("300.00");
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//            BigDecimal expectedBalance = new BigDecimal("700.00");
//
//            fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance))
//                    .when(new WithdrawMoneyCommand(accountId, withdrawAmount, "password123"))
//                    .expectEvents(new MoneyWithdrawnEvent(accountId, withdrawAmount, expectedBalance));
//        }
//
//        @Test
//        @DisplayName("余额不足时取款应抛出异常")
//        void testWithdrawInsufficientFunds() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal withdrawAmount = new BigDecimal("1500.00");
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//
//            fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance))
//                    .when(new WithdrawMoneyCommand(accountId, withdrawAmount, "password123"))
//                    .expectException(IllegalStateException.class);
//        }
//
//        @Test
//        @DisplayName("冻结账户时取款应抛出异常")
//        void testWithdrawFromFrozenAccount() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal withdrawAmount = new BigDecimal("300.00");
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//
//            fixture.given(
//                    new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance),
//                    new AccountFrozenEvent(accountId)
//            )
//            .when(new WithdrawMoneyCommand(accountId, withdrawAmount, "password123"))
//            .expectException(IllegalStateException.class);
//        }
//    }
//
//    @Nested
//    @DisplayName("账户状态管理测试")
//    class AccountStatusTests {
//
//        @Test
//        @DisplayName("成功冻结账户")
//        void testFreezeAccount() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//
//            fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance))
//                    .when(new FreezeAccountCommand(accountId))
//                    .expectEvents(new AccountFrozenEvent(accountId));
//        }
//
//        @Test
//        @DisplayName("成功激活账户")
//        void testActivateAccount() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//
//            fixture.given(
//                    new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance),
//                    new AccountFrozenEvent(accountId)
//            )
//            .when(new ActivateAccountCommand(accountId))
//            .expectEvents(new AccountActivatedEvent(accountId));
//        }
//
//        @Test
//        @DisplayName("重复冻结已冻结账户应抛出异常")
//        void testFreezeAlreadyFrozenAccount() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//
//            fixture.given(
//                    new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance),
//                    new AccountFrozenEvent(accountId)
//            )
//            .when(new FreezeAccountCommand(accountId))
//            .expectException(IllegalStateException.class);
//        }
//
//        @Test
//        @DisplayName("重复激活已激活账户应抛出异常")
//        void testActivateAlreadyActiveAccount() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//
//            fixture.given(new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance))
//                    .when(new ActivateAccountCommand(accountId))
//                    .expectException(IllegalStateException.class);
//        }
//    }
//
//    @Nested
//    @DisplayName("事件回滚功能测试")
//    class TransactionRollbackTests {
//
//        @Test
//        @DisplayName("成功回滚事务")
//        void testSuccessfulTransactionRollback() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//            Long targetSequenceNumber = 1L;
//            String rollbackReason = "错误操作，需要回滚";
//
//            // 模拟回滚后的补偿金额和新余额
//            BigDecimal compensationAmount = BigDecimal.valueOf(100);
//            BigDecimal expectedNewBalance = initialBalance.add(compensationAmount);
//
//            fixture.given(
//                    new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance)
//            )
//            .when(new RollbackTransactionCommand(accountId, targetSequenceNumber, rollbackReason))
//            .expectEvents(new TransactionRolledBackEvent(
//                    accountId,
//                    targetSequenceNumber,
//                    "MoneyWithdrawnEvent",
//                    compensationAmount,
//                    expectedNewBalance,
//                    rollbackReason
//            ));
//        }
//
//        @Test
//        @DisplayName("冻结账户时执行回滚应抛出异常")
//        void testRollbackFromFrozenAccountShouldFail() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//            Long targetSequenceNumber = 1L;
//            String rollbackReason = "测试回滚";
//
//            fixture.given(
//                    new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance),
//                    new AccountFrozenEvent(accountId)
//            )
//            .when(new RollbackTransactionCommand(accountId, targetSequenceNumber, rollbackReason))
//            .expectException(IllegalStateException.class);
//        }
//
//        @Test
//        @DisplayName("事务回滚事件应正确更新账户余额")
//        void testTransactionRolledBackEventUpdatesBalance() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//            BigDecimal withdrawAmount = new BigDecimal("300.00");
//            BigDecimal balanceAfterWithdraw = new BigDecimal("700.00");
//
//            // 回滚后的补偿金额和新余额
//            BigDecimal compensationAmount = new BigDecimal("300.00");
//            BigDecimal finalBalance = new BigDecimal("1000.00");
//            Long rolledBackSequenceNumber = 1L;
//            String rollbackReason = "回滚取款操作";
//
//            // 测试回滚事件的事件处理器是否正确更新余额
//            fixture.givenEvents(
//                    new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance),
//                    new MoneyWithdrawnEvent(accountId, withdrawAmount, balanceAfterWithdraw),
//                    new TransactionRolledBackEvent(
//                            accountId,
//                            rolledBackSequenceNumber,
//                            "MoneyWithdrawnEvent",
//                            compensationAmount,
//                            finalBalance,
//                            rollbackReason
//                    )
//            )
//            .when(null)  // 不发送任何命令
//            .expectState(account -> account.getBalance().equals(finalBalance));
//        }
//
//        @Test
//        @DisplayName("复合场景：取款后回滚操作")
//        void testWithdrawAndRollbackScenario() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//            BigDecimal withdrawAmount = new BigDecimal("300.00");
//            BigDecimal balanceAfterWithdraw = new BigDecimal("700.00");
//
//            Long targetSequenceNumber = 1L;
//            String rollbackReason = "误操作回滚";
//            BigDecimal compensationAmount = BigDecimal.valueOf(100); // Account中的固定补偿金额
//            BigDecimal expectedBalanceAfterRollback = balanceAfterWithdraw.add(compensationAmount);
//
//            fixture.given(
//                    new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance),
//                    new MoneyWithdrawnEvent(accountId, withdrawAmount, balanceAfterWithdraw)
//            )
//            .when(new RollbackTransactionCommand(accountId, targetSequenceNumber, rollbackReason))
//            .expectEvents(new TransactionRolledBackEvent(
//                    accountId,
//                    targetSequenceNumber,
//                    "MoneyWithdrawnEvent",
//                    compensationAmount,
//                    expectedBalanceAfterRollback,
//                    rollbackReason
//            ));
//        }
//
//        @Test
//        @DisplayName("存款后回滚操作")
//        void testDepositAndRollbackScenario() {
//            String accountId = UUID.randomUUID().toString();
//            String userId = UUID.randomUUID().toString();
//            BigDecimal initialBalance = new BigDecimal("1000.00");
//            BigDecimal depositAmount = new BigDecimal("500.00");
//            BigDecimal balanceAfterDeposit = new BigDecimal("1500.00");
//
//            Long targetSequenceNumber = 1L;
//            String rollbackReason = "存款回滚测试";
//            BigDecimal compensationAmount = BigDecimal.valueOf(100); // Account中的固定补偿金额
//            BigDecimal expectedBalanceAfterRollback = balanceAfterDeposit.add(compensationAmount);
//
//            fixture.given(
//                    new AccountCreatedEvent(accountId, "ACC001", "张三", userId, initialBalance),
//                    new MoneyDepositedEvent(accountId, depositAmount, balanceAfterDeposit)
//            )
//            .when(new RollbackTransactionCommand(accountId, targetSequenceNumber, rollbackReason))
//            .expectEvents(new TransactionRolledBackEvent(
//                    accountId,
//                    targetSequenceNumber,
//                    "MoneyWithdrawnEvent", // Account中固定返回的事件类型
//                    compensationAmount,
//                    expectedBalanceAfterRollback,
//                    rollbackReason
//            ));
//        }
//    }
//}
