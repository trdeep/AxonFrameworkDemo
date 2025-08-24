package cn.treedeep.king.admin.module.account.infrastructure.entity;

import cn.treedeep.king.admin.module.account.domain.aggregate.AccountStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.Comment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户摘要实体
 *
 * 这是查询侧的数据模型，用于存储账户的当前状态信息。
 * 通过事件投影来更新这个实体的数据。
 */
@Entity
@Table(name = "account_summary")
@Comment("账户摘要表")
public class AccountSummary {

    @Id
    @Comment("账户唯一标识ID")
    private String accountId;

    @Column(unique = true, nullable = false)
    @Comment("账户号码，唯一标识")
    private String accountNumber;

    @Column(nullable = false)
    @Comment("账户持有人姓名")
    private String holderName;

    @Column(nullable = false)
    @Comment("关联的用户ID")
    private String userId;

    @Column(nullable = false, precision = 19, scale = 2)
    @Comment("账户当前余额")
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Comment("账户状态（ACTIVE-活跃，FROZEN-冻结）")
    private AccountStatus status;

    @Column(nullable = false)
    @Comment("账户创建时间")
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @Comment("账户最后更新时间")
    private LocalDateTime updatedAt;

    /**
     * 默认构造函数，JPA 需要
     */
    public AccountSummary() {
    }

    /**
     * 构造函数
     */
    public AccountSummary(String accountId, String accountNumber, String holderName,
                         String userId, BigDecimal balance, AccountStatus status) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.userId = userId;
        this.balance = balance;
        this.status = status;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 更新余额
     */
    public void updateBalance(BigDecimal newBalance) {
        this.balance = newBalance;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 更新状态
     */
    public void updateStatus(AccountStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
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
