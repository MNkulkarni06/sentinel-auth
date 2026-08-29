package com.sentinel.sentinel_auth.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "audit_logs",
        indexes = {
                @Index(name = "idx_audit_user_timestamp", columnList = "user_id, timestamp")
        }
)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "mcc_code", nullable = false, length = 10)
    private String mccCode;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(name = "rejection_reason", length = 255)
    private String rejectionReason;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public Transaction() {}

    public Transaction(Long userId, BigDecimal amount, String mccCode, String status, String rejectionReason, LocalDateTime timestamp) {
        this.userId = userId;
        this.amount = amount;
        this.mccCode = mccCode;
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.timestamp = timestamp;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public BigDecimal getAmount() { return amount; }
    public String getMccCode() { return mccCode; }
    public String getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }
    public LocalDateTime getTimestamp() { return timestamp; }
}