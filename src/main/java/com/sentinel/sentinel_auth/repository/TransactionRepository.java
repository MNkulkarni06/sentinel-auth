package com.sentinel.sentinel_auth.repository;

import com.sentinel.sentinel_auth.entity.Transaction;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
@EnableJpaRepositories(basePackages = "com.sentinel.sentinel_auth.repository")
@EntityScan(basePackages = "com.sentinel.sentinel_auth.entity")
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Velocity check: count transactions made after a specific timestamp
    long countByUserIdAndTimestampAfter(Long userId, LocalDateTime timestamp);
}