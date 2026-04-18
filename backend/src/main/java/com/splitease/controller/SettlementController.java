package com.splitease.controller;

import com.splitease.dto.settlement.SettlementRequest;
import com.splitease.dto.settlement.SettlementResponse;
import com.splitease.service.SettlementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for settlement management endpoints.
 */
@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
public class SettlementController {
    
    private final SettlementService settlementService;
    
    @PostMapping
    public ResponseEntity<SettlementResponse> createSettlement(@Valid @RequestBody SettlementRequest request) {
        SettlementResponse response = settlementService.createSettlement(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SettlementResponse> getSettlement(@PathVariable Long id) {
        SettlementResponse response = settlementService.getSettlement(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/group/{groupId}")
    public ResponseEntity<Page<SettlementResponse>> getGroupSettlements(
            @PathVariable Long groupId,
            Pageable pageable) {
        Page<SettlementResponse> settlements = settlementService.getGroupSettlements(groupId, pageable);
        return ResponseEntity.ok(settlements);
    }
}
