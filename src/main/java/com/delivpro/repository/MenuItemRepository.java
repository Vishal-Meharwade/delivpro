// repository/MenuItemRepository.java
package com.delivpro.repository;

import com.delivpro.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByCategoryIdAndIsActiveTrueOrderBySortOrderAsc(Long categoryId);
    List<MenuItem> findByBranchIdAndIsActiveTrue(Long branchId);

    @Query("""
        SELECT mi FROM MenuItem mi
        WHERE mi.branch.id = :branchId
        AND mi.isActive = true
        AND mi.isAvailable = true
        ORDER BY mi.category.id, mi.sortOrder ASC
    """)
    List<MenuItem> findAvailableItemsByBranch(Long branchId);
}