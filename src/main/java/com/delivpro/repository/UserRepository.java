// repository/UserRepository.java
package com.delivpro.repository;

import com.delivpro.enums.UserRole;
import com.delivpro.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhone(String phone);
    Optional<User> findByFirebaseUid(String firebaseUid);
    boolean existsByPhone(String phone);
    List<User> findByRoleAndIsActive(UserRole role, Boolean isActive);
}