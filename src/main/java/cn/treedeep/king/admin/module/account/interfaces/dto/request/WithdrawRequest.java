package cn.treedeep.king.admin.module.account.interfaces.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 取款请求
 */
public class WithdrawRequest {

    @NotNull(message = "取款金额不能为空")
    @DecimalMin(value = "0.01", message = "取款金额必须大于0")
    private BigDecimal amount;

    @NotBlank(message = "用户密码不能为空")
    private String userPassword;

    public WithdrawRequest() {
    }

    public WithdrawRequest(BigDecimal amount, String userPassword) {
        this.amount = amount;
        this.userPassword = userPassword;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    @Override
    public String toString() {
        return "WithdrawRequest{" +
                "amount=" + amount +
                ", userPassword='[HIDDEN]'" +
                '}';
    }
}