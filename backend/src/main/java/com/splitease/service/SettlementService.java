package com.splitease.service;

import com.splitease.dto.settlement.SettlementRequest;
import com.splitease.dto.settlement.SettlementResponse;
import com.splitease.entity.Group;
import com.splitease.entity.Settlement;
import com.splitease.entity.User;
import com.splitease.exception.BadRequestException;
import com.splitease.exception.ResourceNotFoundException;
import com.splitease.repository.GroupRepository;
import com.splitease.repository.SettlementRepository;
import com.splitease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class SettlementService {
    
    private final SettlementRepository settlementRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public SettlementResponse createSettlement(SettlementRequest request) {
        log.debug("Creating settlement from {} to {}", request.getPayerId(), request.getPayeeId());
        
        // Validate
        if (request.getPayerId().equals(request.getPayeeId())) {
            throw new BadRequestException("Payer and payee cannot be the same user");
        }
        
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Settlement amount must be positive");
        }
        
        // Fetch entities
        Group group = groupRepository.findById(request.getGroupId())
            .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        
        User payer = userRepository.findById(request.getPayerId())
            .orElseThrow(() -> new ResourceNotFoundException("Payer not found"));
        
        User payee = userRepository.findById(request.getPayeeId())
            .orElseThrow(() -> new ResourceNotFoundException("Payee not found"));
        
        // Create settlement
        Settlement settlement = Settlement.builder()
            .group(group)
            .payer(payer)
            .payee(payee)
            .amount(request.getAmount())
            .notes(request.getNotes())
            .settlementDate(request.getSettlementDate() != null ? 
                request.getSettlementDate() : LocalDateTime.now())
            .currency(request.getCurrency())
            .build();
        
        settlement = settlementRepository.save(settlement);
        
        log.info("Settlement created: {} paid {} to {}", 
            payer.getUsername(), request.getAmount(), payee.getUsername());
        
        return mapToResponse(settlement);
    }
    
    @Transactional(readOnly = true)
    public Page<SettlementResponse> getGroupSettlements(Long groupId, Pageable pageable) {
        return settlementRepository.findByGroupId(groupId, pageable)
            .map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public SettlementResponse getSettlement(Long id) {
        Settlement settlement = settlementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Settlement not found"));
        return mapToResponse(settlement);
    }
    
    private SettlementResponse mapToResponse(Settlement settlement) {
        return SettlementResponse.builder()
            .id(settlement.getId())
            .groupId(settlement.getGroup().getId())
            .groupName(settlement.getGroup().getName())
            .payerId(settlement.getPayer().getId())
            .payerName(settlement.getPayer().getFullName() != null ? 
                settlement.getPayer().getFullName() : settlement.getPayer().getUsername())
            .payeeId(settlement.getPayee().getId())
            .payeeName(settlement.getPayee().getFullName() != null ? 
                settlement.getPayee().getFullName() : settlement.getPayee().getUsername())
            .amount(settlement.getAmount())
            .notes(settlement.getNotes())
            .settlementDate(settlement.getSettlementDate())
            .currency(settlement.getCurrency())
            .createdAt(settlement.getCreatedAt())
            .build();
    }
}
