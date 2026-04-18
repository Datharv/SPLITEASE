package com.splitease.controller;

import com.splitease.dto.group.AddMemberRequest;
import com.splitease.dto.group.GroupRequest;
import com.splitease.dto.group.GroupResponse;
import com.splitease.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for group management endpoints.
 */
@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {
    
    private final GroupService groupService;
    
    @PostMapping
    public ResponseEntity<GroupResponse> createGroup(
            @Valid @RequestBody GroupRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        GroupResponse response = groupService.createGroup(request, userId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<GroupResponse> getGroup(@PathVariable Long id) {
        GroupResponse response = groupService.getGroup(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/my-groups")
    public ResponseEntity<Page<GroupResponse>> getMyGroups(
            Authentication authentication,
            Pageable pageable) {
        Long userId = (Long) authentication.getPrincipal();
        Page<GroupResponse> groups = groupService.getUserGroups(userId, pageable);
        return ResponseEntity.ok(groups);
    }
    
    @PostMapping("/{id}/members")
    public ResponseEntity<GroupResponse> addMember(
            @PathVariable Long id,
            @Valid @RequestBody AddMemberRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        GroupResponse response = groupService.addMember(id, request, userId);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long groupId,
            @PathVariable Long userId,
            Authentication authentication) {
        Long requesterId = (Long) authentication.getPrincipal();
        groupService.removeMember(groupId, userId, requesterId);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        groupService.deleteGroup(id, userId);
        return ResponseEntity.noContent().build();
    }
}
