//package cn.treedeep.king.admin.module.account.application.service;
//
//import cn.treedeep.king.admin.module.account.domain.command.RollbackTransactionCommand;
//import cn.treedeep.king.admin.module.account.domain.event.*;
//import cn.treedeep.king.admin.module.account.domain.query.FindAccountEventHistoryQuery;
//import cn.treedeep.king.admin.module.account.application.dto.response.AccountEventHistoryDto;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.axonframework.commandhandling.gateway.CommandGateway;
//import org.axonframework.eventhandling.DomainEventMessage;
//import org.axonframework.eventsourcing.eventstore.DomainEventStream;
//import org.axonframework.eventsourcing.eventstore.EventStore;
//import org.axonframework.messaging.MetaData;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.math.BigDecimal;
//import java.time.Instant;
//import java.util.*;
//import java.util.concurrent.CompletableFuture;
//import java.util.stream.Stream;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.assertj.core.api.Assertions.assertThatThrownBy;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.*;
//
///**
// * AccountEventSourcingService 单元测试
// *
// * 测试事件溯源服务的核心功能，包括事件回滚业务逻辑
// */
//@ExtendWith(MockitoExtension.class)
//class AccountEventSourcingServiceTest {
//
//    @Mock
//    private EventStore eventStore;
//
//    @Mock
//    private CommandGateway commandGateway;
//
//    @Mock
//    private ObjectMapper objectMapper;
//
//    @Mock
//    private DomainEventStream eventStream;
//
//    private AccountEventSourcingService service;
//
//    private final String accountId = "test-account-001";
//    private final String userId = "test-user-001";
//
//    @BeforeEach
//    void setUp() {
//        service = new AccountEventSourcingService(eventStore, objectMapper, commandGateway);
//    }
//
//    @Nested
//    @DisplayName("事件历史查询测试")
//    class EventHistoryQueryTests {
//
//        @Test
//        @DisplayName("成功查询账户事件历史")
//        void testSuccessfulEventHistoryQuery() {
//            // 准备测试数据
//            List<DomainEventMessage<?>> mockEvents = createMockEventList();
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) mockEvents.stream());
//
//            // 模拟ObjectMapper转换
//            when(objectMapper.convertValue(any(), eq(Map.class)))
//                    .thenReturn(Map.of("amount", "100.00", "accountId", accountId));
//
//            // 执行测试
//            FindAccountEventHistoryQuery query = new FindAccountEventHistoryQuery(accountId);
//            List<AccountEventHistoryDto> result = service.handle(query);
//
//            // 验证结果
//            assertThat(result).hasSize(3);
//            verify(eventStore).readEvents(accountId);
//        }
//
//        @Test
//        @DisplayName("查询空账户的事件历史")
//        void testQueryEmptyAccountEventHistory() {
//            // 准备空事件流
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) Stream.empty());
//
//            // 执行测试
//            FindAccountEventHistoryQuery query = new FindAccountEventHistoryQuery(accountId);
//            List<AccountEventHistoryDto> result = service.handle(query);
//
//            // 验证结果
//            assertThat(result).isEmpty();
//            verify(eventStore).readEvents(accountId);
//        }
//
//        @Test
//        @DisplayName("查询事件历史时发生异常")
//        void testEventHistoryQueryWithException() {
//            // 模拟EventStore异常
//            when(eventStore.readEvents(accountId)).thenThrow(new RuntimeException("EventStore error"));
//
//            // 执行测试并验证异常
//            FindAccountEventHistoryQuery query = new FindAccountEventHistoryQuery(accountId);
//            assertThatThrownBy(() -> service.handle(query))
//                    .isInstanceOf(RuntimeException.class)
//                    .hasMessageContaining("查询事件历史失败");
//        }
//    }
//
//    @Nested
//    @DisplayName("事件重放测试")
//    class EventReplayTests {
//
//        @Test
//        @DisplayName("成功重放账户事件")
//        void testSuccessfulEventReplay() {
//            // 准备测试数据
//            List<DomainEventMessage<?>> mockEvents = createMockEventList();
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) mockEvents.stream());
//
//            // 执行测试
//            int replayedCount = service.replayAccountEvents(accountId);
//
//            // 验证结果
//            assertThat(replayedCount).isEqualTo(3);
//            verify(eventStore).readEvents(accountId);
//        }
//
//        @Test
//        @DisplayName("重放空账户事件")
//        void testReplayEmptyAccountEvents() {
//            // 准备空事件流
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) Stream.empty());
//
//            // 执行测试
//            int replayedCount = service.replayAccountEvents(accountId);
//
//            // 验证结果
//            assertThat(replayedCount).isEqualTo(0);
//        }
//    }
//
//    @Nested
//    @DisplayName("状态快照测试")
//    class SnapshotTests {
//
//        @Test
//        @DisplayName("成功获取账户状态快照")
//        void testSuccessfulAccountSnapshot() {
//            // 准备测试数据
//            List<DomainEventMessage<?>> mockEvents = createMockEventList();
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) mockEvents.stream());
//
//            // 执行测试
//            Map<String, Object> snapshot = service.getAccountSnapshot(accountId);
//
//            // 验证结果
//            assertThat(snapshot).containsKey("accountId");
//            assertThat(snapshot).containsKey("totalEvents");
//            assertThat(snapshot).containsKey("lastEventTimestamp");
//            assertThat(snapshot).containsKey("eventTypeStatistics");
//            assertThat(snapshot.get("accountId")).isEqualTo(accountId);
//            assertThat(snapshot.get("totalEvents")).isEqualTo(3);
//        }
//    }
//
//    @Nested
//    @DisplayName("事件回滚功能测试")
//    class TransactionRollbackTests {
//
//        @Test
//        @DisplayName("成功回滚取款事件")
//        void testSuccessfulWithdrawEventRollback() {
//            // 准备测试数据
//            Long targetSequenceNumber = 1L;
//            String rollbackReason = "误操作需要回滚";
//            List<DomainEventMessage<?>> mockEvents = createMockEventListWithWithdraw();
//
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) mockEvents.stream());
//            when(commandGateway.sendAndWait(any(RollbackTransactionCommand.class)))
//                    .thenReturn(CompletableFuture.completedFuture(null));
//
//            // 执行测试
//            Map<String, Object> result = service.rollbackSpecificEvent(accountId, targetSequenceNumber, rollbackReason);
//
//            // 验证结果
//            assertThat(result).containsKey("accountId");
//            assertThat(result).containsKey("rolledBackSequenceNumber");
//            assertThat(result).containsKey("rolledBackEventType");
//            assertThat(result).containsKey("rollbackReason");
//            assertThat(result).containsKey("message");
//            assertThat(result.get("accountId")).isEqualTo(accountId);
//            assertThat(result.get("rolledBackSequenceNumber")).isEqualTo(targetSequenceNumber);
//            assertThat(result.get("rollbackReason")).isEqualTo(rollbackReason);
//
//            // 验证命令发送
//            verify(commandGateway).sendAndWait(any(RollbackTransactionCommand.class));
//        }
//
//        @Test
//        @DisplayName("回滚不存在的事件序列号应抛出异常")
//        void testRollbackNonExistentSequenceNumber() {
//            // 准备测试数据
//            Long nonExistentSequenceNumber = 999L;
//            String rollbackReason = "测试回滚";
//            List<DomainEventMessage<?>> mockEvents = createMockEventList();
//
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) mockEvents.stream());
//
//            // 执行测试并验证异常
//            assertThatThrownBy(() -> service.rollbackSpecificEvent(accountId, nonExistentSequenceNumber, rollbackReason))
//                    .isInstanceOf(RuntimeException.class)
//                    .hasMessageContaining("未找到指定序列号的事件");
//        }
//
//        @Test
//        @DisplayName("回滚不支持的事件类型应抛出异常")
//        void testRollbackUnsupportedEventType() {
//            // 准备测试数据 - 包含账户创建事件（不可回滚）
//            Long targetSequenceNumber = 0L;
//            String rollbackReason = "测试回滚";
//            List<DomainEventMessage<?>> mockEvents = createMockEventListWithCreatedEvent();
//
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) mockEvents.stream());
//
//            // 执行测试并验证异常
//            assertThatThrownBy(() -> service.rollbackSpecificEvent(accountId, targetSequenceNumber, rollbackReason))
//                    .isInstanceOf(RuntimeException.class)
//                    .hasMessageContaining("不支持回滚");
//        }
//
//        @Test
//        @DisplayName("回滚已回滚的事件应抛出异常")
//        void testRollbackAlreadyRolledBackEvent() {
//            // 准备测试数据 - 包含已回滚的事件
//            Long targetSequenceNumber = 1L;
//            String rollbackReason = "测试重复回滚";
//            List<DomainEventMessage<?>> mockEvents = createMockEventListWithRollback();
//
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) mockEvents.stream());
//            when(objectMapper.convertValue(any(), eq(Map.class)))
//                    .thenReturn(Map.of("rolledBackSequenceNumber", 1L));
//
//            // 执行测试并验证异常
//            assertThatThrownBy(() -> service.rollbackSpecificEvent(accountId, targetSequenceNumber, rollbackReason))
//                    .isInstanceOf(RuntimeException.class)
//                    .hasMessageContaining("已经被回滚");
//        }
//    }
//
//    @Nested
//    @DisplayName("可回滚事件查询测试")
//    class RollbackableEventsTests {
//
//        @Test
//        @DisplayName("成功获取可回滚事件列表")
//        void testGetRollbackableEvents() {
//            // 准备测试数据
//            List<DomainEventMessage<?>> mockEvents = createMockEventListWithMixedEvents();
//
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) mockEvents.stream());
//            when(objectMapper.convertValue(any(), eq(Map.class)))
//                    .thenReturn(Map.of("amount", "100.00"));
//
//            // 执行测试
//            List<Map<String, Object>> rollbackableEvents = service.getRollbackableEvents(accountId);
//
//            // 验证结果
//            assertThat(rollbackableEvents).hasSize(2); // 只有存款和取款事件可回滚
//
//            // 验证事件信息
//            rollbackableEvents.forEach(event -> {
//                assertThat(event).containsKey("sequenceNumber");
//                assertThat(event).containsKey("eventType");
//                assertThat(event).containsKey("timestamp");
//                assertThat(event).containsKey("eventId");
//                assertThat(event).containsKey("summary");
//            });
//        }
//
//        @Test
//        @DisplayName("获取空账户的可回滚事件列表")
//        void testGetRollbackableEventsForEmptyAccount() {
//            // 准备空事件流
//            when(eventStore.readEvents(accountId)).thenReturn(eventStream);
//            when(eventStream.asStream()).thenReturn((Stream) Stream.empty());
//
//            // 执行测试
//            List<Map<String, Object>> rollbackableEvents = service.getRollbackableEvents(accountId);
//
//            // 验证结果
//            assertThat(rollbackableEvents).isEmpty();
//        }
//    }
//
//    // 辅助方法：创建模拟事件列表
//    private List<DomainEventMessage<?>> createMockEventList() {
//        List<DomainEventMessage<?>> events = new ArrayList<>();
//
//        // 账户创建事件
//        DomainEventMessage<?> accountCreatedEvent = createMockEvent(
//                0L, "AccountCreatedEvent",
//                new AccountCreatedEvent(accountId, "ACC001", "张三", userId, new BigDecimal("1000.00"))
//        );
//        events.add(accountCreatedEvent);
//
//        // 存款事件
//        DomainEventMessage<?> depositEvent = createMockEvent(
//                1L, "MoneyDepositedEvent",
//                new MoneyDepositedEvent(accountId, new BigDecimal("500.00"), new BigDecimal("1500.00"))
//        );
//        events.add(depositEvent);
//
//        // 取款事件
//        DomainEventMessage<?> withdrawEvent = createMockEvent(
//                2L, "MoneyWithdrawnEvent",
//                new MoneyWithdrawnEvent(accountId, new BigDecimal("300.00"), new BigDecimal("1200.00"))
//        );
//        events.add(withdrawEvent);
//
//        return events;
//    }
//
//    private List<DomainEventMessage<?>> createMockEventListWithWithdraw() {
//        List<DomainEventMessage<?>> events = new ArrayList<>();
//
//        // 账户创建事件
//        DomainEventMessage<?> accountCreatedEvent = createMockEvent(
//                0L, "AccountCreatedEvent",
//                new AccountCreatedEvent(accountId, "ACC001", "张三", userId, new BigDecimal("1000.00"))
//        );
//        events.add(accountCreatedEvent);
//
//        // 取款事件（可回滚）
//        DomainEventMessage<?> withdrawEvent = createMockEvent(
//                1L, "MoneyWithdrawnEvent",
//                new MoneyWithdrawnEvent(accountId, new BigDecimal("300.00"), new BigDecimal("700.00"))
//        );
//        events.add(withdrawEvent);
//
//        return events;
//    }
//
//    private List<DomainEventMessage<?>> createMockEventListWithCreatedEvent() {
//        List<DomainEventMessage<?>> events = new ArrayList<>();
//
//        // 账户创建事件（不可回滚）
//        DomainEventMessage<?> accountCreatedEvent = createMockEvent(
//                0L, "AccountCreatedEvent",
//                new AccountCreatedEvent(accountId, "ACC001", "张三", userId, new BigDecimal("1000.00"))
//        );
//        events.add(accountCreatedEvent);
//
//        return events;
//    }
//
//    private List<DomainEventMessage<?>> createMockEventListWithRollback() {
//        List<DomainEventMessage<?>> events = new ArrayList<>();
//
//        // 账户创建事件
//        DomainEventMessage<?> accountCreatedEvent = createMockEvent(
//                0L, "AccountCreatedEvent",
//                new AccountCreatedEvent(accountId, "ACC001", "张三", userId, new BigDecimal("1000.00"))
//        );
//        events.add(accountCreatedEvent);
//
//        // 取款事件
//        DomainEventMessage<?> withdrawEvent = createMockEvent(
//                1L, "MoneyWithdrawnEvent",
//                new MoneyWithdrawnEvent(accountId, new BigDecimal("300.00"), new BigDecimal("700.00"))
//        );
//        events.add(withdrawEvent);
//
//        // 回滚事件
//        DomainEventMessage<?> rollbackEvent = createMockEvent(
//                2L, "TransactionRolledBackEvent",
//                new TransactionRolledBackEvent(accountId, 1L, "MoneyWithdrawnEvent",
//                        new BigDecimal("300.00"), new BigDecimal("1000.00"), "测试回滚")
//        );
//        events.add(rollbackEvent);
//
//        return events;
//    }
//
//    private List<DomainEventMessage<?>> createMockEventListWithMixedEvents() {
//        List<DomainEventMessage<?>> events = new ArrayList<>();
//
//        // 账户创建事件（不可回滚）
//        DomainEventMessage<?> accountCreatedEvent = createMockEvent(
//                0L, "AccountCreatedEvent",
//                new AccountCreatedEvent(accountId, "ACC001", "张三", userId, new BigDecimal("1000.00"))
//        );
//        events.add(accountCreatedEvent);
//
//        // 存款事件（可回滚）
//        DomainEventMessage<?> depositEvent = createMockEvent(
//                1L, "MoneyDepositedEvent",
//                new MoneyDepositedEvent(accountId, new BigDecimal("500.00"), new BigDecimal("1500.00"))
//        );
//        events.add(depositEvent);
//
//        // 取款事件（可回滚）
//        DomainEventMessage<?> withdrawEvent = createMockEvent(
//                2L, "MoneyWithdrawnEvent",
//                new MoneyWithdrawnEvent(accountId, new BigDecimal("300.00"), new BigDecimal("1200.00"))
//        );
//        events.add(withdrawEvent);
//
//        // 账户冻结事件（不可回滚）
//        DomainEventMessage<?> freezeEvent = createMockEvent(
//                3L, "AccountFrozenEvent",
//                new AccountFrozenEvent(accountId)
//        );
//        events.add(freezeEvent);
//
//        return events;
//    }
//
//    @SuppressWarnings("unchecked")
//    private DomainEventMessage<?> createMockEvent(Long sequenceNumber, String eventType, Object payload) {
//        DomainEventMessage<Object> event = mock(DomainEventMessage.class);
//        when(event.getSequenceNumber()).thenReturn(sequenceNumber);
//        when(event.getPayloadType()).thenReturn((Class) payload.getClass());
//        when(event.getPayload()).thenReturn(payload);
//        when(event.getIdentifier()).thenReturn(UUID.randomUUID().toString());
//        when(event.getAggregateIdentifier()).thenReturn(accountId);
//        when(event.getTimestamp()).thenReturn(Instant.now());
//        when(event.getMetaData()).thenReturn(MetaData.emptyInstance());
//        return (DomainEventMessage<?>) event;
//    }
//}
