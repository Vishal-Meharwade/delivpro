// repository/OrderItemRepository.java
package com.delivpro.repository;

import com.delivpro.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);

    @Query("""
        SELECT oi.name, SUM(oi.quantity) as totalQty, SUM(oi.totalPrice) as totalRevenue
        FROM OrderItem oi
        JOIN oi.order o
        WHERE o.branch.id = :branchId
        AND o.createdAt BETWEEN :from AND :to
        AND o.status = 'DELIVERED'
        GROUP BY oi.name
        ORDER BY totalQty DESC
    """)
    List<Object[]> findPopularItems(Long branchId, LocalDateTime from, LocalDateTime to);
}