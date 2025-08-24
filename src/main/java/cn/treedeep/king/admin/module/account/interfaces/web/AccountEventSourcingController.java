package cn.treedeep.king.admin.module.account.interfaces.web;

import cn.treedeep.king.admin.module.account.application.service.AccountEventSourcingService;
import cn.treedeep.king.admin.module.account.application.dto.response.AccountEventHistoryDto;
import cn.treedeep.king.admin.module.account.domain.query.FindAccountEventHistoryQuery;
import cn.treedeep.king.admin.module.account.interfaces.dto.response.AccountEventHistoryResponse;
import cn.treedeep.king.admin.shared.common.ApiResponse;
import org.axonframework.queryhandling.QueryGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 账户事件溯源查询控制器
 */
@RestController
@RequestMapping("/api/accounts/events")
@CrossOrigin(origins = "*")
public class AccountEventSourcingController {

    private static final Logger logger = LoggerFactory.getLogger(AccountEventSourcingController.class);

    private final QueryGateway queryGateway;
    private final AccountEventSourcingService eventSourcingService;

    public AccountEventSourcingController(QueryGateway queryGateway,
                                        AccountEventSourcingService eventSourcingService) {
        this.queryGateway = queryGateway;
        this.eventSourcingService = eventSourcingService;
    }

    /**
     * 查询账户事件历史
     *
     * @param accountId 账户ID
     * @return 事件历史列表
     */
    @GetMapping("/{accountId}/history")
    public ResponseEntity<ApiResponse<List<AccountEventHistoryResponse>>> getAccountEventHistory(
            @PathVariable String accountId) {

        logger.info("接收到查询账户事件历史请求: accountId={}", accountId);

        try {
            FindAccountEventHistoryQuery query = new FindAccountEventHistoryQuery(accountId);
            
            // 使用 queryGateway 查询，现在查询处理器在 Projection 中
            List<AccountEventHistoryDto> applicationDtos = queryGateway.query(query, List.class)
                    .join(); // 同步等待结果
            
            // 转换为 Interfaces 层 DTO
            List<AccountEventHistoryResponse> responses = applicationDtos.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            
            logger.info("成功查询到 {} 个事件，账户ID: {}", responses.size(), accountId);
            return ResponseEntity.ok(ApiResponse.success(responses, "事件历史查询成功"));
            
        } catch (Exception e) {
            logger.error("查询账户事件历史失败: accountId={}", accountId, e);
            return ResponseEntity.ok(ApiResponse.error("查询事件历史失败: " + e.getMessage()));
        }
    }

    /**
     * 重放账户事件（演示）
     *
     * @param accountId 账户ID
     * @return 重放结果
     */
    @PostMapping("/{accountId}/replay")
    public ResponseEntity<ApiResponse<Map<String, Object>>> replayAccountEvents(
            @PathVariable String accountId) {

        logger.info("接收到重放账户事件请求: accountId={}", accountId);

        try {
            int eventCount = eventSourcingService.replayAccountEvents(accountId);

            Map<String, Object> result = Map.of(
                    "accountId", accountId,
                    "replayedEventCount", eventCount,
                    "message", "事件重放完成"
            );

            return ResponseEntity.ok(ApiResponse.success(result, "事件重放成功"));

        } catch (Exception e) {
            logger.error("重放账户事件失败: accountId={}", accountId, e);
            return ResponseEntity.ok(ApiResponse.error("事件重放失败: " + e.getMessage()));
        }
    }

    /**
     * 获取账户状态快照
     *
     * @param accountId 账户ID
     * @return 状态快照
     */
    @GetMapping("/{accountId}/snapshot")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAccountSnapshot(
            @PathVariable String accountId) {

        logger.info("接收到获取账户状态快照请求: accountId={}", accountId);

        try {
            Map<String, Object> snapshot = eventSourcingService.getAccountSnapshot(accountId);

            return ResponseEntity.ok(ApiResponse.success(snapshot, "状态快照获取成功"));

        } catch (Exception e) {
            logger.error("获取账户状态快照失败: accountId={}", accountId, e);
            return ResponseEntity.ok(ApiResponse.error("获取状态快照失败: " + e.getMessage()));
        }
    }

    /**
     * 获取所有账户的事件统计信息
     *
     * @return 事件统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getEventStatistics() {
        logger.info("接收到获取事件统计信息请求");

        try {
            // 这里可以实现更复杂的统计逻辑
            Map<String, Object> statistics = Map.of(
                    "message", "事件统计功能待实现",
                    "supportedOperations", List.of(
                            "账户事件历史查询",
                            "事件重放演示",
                            "状态快照获取",
                            "事件回滚测试"
                    )
            );

            return ResponseEntity.ok(ApiResponse.success(statistics, "事件统计信息获取成功"));

        } catch (Exception e) {
            logger.error("获取事件统计信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取事件统计信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取可回滚的事件列表
     *
     * @param accountId 账户ID
     * @return 可回滚的事件列表
     */
    @GetMapping("/{accountId}/rollbackable")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRollbackableEvents(
            @PathVariable String accountId) {

        logger.info("接收到获取可回滚事件请求: accountId={}", accountId);

        try {
            List<Map<String, Object>> rollbackableEvents = eventSourcingService.getRollbackableEvents(accountId);

            return ResponseEntity.ok(ApiResponse.success(rollbackableEvents, "可回滚事件列表获取成功"));

        } catch (Exception e) {
            logger.error("获取可回滚事件列表失败: accountId={}", accountId, e);
            return ResponseEntity.ok(ApiResponse.error("获取可回滚事件列表失败: " + e.getMessage()));
        }
    }

    /**
     * 回滚特定事件
     *
     * @param accountId 账户ID
     * @param sequenceNumber 事件序列号
     * @param rollbackReason 回滚原因
     * @return 回滚结果
     */
    @PostMapping("/{accountId}/rollback/{sequenceNumber}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> rollbackEvent(
            @PathVariable String accountId,
            @PathVariable Long sequenceNumber,
            @RequestParam(required = false, defaultValue = "用户手动回滚") String rollbackReason) {

        logger.info("接收到事件回滚请求: accountId={}, sequenceNumber={}, reason={}",
                   accountId, sequenceNumber, rollbackReason);

        try {
            Map<String, Object> result = eventSourcingService.rollbackSpecificEvent(
                accountId, sequenceNumber, rollbackReason
            );

            return ResponseEntity.ok(ApiResponse.success(result, "事件回滚成功"));

        } catch (IllegalArgumentException e) {
            logger.warn("回滚事件参数错误: accountId={}, sequenceNumber={}", accountId, sequenceNumber, e);
            return ResponseEntity.ok(ApiResponse.badRequest("参数错误: " + e.getMessage()));
        } catch (IllegalStateException e) {
            logger.warn("回滚事件状态错误: accountId={}, sequenceNumber={}", accountId, sequenceNumber, e);
            return ResponseEntity.ok(ApiResponse.error("状态错误: " + e.getMessage()));
        } catch (Exception e) {
            logger.error("回滚事件失败: accountId={}, sequenceNumber={}", accountId, sequenceNumber, e);
            return ResponseEntity.ok(ApiResponse.error("回滚事件失败: " + e.getMessage()));
        }
    }
    
    /**
     * 将 Application 层 DTO 转换为 Interfaces 层 DTO
     *
     * @param dto Application 层的事件历史 DTO
     * @return Interfaces 层的事件历史响应对象
     */
    private AccountEventHistoryResponse convertToResponse(AccountEventHistoryDto dto) {
        return new AccountEventHistoryResponse(
                dto.getEventId(),
                dto.getAggregateId(),
                dto.getEventType(),
                dto.getSequenceNumber(),
                dto.getTimestamp(),
                dto.getEventPayload(),
                dto.getEventMetadata()
        );
    }
}
