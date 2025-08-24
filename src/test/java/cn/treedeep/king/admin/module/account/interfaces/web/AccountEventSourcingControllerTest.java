//package cn.treedeep.king.admin.module.account.interfaces.web;
//
//import cn.treedeep.king.admin.module.account.application.service.AccountEventSourcingService;
//import cn.treedeep.king.admin.module.account.domain.query.FindAccountEventHistoryQuery;
//import cn.treedeep.king.admin.module.account.interfaces.dto.response.AccountEventHistoryResponse;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.axonframework.queryhandling.QueryGateway;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.time.Instant;
//import java.util.*;
//import java.util.concurrent.CompletableFuture;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
///**
// * AccountEventSourcingController 集成测试
// *
// * 测试事件回滚相关的API接口
// */
//@WebMvcTest(AccountEventSourcingController.class)
//class AccountEventSourcingControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @MockBean
//    private QueryGateway queryGateway;
//
//    @MockBean
//    private AccountEventSourcingService eventSourcingService;
//
//    private final String accountId = "test-account-001";
//
//    @Nested
//    @DisplayName("事件历史查询API测试")
//    class EventHistoryApiTests {
//
//        @Test
//        @DisplayName("成功获取账户事件历史")
//        void testGetAccountEventHistorySuccess() throws Exception {
//            // 准备测试数据
//            List<AccountEventHistoryResponse> mockHistory = createMockEventHistory();
//            when(queryGateway.query(any(FindAccountEventHistoryQuery.class), eq(List.class)))
//                    .thenReturn(CompletableFuture.completedFuture(mockHistory));
//
//            // 执行测试
//            mockMvc.perform(get("/api/accounts/events/{accountId}/history", accountId)
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.data").isArray())
//                    .andExpect(jsonPath("$.data.length()").value(3))
//                    .andExpect(jsonPath("$.data[0].aggregateId").value(accountId))
//                    .andExpect(jsonPath("$.data[0].eventType").value("AccountCreatedEvent"));
//        }
//
//        @Test
//        @DisplayName("查询不存在账户的事件历史")
//        void testGetEventHistoryForNonExistentAccount() throws Exception {
//            // 准备测试数据
//            when(queryGateway.query(any(FindAccountEventHistoryQuery.class), eq(List.class)))
//                    .thenReturn(CompletableFuture.completedFuture(Collections.emptyList()));
//
//            // 执行测试
//            mockMvc.perform(get("/api/accounts/events/{accountId}/history", "non-existent-account")
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.data").isArray())
//                    .andExpect(jsonPath("$.data.length()").value(0));
//        }
//
//        @Test
//        @DisplayName("查询事件历史时发生异常")
//        void testGetEventHistoryWithException() throws Exception {
//            // 模拟异常
//            when(queryGateway.query(any(FindAccountEventHistoryQuery.class), eq(List.class)))
//                    .thenThrow(new RuntimeException("查询失败"));
//
//            // 执行测试
//            mockMvc.perform(get("/api/accounts/events/{accountId}/history", accountId)
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isInternalServerError())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("查询事件历史失败: 查询失败"));
//        }
//    }
//
//    @Nested
//    @DisplayName("事件重放API测试")
//    class EventReplayApiTests {
//
//        @Test
//        @DisplayName("成功重放账户事件")
//        void testReplayAccountEventsSuccess() throws Exception {
//            // 准备测试数据
//            when(eventSourcingService.replayAccountEvents(accountId)).thenReturn(5);
//
//            // 执行测试
//            mockMvc.perform(post("/api/accounts/events/{accountId}/replay", accountId)
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.data.accountId").value(accountId))
//                    .andExpect(jsonPath("$.data.replayedEventCount").value(5))
//                    .andExpect(jsonPath("$.data.message").value("事件重放完成"));
//        }
//
//        @Test
//        @DisplayName("重放事件时发生异常")
//        void testReplayEventsWithException() throws Exception {
//            // 模拟异常
//            when(eventSourcingService.replayAccountEvents(accountId))
//                    .thenThrow(new RuntimeException("重放失败"));
//
//            // 执行测试
//            mockMvc.perform(post("/api/accounts/events/{accountId}/replay", accountId)
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isInternalServerError())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("重放事件失败: 重放失败"));
//        }
//    }
//
//    @Nested
//    @DisplayName("状态快照API测试")
//    class SnapshotApiTests {
//
//        @Test
//        @DisplayName("成功获取账户状态快照")
//        void testGetAccountSnapshotSuccess() throws Exception {
//            // 准备测试数据
//            Map<String, Object> mockSnapshot = createMockSnapshot();
//            when(eventSourcingService.getAccountSnapshot(accountId)).thenReturn(mockSnapshot);
//
//            // 执行测试
//            mockMvc.perform(get("/api/accounts/events/{accountId}/snapshot", accountId)
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.data.accountId").value(accountId))
//                    .andExpect(jsonPath("$.data.totalEvents").value(5))
//                    .andExpect(jsonPath("$.data.eventTypeStatistics").isMap());
//        }
//
//        @Test
//        @DisplayName("获取状态快照时发生异常")
//        void testGetSnapshotWithException() throws Exception {
//            // 模拟异常
//            when(eventSourcingService.getAccountSnapshot(accountId))
//                    .thenThrow(new RuntimeException("快照获取失败"));
//
//            // 执行测试
//            mockMvc.perform(get("/api/accounts/events/{accountId}/snapshot", accountId)
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isInternalServerError())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("获取状态快照失败: 快照获取失败"));
//        }
//    }
//
//    @Nested
//    @DisplayName("事件回滚API测试")
//    class TransactionRollbackApiTests {
//
//        @Test
//        @DisplayName("成功获取可回滚事件列表")
//        void testGetRollbackableEventsSuccess() throws Exception {
//            // 准备测试数据
//            List<Map<String, Object>> mockRollbackableEvents = createMockRollbackableEvents();
//            when(eventSourcingService.getRollbackableEvents(accountId)).thenReturn(mockRollbackableEvents);
//
//            // 执行测试
//            mockMvc.perform(get("/api/accounts/events/{accountId}/rollbackable", accountId)
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.data").isArray())
//                    .andExpect(jsonPath("$.data.length()").value(2))
//                    .andExpect(jsonPath("$.data[0].eventType").value("MoneyDepositedEvent"))
//                    .andExpect(jsonPath("$.data[0].sequenceNumber").value(1))
//                    .andExpect(jsonPath("$.data[1].eventType").value("MoneyWithdrawnEvent"))
//                    .andExpect(jsonPath("$.data[1].sequenceNumber").value(2));
//        }
//
//        @Test
//        @DisplayName("获取空账户的可回滚事件列表")
//        void testGetRollbackableEventsForEmptyAccount() throws Exception {
//            // 准备测试数据
//            when(eventSourcingService.getRollbackableEvents(accountId)).thenReturn(Collections.emptyList());
//
//            // 执行测试
//            mockMvc.perform(get("/api/accounts/events/{accountId}/rollbackable", accountId)
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.data").isArray())
//                    .andExpect(jsonPath("$.data.length()").value(0));
//        }
//
//        @Test
//        @DisplayName("成功执行事件回滚")
//        void testRollbackEventSuccess() throws Exception {
//            // 准备测试数据
//            Long sequenceNumber = 1L;
//            String rollbackReason = "误操作需要回滚";
//            Map<String, Object> rollbackRequest = Map.of(
//                    "sequenceNumber", sequenceNumber,
//                    "rollbackReason", rollbackReason
//            );
//
//            Map<String, Object> mockResult = createMockRollbackResult(sequenceNumber, rollbackReason);
//            when(eventSourcingService.rollbackSpecificEvent(accountId, sequenceNumber, rollbackReason))
//                    .thenReturn(mockResult);
//
//            // 执行测试
//            mockMvc.perform(post("/api/accounts/events/{accountId}/rollback", accountId)
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(objectMapper.writeValueAsString(rollbackRequest)))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.data.accountId").value(accountId))
//                    .andExpect(jsonPath("$.data.rolledBackSequenceNumber").value(sequenceNumber.intValue()))
//                    .andExpect(jsonPath("$.data.rollbackReason").value(rollbackReason))
//                    .andExpect(jsonPath("$.data.message").value("事件回滚成功"));
//        }
//
//        @Test
//        @DisplayName("回滚请求参数不完整")
//        void testRollbackEventWithIncompleteRequest() throws Exception {
//            // 准备不完整的请求数据（缺少rollbackReason）
//            Map<String, Object> incompleteRequest = Map.of("sequenceNumber", 1L);
//
//            // 执行测试
//            mockMvc.perform(post("/api/accounts/events/{accountId}/rollback", accountId)
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(objectMapper.writeValueAsString(incompleteRequest)))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("请求参数不完整"));
//        }
//
//        @Test
//        @DisplayName("回滚不存在的事件序列号")
//        void testRollbackNonExistentSequenceNumber() throws Exception {
//            // 准备测试数据
//            Long nonExistentSequenceNumber = 999L;
//            String rollbackReason = "测试回滚不存在的事件";
//            Map<String, Object> rollbackRequest = Map.of(
//                    "sequenceNumber", nonExistentSequenceNumber,
//                    "rollbackReason", rollbackReason
//            );
//
//            // 模拟异常
//            when(eventSourcingService.rollbackSpecificEvent(accountId, nonExistentSequenceNumber, rollbackReason))
//                    .thenThrow(new RuntimeException("未找到指定序列号的事件: " + nonExistentSequenceNumber));
//
//            // 执行测试
//            mockMvc.perform(post("/api/accounts/events/{accountId}/rollback", accountId)
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(objectMapper.writeValueAsString(rollbackRequest)))
//                    .andExpect(status().isInternalServerError())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("回滚事件失败: 未找到指定序列号的事件: " + nonExistentSequenceNumber));
//        }
//
//        @Test
//        @DisplayName("回滚已回滚的事件")
//        void testRollbackAlreadyRolledBackEvent() throws Exception {
//            // 准备测试数据
//            Long sequenceNumber = 1L;
//            String rollbackReason = "测试重复回滚";
//            Map<String, Object> rollbackRequest = Map.of(
//                    "sequenceNumber", sequenceNumber,
//                    "rollbackReason", rollbackReason
//            );
//
//            // 模拟异常
//            when(eventSourcingService.rollbackSpecificEvent(accountId, sequenceNumber, rollbackReason))
//                    .thenThrow(new RuntimeException("事件序列号 " + sequenceNumber + " 已经被回滚"));
//
//            // 执行测试
//            mockMvc.perform(post("/api/accounts/events/{accountId}/rollback", accountId)
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(objectMapper.writeValueAsString(rollbackRequest)))
//                    .andExpect(status().isInternalServerError())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("回滚事件失败: 事件序列号 " + sequenceNumber + " 已经被回滚"));
//        }
//    }
//
//    // 辅助方法：创建模拟数据
//    private List<AccountEventHistoryResponse> createMockEventHistory() {
//        List<AccountEventHistoryResponse> history = new ArrayList<>();
//
//        // 账户创建事件
//        history.add(new AccountEventHistoryResponse(
//                UUID.randomUUID().toString(),
//                accountId,
//                "AccountCreatedEvent",
//                0L,
//                Instant.now(),
//                Map.of("accountId", accountId, "accountNumber", "ACC001", "holderName", "张三"),
//                Map.of()
//        ));
//
//        // 存款事件
//        history.add(new AccountEventHistoryResponse(
//                UUID.randomUUID().toString(),
//                accountId,
//                "MoneyDepositedEvent",
//                1L,
//                Instant.now(),
//                Map.of("accountId", accountId, "amount", "500.00", "newBalance", "1500.00"),
//                Map.of()
//        ));
//
//        // 取款事件
//        history.add(new AccountEventHistoryResponse(
//                UUID.randomUUID().toString(),
//                accountId,
//                "MoneyWithdrawnEvent",
//                2L,
//                Instant.now(),
//                Map.of("accountId", accountId, "amount", "300.00", "newBalance", "1200.00"),
//                Map.of()
//        ));
//
//        return history;
//    }
//
//    private Map<String, Object> createMockSnapshot() {
//        Map<String, Object> snapshot = new HashMap<>();
//        snapshot.put("accountId", accountId);
//        snapshot.put("totalEvents", 5);
//        snapshot.put("lastEventTimestamp", Instant.now());
//
//        Map<String, Long> eventTypeStats = Map.of(
//                "AccountCreatedEvent", 1L,
//                "MoneyDepositedEvent", 2L,
//                "MoneyWithdrawnEvent", 2L
//        );
//        snapshot.put("eventTypeStatistics", eventTypeStats);
//
//        return snapshot;
//    }
//
//    private List<Map<String, Object>> createMockRollbackableEvents() {
//        List<Map<String, Object>> events = new ArrayList<>();
//
//        // 存款事件（可回滚）
//        Map<String, Object> depositEvent = new HashMap<>();
//        depositEvent.put("sequenceNumber", 1L);
//        depositEvent.put("eventType", "MoneyDepositedEvent");
//        depositEvent.put("timestamp", Instant.now());
//        depositEvent.put("eventId", UUID.randomUUID().toString());
//        depositEvent.put("summary", "存款: 500.00");
//        events.add(depositEvent);
//
//        // 取款事件（可回滚）
//        Map<String, Object> withdrawEvent = new HashMap<>();
//        withdrawEvent.put("sequenceNumber", 2L);
//        withdrawEvent.put("eventType", "MoneyWithdrawnEvent");
//        withdrawEvent.put("timestamp", Instant.now());
//        withdrawEvent.put("eventId", UUID.randomUUID().toString());
//        withdrawEvent.put("summary", "取款: 300.00");
//        events.add(withdrawEvent);
//
//        return events;
//    }
//
//    private Map<String, Object> createMockRollbackResult(Long sequenceNumber, String rollbackReason) {
//        Map<String, Object> result = new HashMap<>();
//        result.put("accountId", accountId);
//        result.put("rolledBackSequenceNumber", sequenceNumber);
//        result.put("rolledBackEventType", "MoneyWithdrawnEvent");
//        result.put("rollbackReason", rollbackReason);
//        result.put("timestamp", Instant.now());
//        result.put("message", "事件回滚成功");
//        return result;
//    }
//}
