package cn.treedeep.king.admin.module.account.interfaces.dto.response;

import cn.treedeep.king.admin.module.account.domain.aggregate.AccountStatus;
import cn.treedeep.king.admin.module.account.infrastructure.entity.AccountSummary;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户响应
 */
public class AccountResponse {

    private String accountId;
    private String accountNumber;
    private String holderName;
    private String userId;  // 关联的用户ID
    private BigDecimal balance;
    private AccountStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AccountResponse() {
    }

    public AccountResponse(String accountId, String accountNumber, String holderName,
                          String userId, BigDecimal balance, AccountStatus status,
                          LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.userId = userId;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * 从 AccountSummary 实体转换为 AccountResponse
     */
    public static AccountResponse from(AccountSummary accountSummary) {
        return new AccountResponse(
                accountSummary.getAccountId(),
                accountSummary.getAccountNumber(),
                accountSummary.getHolderName(),
                accountSummary.getUserId(),
                accountSummary.getBalance(),
                accountSummary.getStatus(),
                accountSummary.getCreatedAt(),
                accountSummary.getUpdatedAt()
        );
    }

    // Getters and Setters
    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}