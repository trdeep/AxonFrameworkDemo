package cn.treedeep.king.admin.module.account.interfaces.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.util.Map;

/**
 * 账户事件历史响应
 *
 * 用于事件溯源展示，包含事件的详细信息
 */
public class AccountEventHistoryResponse {

    private String eventId;
    private String aggregateId;
    private String eventType;
    private Long sequenceNumber;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Instant timestamp;

    private Map<String, Object> eventPayload;
    private Map<String, String> eventMetadata;

    public AccountEventHistoryResponse() {
    }

    public AccountEventHistoryResponse(String eventId, String aggregateId, String eventType,
                                     Long sequenceNumber, Instant timestamp,
                                     Map<String, Object> eventPayload, Map<String, String> eventMetadata) {
        this.eventId = eventId;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.sequenceNumber = sequenceNumber;
        this.timestamp = timestamp;
        this.eventPayload = eventPayload;
        this.eventMetadata = eventMetadata;
    }

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public void setAggregateId(String aggregateId) {
        this.aggregateId = aggregateId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Long getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(Long sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, Object> getEventPayload() {
        return eventPayload;
    }

    public void setEventPayload(Map<String, Object> eventPayload) {
        this.eventPayload = eventPayload;
    }

    public Map<String, String> getEventMetadata() {
        return eventMetadata;
    }

    public void setEventMetadata(Map<String, String> eventMetadata) {
        this.eventMetadata = eventMetadata;
    }

    @Override
    public String toString() {
        return "AccountEventHistoryResponse{" +
                "eventId='" + eventId + '\'' +
                ", aggregateId='" + aggregateId + '\'' +
                ", eventType='" + eventType + '\'' +
                ", sequenceNumber=" + sequenceNumber +
                ", timestamp=" + timestamp +
                ", eventPayload=" + eventPayload +
                ", eventMetadata=" + eventMetadata +
                '}';
    }
}
