package cn.treedeep.king.admin.module.account.interfaces.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 创建账户请求
 */
public class CreateAccountRequest {

    @NotBlank(message = "账户号不能为空")
    private String accountNumber;

    @NotBlank(message = "持卡人姓名不能为空")
    private String holderName;

    @NotBlank(message = "用户ID不能为空")
    private String userId;

    @NotNull(message = "初始存款金额不能为空")
    @DecimalMin(value = "0.0", message = "初始存款金额不能为负数")
    private BigDecimal initialDeposit;

    public CreateAccountRequest() {
    }

    public CreateAccountRequest(String accountNumber, String holderName, String userId, BigDecimal initialDeposit) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.userId = userId;
        this.initialDeposit = initialDeposit;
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

    public BigDecimal getInitialDeposit() {
        return initialDeposit;
    }

    public void setInitialDeposit(BigDecimal initialDeposit) {
        this.initialDeposit = initialDeposit;
    }

    @Override
    public String toString() {
        return "CreateAccountRequest{" +
                "accountNumber='" + accountNumber + '\'' +
                ", holderName='" + holderName + '\'' +
                ", userId='" + userId + '\'' +
                ", initialDeposit=" + initialDeposit +
                '}';
    }
}