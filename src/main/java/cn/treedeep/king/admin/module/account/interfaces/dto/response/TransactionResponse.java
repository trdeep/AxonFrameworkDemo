package cn.treedeep.king.admin.module.account.interfaces.dto.response;

import cn.treedeep.king.admin.module.account.infrastructure.entity.TransactionEntry;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易响应
 */
public class TransactionResponse {

    private String id;
    private String accountId;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private LocalDateTime timestamp;
    private String description;

    public TransactionResponse() {
    }

    public TransactionResponse(String id, String accountId, String transactionType,
                              BigDecimal amount, BigDecimal balanceAfter,
                              LocalDateTime timestamp, String description) {
        this.id = id;
        this.accountId = accountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = timestamp;
        this.description = description;
    }

    /**
     * 从 TransactionEntry 实体转换为 TransactionResponse
     */
    public static TransactionResponse from(TransactionEntry transactionEntry) {
        return new TransactionResponse(
                transactionEntry.getId(),
                transactionEntry.getAccountId(),
                transactionEntry.getTransactionType(),
                transactionEntry.getAmount(),
                transactionEntry.getBalanceAfter(),
                transactionEntry.getTimestamp(),
                transactionEntry.getDescription()
        );
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}