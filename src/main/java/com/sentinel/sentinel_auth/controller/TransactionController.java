package com.sentinel.sentinel_auth.controller;

import com.sentinel.sentinel_auth.dto.TransactionRequestDTO;
import com.sentinel.sentinel_auth.dto.TransactionResponseDTO;
import com.sentinel.sentinel_auth.service.TransactionEngineService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionEngineService transactionEngineService;

    public TransactionController(TransactionEngineService transactionEngineService) {
        this.transactionEngineService = transactionEngineService;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<TransactionResponseDTO> evaluateTransaction(@Valid @RequestBody TransactionRequestDTO request) {
        TransactionResponseDTO response = transactionEngineService.evaluateTransaction(request);
        return ResponseEntity.ok(response);
    }
}