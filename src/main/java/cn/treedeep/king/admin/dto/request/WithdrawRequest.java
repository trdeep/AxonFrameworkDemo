package cn.treedeep.king.admin.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 取款请求
 */
public class WithdrawRequest {

    @NotNull(message = "取款金额不能为空")
    @DecimalMin(value = "0.01", message = "取款金额必须大于0")
    private BigDecimal amount;

    public WithdrawRequest() {
    }

    public WithdrawRequest(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "WithdrawRequest{" +
                "amount=" + amount +
                '}';
    }
}