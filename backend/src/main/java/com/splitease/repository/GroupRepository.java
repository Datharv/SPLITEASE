package com.splitease.repository;

import com.splitease.entity.Group;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    
    @Query("SELECT g FROM Group g JOIN g.members m WHERE m.user.id = :userId AND m.active = true AND g.active = true")
    Page<Group> findGroupsByUserId(@Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT g FROM Group g JOIN g.members m WHERE m.user.id = :userId AND m.active = true AND g.active = true")
    List<Group> findGroupsByUserId(@Param("userId") Long userId);
    
    List<Group> findByCreatedById(Long userId);
}
