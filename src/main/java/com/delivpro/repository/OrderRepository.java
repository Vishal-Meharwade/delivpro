// repository/OrderRepository.java
package com.delivpro.repository;

import com.delivpro.enums.OrderStatus;
import com.delivpro.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Order> findByBranchIdOrderByCreatedAtDesc(Long branchId);
    List<Order> findByBranchIdAndStatusOrderByCreatedAtDesc(Long branchId, OrderStatus status);
    List<Order> findByDeliveryBoyIdAndStatusOrderByCreatedAtDesc(Long deliveryBoyId, OrderStatus status);
    Optional<Order> findByOrderNumber(String orderNumber);

    @Query("""
        SELECT o FROM Order o
        WHERE o.branch.id = :branchId
        AND o.createdAt BETWEEN :from AND :to
        ORDER BY o.createdAt DESC
    """)
    List<Order> findByBranchAndDateRange(Long branchId, LocalDateTime from, LocalDateTime to);

    @Query("""
        SELECT o FROM Order o
        WHERE o.status = 'PLACED'
        AND o.cancellationDeadline < :now
    """)
    List<Order> findExpiredPendingOrders(LocalDateTime now);
}