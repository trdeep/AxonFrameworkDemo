package cn.treedeep.king.admin.module.account.application.service;

import cn.treedeep.king.admin.module.account.domain.command.RollbackTransactionCommand;
import cn.treedeep.king.admin.module.account.application.dto.response.AccountEventHistoryDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DomainEventMessage;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 账户事件溯源服务
 * <p>
 * 提供事件溯源功能，包括：
 * 1. 查询账户的完整事件历史
 * 2. 事件重放和状态重建
 * 3. 事件流分析
 */
@Service
public class AccountEventSourcingService {

    private static final Logger logger = LoggerFactory.getLogger(AccountEventSourcingService.class);

    private final EventStore eventStore;
    private final ObjectMapper objectMapper;
    private final CommandGateway commandGateway;

    public AccountEventSourcingService(EventStore eventStore, ObjectMapper objectMapper, CommandGateway commandGateway) {
        this.eventStore = eventStore;
        this.objectMapper = objectMapper;
        this.commandGateway = commandGateway;
    }

    /**
     * 获取账户事件历史（不作为查询处理器）
     *
     * @param accountId 账户ID
     * @return 事件历史列表
     */
    public List<AccountEventHistoryDto> getAccountEventHistory(String accountId) {
        logger.info("查询账户事件历史: accountId={}", accountId);

        try {
            // 从事件存储中读取该聚合的所有事件
            List<? extends DomainEventMessage<?>> events = eventStore
                    .readEvents(accountId)
                    .asStream()
                    .toList();

            logger.info("找到 {} 个事件用于账户 {}", events.size(), accountId);

            // 转换为响应对象
            return events.stream()
                    .map(this::convertToEventHistoryDto)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("查询账户事件历史失败: accountId={}", accountId, e);
            throw new RuntimeException("查询事件历史失败: " + e.getMessage(), e);
        }
    }

    /**
     * 重放账户事件（演示用）
     *
     * @param accountId 账户ID
     * @return 重放的事件数量
     */
    public int replayAccountEvents(String accountId) {
        logger.info("开始重放账户事件: accountId={}", accountId);

        try {
            List<? extends DomainEventMessage<?>> events = eventStore
                    .readEvents(accountId)
                    .asStream()
                    .toList();

            logger.info("重放事件演示:");
            events.forEach(event -> {
                logger.info("重放事件: 类型={}, 序列号={}, 时间={}, 负载={}",
                        event.getPayloadType().getSimpleName(),
                        event.getSequenceNumber(),
                        event.getTimestamp(),
                        event.getPayload());
            });

            logger.info("账户 {} 的事件重放完成，共重放 {} 个事件", accountId, events.size());
            return events.size();

        } catch (Exception e) {
            logger.error("重放账户事件失败: accountId={}", accountId, e);
            throw new RuntimeException("重放事件失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取账户当前状态快照（基于事件重建）
     *
     * @param accountId 账户ID
     * @return 状态快照信息
     */
    public Map<String, Object> getAccountSnapshot(String accountId) {
        logger.info("获取账户状态快照: accountId={}", accountId);

        try {
            List<? extends DomainEventMessage<?>> events = eventStore
                    .readEvents(accountId)
                    .asStream()
                    .toList();

            // 简单的状态重建示例
            Map<String, Object> snapshot = new java.util.HashMap<>();
            snapshot.put("accountId", accountId);
            snapshot.put("totalEvents", events.size());
            snapshot.put("lastEventTimestamp",
                    events.isEmpty() ? null : events.getLast().getTimestamp());

            // 分析事件类型统计
            Map<String, Long> eventTypeStats = events.stream()
                    .collect(Collectors.groupingBy(
                            event -> event.getPayloadType().getSimpleName(),
                            Collectors.counting()));

            snapshot.put("eventTypeStatistics", eventTypeStats);

            return snapshot;

        } catch (Exception e) {
            logger.error("获取账户状态快照失败: accountId={}", accountId, e);
            throw new RuntimeException("获取状态快照失败: " + e.getMessage(), e);
        }
    }

    /**
     * 回滚特定事件（演示用）
     *
     * @param accountId      账户ID
     * @param sequenceNumber 要回滚的事件序列号
     * @param rollbackReason 回滚原因
     * @return 回滚结果
     */
    public Map<String, Object> rollbackSpecificEvent(String accountId, Long sequenceNumber, String rollbackReason) {
        logger.info("开始回滚账户事件: accountId={}, sequenceNumber={}, reason={}",
                accountId, sequenceNumber, rollbackReason);

        try {
            // 读取账户的事件历史
            List<? extends DomainEventMessage<?>> events = eventStore
                    .readEvents(accountId)
                    .asStream()
                    .toList();

            // 查找目标事件
            Optional<? extends DomainEventMessage<?>> targetEventOpt = events.stream()
                    .filter(event -> sequenceNumber.equals(event.getSequenceNumber()))
                    .findFirst();

            if (targetEventOpt.isEmpty()) {
                throw new IllegalArgumentException("未找到指定序列号的事件: " + sequenceNumber);
            }

            DomainEventMessage<?> targetEvent = targetEventOpt.get();
            String eventType = targetEvent.getPayloadType().getSimpleName();

            // 检查是否是可回滚的事件类型
            if (!isRollbackableEvent(eventType)) {
                throw new IllegalArgumentException("事件类型 " + eventType + " 不支持回滚");
            }

            // 检查是否已经被回滚
            boolean alreadyRolledBack = events.stream()
                    .anyMatch(event -> event.getPayloadType().getSimpleName().equals("TransactionRolledBackEvent") &&
                            extractRolledBackSequenceNumber(event).equals(sequenceNumber));

            if (alreadyRolledBack) {
                throw new IllegalStateException("事件序列号 " + sequenceNumber + " 已经被回滚");
            }

            // 发送回滚命令
            RollbackTransactionCommand rollbackCommand = new RollbackTransactionCommand(
                    accountId, sequenceNumber, rollbackReason
            );

            commandGateway.sendAndWait(rollbackCommand);

            // 返回回滚结果
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("accountId", accountId);
            result.put("rolledBackSequenceNumber", sequenceNumber);
            result.put("rolledBackEventType", eventType);
            result.put("rollbackReason", rollbackReason);
            result.put("timestamp", java.time.Instant.now());
            result.put("message", "事件回滚成功");

            logger.info("账户 {} 的事件回滚完成，序列号: {}", accountId, sequenceNumber);
            return result;

        } catch (Exception e) {
            logger.error("回滚账户事件失败: accountId={}, sequenceNumber={}", accountId, sequenceNumber, e);
            throw new RuntimeException("回滚事件失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取可回滚的事件列表
     *
     * @param accountId 账户ID
     * @return 可回滚的事件列表
     */
    public List<Map<String, Object>> getRollbackableEvents(String accountId) {
        logger.info("查询可回滚事件: accountId={}", accountId);

        try {
            List<? extends DomainEventMessage<?>> events = eventStore
                    .readEvents(accountId)
                    .asStream()
                    .toList();

            // 获取已回滚的事件序列号
            Set<Long> rolledBackSequences = events.stream()
                    .filter(event -> event.getPayloadType().getSimpleName().equals("TransactionRolledBackEvent"))
                    .map(this::extractRolledBackSequenceNumber)
                    .collect(Collectors.toSet());

            // 过滤出可回滚的事件
            return events.stream()
                    .filter(event -> isRollbackableEvent(event.getPayloadType().getSimpleName()))
                    .filter(event -> !rolledBackSequences.contains(event.getSequenceNumber()))
                    .map(event -> {
                        Map<String, Object> eventInfo = new java.util.HashMap<>();
                        eventInfo.put("sequenceNumber", event.getSequenceNumber());
                        eventInfo.put("eventType", event.getPayloadType().getSimpleName());
                        eventInfo.put("timestamp", event.getTimestamp());
                        eventInfo.put("eventId", event.getIdentifier());

                        // 添加事件的简要信息
                        try {
                            Map<String, Object> payload = objectMapper.convertValue(
                                    event.getPayload(), Map.class);
                            eventInfo.put("summary", createEventSummary(event.getPayloadType().getSimpleName(), payload));
                        } catch (Exception e) {
                            eventInfo.put("summary", "无法解析事件详情");
                        }

                        return eventInfo;
                    })
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("查询可回滚事件失败: accountId={}", accountId, e);
            throw new RuntimeException("查询可回滚事件失败: " + e.getMessage(), e);
        }
    }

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

    /**
     * 检查事件类型是否可回滚
     */
    private boolean isRollbackableEvent(String eventType) {
        return eventType.equals("MoneyDepositedEvent") ||
                eventType.equals("MoneyWithdrawnEvent");
    }

    /**
     * 从回滚事件中提取被回滚的序列号
     */
    private Long extractRolledBackSequenceNumber(DomainEventMessage<?> event) {
        try {
            Map<String, Object> payload = objectMapper.convertValue(event.getPayload(), Map.class);
            return Long.valueOf(payload.get("rolledBackSequenceNumber").toString());
        } catch (Exception e) {
            logger.warn("无法从回滚事件中提取序列号: {}", event.getIdentifier());
            return -1L;
        }
    }

    /**
     * 创建事件摘要信息
     */
    private String createEventSummary(String eventType, Map<String, Object> payload) {
        return switch (eventType) {
            case "MoneyDepositedEvent" -> String.format("存款: %s", payload.get("amount"));
            case "MoneyWithdrawnEvent" -> String.format("取款: %s", payload.get("amount"));
            case "AccountCreatedEvent" -> String.format("创建账户: %s", payload.get("accountNumber"));
            case "AccountFrozenEvent" -> "账户冻结";
            case "AccountActivatedEvent" -> "账户激活";
            case "TransactionRolledBackEvent" ->
                    String.format("事务回滚: 序列%s", payload.get("rolledBackSequenceNumber"));
            default -> eventType;
        };
    }
}
