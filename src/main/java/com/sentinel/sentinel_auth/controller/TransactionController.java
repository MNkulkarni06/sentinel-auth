package com.sentinel.sentinel_auth.controller;

import com.sentinel.sentinel_auth.dto.TransactionRequestDTO;
import com.sentinel.sentinel_auth.dto.TransactionResponseDTO;
import com.sentinel.sentinel_auth.entity.Transaction;
import com.sentinel.sentinel_auth.entity.User;
import com.sentinel.sentinel_auth.repository.UserRepository;
import com.sentinel.sentinel_auth.service.TransactionEngineService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionEngineService transactionEngineService;
    private final UserRepository userRepository;

    public TransactionController(TransactionEngineService transactionEngineService, UserRepository userRepository) {
        this.transactionEngineService = transactionEngineService;
        this.userRepository = userRepository;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<TransactionResponseDTO> evaluateTransaction(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody TransactionRequestDTO request) {

        validatePrincipalAccess(principal, request.getUserId());
        TransactionResponseDTO response = transactionEngineService.evaluateTransaction(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<Page<Transaction>> getTransactionHistory(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long userId,
            Pageable pageable) {

        validatePrincipalAccess(principal, userId);
        return ResponseEntity.ok(transactionEngineService.getTransactionHistory(userId, pageable));
    }

    private void validatePrincipalAccess(UserDetails principal, Long targetUserId) {
        User user = userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User identity not found"));

        if (!user.getId().equals(targetUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden: Cannot transact or inspect other user accounts");
        }
    }
}