package com.sentinel.sentinel_auth.dto;

import java.math.BigDecimal;

public class TransactionResponseDTO {

    private Long transactionId;
    private Long userId;
    private String status;
    private String message;
    private BigDecimal remainingBalance;

    public TransactionResponseDTO() {}

    public TransactionResponseDTO(Long transactionId, Long userId, String status, String message, BigDecimal remainingBalance) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.status = status;
        this.message = message;
        this.remainingBalance = remainingBalance;
    }

    public Long getTransactionId() { return transactionId; }
    public Long getUserId() { return userId; }
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public BigDecimal getRemainingBalance() { return remainingBalance; }
}