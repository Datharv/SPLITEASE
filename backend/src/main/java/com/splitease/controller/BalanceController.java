package com.splitease.controller;

import com.splitease.dto.balance.BalanceResponse;
import com.splitease.service.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for balance calculation endpoints.
 */
@RestController
@RequestMapping("/api/balances")
@RequiredArgsConstructor
public class BalanceController {
    
    private final BalanceService balanceService;
    
    @GetMapping("/group/{groupId}")
    public ResponseEntity<BalanceResponse> getGroupBalance(@PathVariable Long groupId) {
        BalanceResponse response = balanceService.calculateGroupBalance(groupId);
        return ResponseEntity.ok(response);
    }
}
