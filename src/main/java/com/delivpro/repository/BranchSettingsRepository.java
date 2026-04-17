// repository/BranchSettingsRepository.java
package com.delivpro.repository;

import com.delivpro.model.BranchSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BranchSettingsRepository extends JpaRepository<BranchSettings, Long> {
    Optional<BranchSettings> findByBranchIdAndKey(Long branchId, String key);
    List<BranchSettings> findByBranchId(Long branchId);
}