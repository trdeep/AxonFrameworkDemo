package cn.treedeep.king.admin.module.account.infrastructure.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Comment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易记录实体
 *
 * 用于存储所有的交易记录，包括存款、取款等操作。
 */
@Entity
@Table(name = "transaction_entry")
@Comment("交易记录表")
public class TransactionEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Comment("交易记录唯一标识ID")
    private String id;

    @Column(nullable = false)
    @Comment("关联的账户ID")
    private String accountId;

    @Column(nullable = false)
    @Comment("交易类型（DEPOSIT-存款，WITHDRAW-取款，INITIAL_DEPOSIT-初始存款）")
    private String transactionType;

    @Column(nullable = false, precision = 19, scale = 2)
    @Comment("交易金额")
    private BigDecimal amount;

    @Column(nullable = false, precision = 19, scale = 2)
    @Comment("交易后账户余额")
    private BigDecimal balanceAfter;

    @Column(nullable = false)
    @Comment("交易发生时间")
    private LocalDateTime timestamp;

    @Comment("交易描述信息")
    private String description;

    /**
     * 默认构造函数，JPA 需要
     */
    public TransactionEntry() {
    }

    /**
     * 构造函数
     */
    public TransactionEntry(String accountId, String transactionType, BigDecimal amount,
                           BigDecimal balanceAfter, String description) {
        this.accountId = accountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.timestamp = LocalDateTime.now();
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
