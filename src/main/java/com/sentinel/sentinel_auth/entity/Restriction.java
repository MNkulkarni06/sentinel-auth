package com.sentinel.sentinel_auth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "restrictions")
public class Restriction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "category_name", nullable = false)
    private String categoryName;

    @Column(name = "mcc_code", nullable = false)
    private String mccCode;

    @Column(name = "is_locked")
    private boolean isLocked = true;

    @Column(name = "request_unlock_time")
    private LocalDateTime requestUnlockTime;

    public Restriction() {}

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getMccCode() { return mccCode; }
    public void setMccCode(String mccCode) { this.mccCode = mccCode; }
    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }
    public LocalDateTime getRequestUnlockTime() { return requestUnlockTime; }
    public void setRequestUnlockTime(LocalDateTime requestUnlockTime) { this.requestUnlockTime = requestUnlockTime; }
}