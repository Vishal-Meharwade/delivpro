// repository/PaymentAttemptRepository.java
package com.delivpro.repository;

import com.delivpro.model.PaymentAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PaymentAttemptRepository extends JpaRepository<PaymentAttempt, Long> {
    Optional<PaymentAttempt> findTopByOrderIdOrderByCreatedAtDesc(Long orderId);
    boolean existsByUtrNumber(String utrNumber);
}