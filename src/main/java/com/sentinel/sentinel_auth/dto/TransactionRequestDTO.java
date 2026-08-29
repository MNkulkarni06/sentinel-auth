package com.sentinel.sentinel_auth.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class TransactionRequestDTO {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0") //  Fixed for BigDecimal currency
    private BigDecimal amount;

    @NotBlank(message = "MCC Code is required") // Ensures empty strings like "" or " " are also rejected
    private String mccCode;

    public TransactionRequestDTO() {}

    public TransactionRequestDTO(Long userId, BigDecimal amount, String mccCode) {
        this.userId = userId;
        this.amount = amount;
        this.mccCode = mccCode;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getMccCode() { return mccCode; }
    public void setMccCode(String mccCode) { this.mccCode = mccCode; }
}