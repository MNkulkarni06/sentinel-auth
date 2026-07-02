package com.sentinel.sentinel_auth.controller;

import com.sentinel.sentinel_auth.dto.TransactionDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/sentinel")
public class TransactionController {

    private static final Map<Long, String> restrictionsTable = new HashMap<>();

    static {
        restrictionsTable.put(4902L, "7995");
    }

    @PostMapping("/transactions")
    public ResponseEntity<Map<String, Object>> evaluateTransaction(@RequestBody TransactionDTO dto) {
        Map<String, Object> response = new LinkedHashMap<>();


        Long incomingUser = dto.getUserId();
        String incomingMcc = dto.getMccCode();

        String blockedMcc = restrictionsTable.get(incomingUser);

        if (blockedMcc != null && blockedMcc.equals(incomingMcc)) {
            response.put("status", "REJECT");
            response.put("reason", "MCC Firewall Triggered: Category Blocked");

            return ResponseEntity.badRequest().body(response);
        } else {
            response.put("status", "APPROVED");
            response.put("message", "Transaction authorized safely");

            return ResponseEntity.ok(response);
        }
    }


}
