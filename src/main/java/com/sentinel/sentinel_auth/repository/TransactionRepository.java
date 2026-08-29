package com.sentinel.sentinel_auth.repository;

import com.sentinel.sentinel_auth.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    long countByUserIdAndTimestampAfter(Long userId, LocalDateTime timestamp);

    Page<Transaction> findByUserIdOrderByTimestampDesc(Long userId, Pageable pageable);
}