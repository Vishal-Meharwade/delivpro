// repository/FcmTokenRepository.java
package com.delivpro.repository;

import com.delivpro.model.FcmToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {
    List<FcmToken> findByUserIdAndIsActiveTrue(Long userId);
    Optional<FcmToken> findByToken(String token);
    boolean existsByToken(String token);
}