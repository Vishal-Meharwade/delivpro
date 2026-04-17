// repository/BranchRepository.java
package com.delivpro.repository;

import com.delivpro.model.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
    List<Branch> findByOwnerId(Long ownerId);
    Optional<Branch> findByOwnerIdAndIsOpenTrue(Long ownerId);
}