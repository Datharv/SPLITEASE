package com.splitease.dto.group;

import com.splitease.enums.GroupRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddMemberRequest {
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    private GroupRole role = GroupRole.MEMBER;
}
