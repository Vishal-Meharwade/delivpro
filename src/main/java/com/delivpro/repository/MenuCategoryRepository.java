// repository/MenuCategoryRepository.java
package com.delivpro.repository;

import com.delivpro.model.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {
    List<MenuCategory> findByBranchIdAndIsActiveTrueOrderBySortOrderAsc(Long branchId);
    boolean existsByBranchIdAndNameIgnoreCase(Long branchId, String name);
}