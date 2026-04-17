// repository/BranchStaffRepository.java
package com.delivpro.repository;

import com.delivpro.enums.UserRole;
import com.delivpro.model.BranchStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BranchStaffRepository extends JpaRepository<BranchStaff, Long> {
    List<BranchStaff> findByBranchIdAndIsActive(Long branchId, Boolean isActive);
    Optional<BranchStaff> findByBranchIdAndUserId(Long branchId, Long userId);
    boolean existsByBranchIdAndUserId(Long branchId, Long userId);

    @Query("""
        SELECT bs FROM BranchStaff bs
        JOIN bs.user u
        WHERE bs.branch.id = :branchId
        AND u.role = :role
        AND bs.isActive = true
    """)
    List<BranchStaff> findActiveStaffByRole(Long branchId, UserRole role);
}