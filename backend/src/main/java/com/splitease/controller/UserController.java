package com.splitease.controller;

import com.splitease.dto.user.UserSearchResponse;
import com.splitease.entity.User;
import com.splitease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for user-related endpoints.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserRepository userRepository;
    
    @GetMapping("/search")
    public ResponseEntity<List<UserSearchResponse>> searchUsers(@RequestParam String query) {
        if (query == null || query.trim().length() < 2) {
            return ResponseEntity.ok(List.of());
        }
        
        String searchQuery = query.trim().toLowerCase();
        
        List<User> users = userRepository.findAll().stream()
            .filter(user -> 
                user.getUsername().toLowerCase().contains(searchQuery) ||
                user.getEmail().toLowerCase().contains(searchQuery) ||
                (user.getFullName() != null && user.getFullName().toLowerCase().contains(searchQuery))
            )
            .limit(10)
            .collect(Collectors.toList());
        
        List<UserSearchResponse> response = users.stream()
            .map(user -> UserSearchResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build())
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
}
