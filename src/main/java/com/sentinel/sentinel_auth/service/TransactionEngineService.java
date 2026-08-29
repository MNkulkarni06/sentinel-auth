package com.sentinel.sentinel_auth.service;

import com.sentinel.sentinel_auth.dto.TransactionRequestDTO;
import com.sentinel.sentinel_auth.dto.TransactionResponseDTO;
import com.sentinel.sentinel_auth.entity.Restriction;
import com.sentinel.sentinel_auth.entity.Transaction;
import com.sentinel.sentinel_auth.entity.User;
import com.sentinel.sentinel_auth.repository.RestrictionRepository;
import com.sentinel.sentinel_auth.repository.TransactionRepository;
import com.sentinel.sentinel_auth.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class TransactionEngineService {

    private final UserRepository userRepository;
    private final RestrictionRepository restrictionRepository;
    private final TransactionRepository transactionRepository;

    public TransactionEngineService(UserRepository userRepository,
                                    RestrictionRepository restrictionRepository,
                                    TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.restrictionRepository = restrictionRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResponseDTO evaluateTransaction(TransactionRequestDTO request) {
        // Concurrency Guard: Acquire Pessimistic Write Lock on User Entity
        User user = userRepository.findByIdWithLock(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + request.getUserId()));

        // Rule 1: Velocity Check (Reject if > 5 transactions in last 10 minutes)
        LocalDateTime tenMinutesAgo = LocalDateTime.now().minusMinutes(10);
        long recentTxCount = transactionRepository.countByUserIdAndTimestampAfter(user.getId(), tenMinutesAgo);
        if (recentTxCount >= 5) {
            return rejectAndSave(user, request, "REJECTED_VELOCITY", "Velocity Limit Exceeded: More than 5 transactions in 10 minutes.");
        }

        // Rule 2: Balance Check
        if (user.getCurrentBalance().compareTo(request.getAmount()) < 0) {
            return rejectAndSave(user, request, "REJECTED_INSUFFICIENT_FUNDS", "Insufficient balance for this transaction.");
        }

        // Rule 3: MCC Firewall & 48-Hour Vault Check (Acquires Pessimistic Write Lock on Restriction)
        Optional<Restriction> restrictionOpt = restrictionRepository.findByUserIdAndMccCodeWithLock(user.getId(), request.getMccCode());
        if (restrictionOpt.isPresent()) {
            Restriction restriction = restrictionOpt.get();

            if (restriction.isLocked()) {
                LocalDateTime unlockTime = restriction.getRequestUnlockTime();

                // Auto-unlock if 48-hour cooling-off duration has elapsed
                if (unlockTime != null && unlockTime.plusHours(48).isBefore(LocalDateTime.now())) {
                    restriction.setLocked(false);
                    restrictionRepository.save(restriction);
                } else {
                    String reason = (unlockTime == null)
                            ? "MCC Category " + request.getMccCode() + " is currently locked."
                            : "MCC Category " + request.getMccCode() + " is in 48-hour cooling-off period until " + unlockTime.plusHours(48);
                    return rejectAndSave(user, request, "REJECTED_MCC_FIREWALL", reason);
                }
            }
        }

        // Approval Path: Balance Deduction & Audit Persistence
        user.setCurrentBalance(user.getCurrentBalance().subtract(request.getAmount()));
        userRepository.save(user);

        Transaction tx = new Transaction(user.getId(), request.getAmount(), request.getMccCode(), "APPROVED", "Transaction evaluated successfully.", LocalDateTime.now());
        transactionRepository.save(tx);

        return new TransactionResponseDTO(tx.getId(), user.getId(), "APPROVED", "Transaction Approved", user.getCurrentBalance());
    }

    @Transactional(readOnly = true)
    public Page<Transaction> getTransactionHistory(Long userId, Pageable pageable) {
        return transactionRepository.findByUserIdOrderByTimestampDesc(userId, pageable);
    }

    private TransactionResponseDTO rejectAndSave(User user, TransactionRequestDTO request, String status, String reason) {
        Transaction tx = new Transaction(user.getId(), request.getAmount(), request.getMccCode(), status, reason, LocalDateTime.now());
        transactionRepository.save(tx);

        return new TransactionResponseDTO(tx.getId(), user.getId(), status, reason, user.getCurrentBalance());
    }
}