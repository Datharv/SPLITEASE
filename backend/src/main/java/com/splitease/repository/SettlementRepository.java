package com.splitease.repository;

import com.splitease.entity.Settlement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    
    Page<Settlement> findByGroupId(Long groupId, Pageable pageable);
    
    List<Settlement> findByGroupId(Long groupId);
    
    @Query("SELECT s FROM Settlement s WHERE s.group.id = :groupId AND (s.payer.id = :userId OR s.payee.id = :userId)")
    List<Settlement> findByGroupIdAndUserId(@Param("groupId") Long groupId, @Param("userId") Long userId);
    
    List<Settlement> findByPayerId(Long payerId);
    
    List<Settlement> findByPayeeId(Long payeeId);
}
