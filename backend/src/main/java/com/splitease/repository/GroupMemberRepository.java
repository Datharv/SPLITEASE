package com.splitease.repository;

import com.splitease.entity.GroupMember;
import com.splitease.enums.GroupRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    
    Optional<GroupMember> findByGroupIdAndUserId(Long groupId, Long userId);
    
    List<GroupMember> findByGroupIdAndActiveTrue(Long groupId);
    
    List<GroupMember> findByUserIdAndActiveTrue(Long userId);
    
    @Query("SELECT gm FROM GroupMember gm WHERE gm.group.id = :groupId AND gm.user.id = :userId AND gm.role = :role AND gm.active = true")
    Optional<GroupMember> findByGroupIdAndUserIdAndRole(
        @Param("groupId") Long groupId, 
        @Param("userId") Long userId, 
        @Param("role") GroupRole role
    );
    
    Boolean existsByGroupIdAndUserIdAndActiveTrue(Long groupId, Long userId);
}
