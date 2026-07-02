package com.sentinel.sentinel_auth.dto;

public class TransactionDTO {

    private String mccCode;
    private double amount;
    private Long userId;

    public TransactionDTO() {
    }

    public String getMccCode() {
        return mccCode;
    }

    public void setMccCode(String mccCode) {
        this.mccCode = mccCode;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
