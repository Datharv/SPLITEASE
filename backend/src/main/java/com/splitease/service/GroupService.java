package com.splitease.service;

import com.splitease.dto.group.AddMemberRequest;
import com.splitease.dto.group.GroupRequest;
import com.splitease.dto.group.GroupResponse;
import com.splitease.entity.Group;
import com.splitease.entity.GroupMember;
import com.splitease.entity.User;
import com.splitease.enums.GroupRole;
import com.splitease.exception.BadRequestException;
import com.splitease.exception.ResourceNotFoundException;
import com.splitease.repository.GroupMemberRepository;
import com.splitease.repository.GroupRepository;
import com.splitease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupService {
    
    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public GroupResponse createGroup(GroupRequest request, Long creatorId) {
        log.debug("Creating group: {}", request.getName());
        
        User creator = userRepository.findById(creatorId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Create group
        Group group = Group.builder()
            .name(request.getName())
            .description(request.getDescription())
            .createdBy(creator)
            .active(true)
            .build();
        
        group = groupRepository.save(group);
        
        // Add creator as admin
        GroupMember adminMember = GroupMember.builder()
            .group(group)
            .user(creator)
            .role(GroupRole.ADMIN)
            .active(true)
            .build();
        
        groupMemberRepository.save(adminMember);
        group.getMembers().add(adminMember);
        
        log.info("Group created: {} by user: {}", group.getId(), creatorId);
        
        return mapToResponse(group);
    }
    
    @Transactional(readOnly = true)
    public GroupResponse getGroup(Long id) {
        Group group = groupRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        return mapToResponse(group);
    }
    
    @Transactional(readOnly = true)
    public Page<GroupResponse> getUserGroups(Long userId, Pageable pageable) {
        return groupRepository.findGroupsByUserId(userId, pageable)
            .map(this::mapToResponse);
    }
    
    @Transactional
    public GroupResponse addMember(Long groupId, AddMemberRequest request, Long requesterId) {
        log.debug("Adding member {} to group {}", request.getUserId(), groupId);
        
        Group group = groupRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        
        // Verify requester is admin
        verifyAdmin(groupId, requesterId);
        
        // Check if user already a member
        if (groupMemberRepository.existsByGroupIdAndUserIdAndActiveTrue(groupId, request.getUserId())) {
            throw new BadRequestException("User is already a member of this group");
        }
        
        User newMember = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        GroupMember groupMember = GroupMember.builder()
            .group(group)
            .user(newMember)
            .role(request.getRole() != null ? request.getRole() : GroupRole.MEMBER)
            .active(true)
            .build();
        
        groupMemberRepository.save(groupMember);
        
        log.info("Added member {} to group {}", request.getUserId(), groupId);
        
        return mapToResponse(group);
    }
    
    @Transactional
    public void removeMember(Long groupId, Long userId, Long requesterId) {
        log.debug("Removing member {} from group {}", userId, groupId);
        
        // Verify requester is admin
        verifyAdmin(groupId, requesterId);
        
        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Member not found in group"));
        
        member.setActive(false);
        groupMemberRepository.save(member);
        
        log.info("Removed member {} from group {}", userId, groupId);
    }
    
    @Transactional
    public void deleteGroup(Long groupId, Long requesterId) {
        log.debug("Deleting group: {}", groupId);
        
        Group group = groupRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        
        // Verify requester is admin
        verifyAdmin(groupId, requesterId);
        
        group.setActive(false);
        groupRepository.save(group);
        
        log.info("Deleted group: {}", groupId);
    }
    
    private void verifyAdmin(Long groupId, Long userId) {
        groupMemberRepository.findByGroupIdAndUserIdAndRole(groupId, userId, GroupRole.ADMIN)
            .orElseThrow(() -> new BadRequestException("Only group admins can perform this action"));
    }
    
    private GroupResponse mapToResponse(Group group) {
        List<GroupResponse.MemberResponse> members = group.getMembers().stream()
            .filter(GroupMember::getActive)
            .map(member -> GroupResponse.MemberResponse.builder()
                .userId(member.getUser().getId())
                .username(member.getUser().getUsername())
                .fullName(member.getUser().getFullName())
                .role(member.getRole())
                .active(member.getActive())
                .joinedAt(member.getJoinedAt())
                .build())
            .collect(Collectors.toList());
        
        return GroupResponse.builder()
            .id(group.getId())
            .name(group.getName())
            .description(group.getDescription())
            .createdById(group.getCreatedBy().getId())
            .createdByName(group.getCreatedBy().getFullName() != null ? 
                group.getCreatedBy().getFullName() : group.getCreatedBy().getUsername())
            .active(group.getActive())
            .members(members)
            .createdAt(group.getCreatedAt())
            .updatedAt(group.getUpdatedAt())
            .build();
    }
}
