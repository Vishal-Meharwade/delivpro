// service/impl/ReportServiceImpl.java
package com.delivpro.service.impl;

import com.delivpro.dto.response.ReportResponse;
import com.delivpro.enums.OrderStatus;
import com.delivpro.exception.ResourceNotFoundException;
import com.delivpro.model.Order;
import com.delivpro.repository.BranchRepository;
import com.delivpro.repository.OrderItemRepository;
import com.delivpro.repository.OrderRepository;
import com.delivpro.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final BranchRepository branchRepository;

    @Override
    public ReportResponse getDailyReport(Long ownerId) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDateTime.now();
        return buildReport(ownerId, start, end);
    }

    @Override
    public ReportResponse getWeeklyReport(Long ownerId) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(7);
        return buildReport(ownerId, start, end);
    }

    @Override
    public ReportResponse getMonthlyReport(Long ownerId) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(30);
        return buildReport(ownerId, start, end);
    }

    @Override
    public ReportResponse getCustomReport(Long ownerId, String from, String to) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDateTime start = LocalDate.parse(from, formatter).atStartOfDay();
        LocalDateTime end = LocalDate.parse(to, formatter).atTime(23, 59, 59);
        return buildReport(ownerId, start, end);
    }

    private ReportResponse buildReport(Long ownerId, LocalDateTime from, LocalDateTime to) {
        Long branchId = branchRepository.findByOwnerId(ownerId).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"))
                .getId();

        List<Order> orders = orderRepository.findByBranchAndDateRange(branchId, from, to);

        long totalOrders = orders.size();
        long delivered = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED).count();
        long cancelled = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.CANCELLED).count();

        BigDecimal totalRevenue = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgOrderValue = delivered > 0
                ? totalRevenue.divide(BigDecimal.valueOf(delivered), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Revenue by day
        Map<String, BigDecimal> revenueByDay = new LinkedHashMap<>();
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .forEach(o -> {
                    String day = o.getCreatedAt().format(dayFormatter);
                    revenueByDay.merge(day, o.getTotalAmount(), BigDecimal::add);
                });

        // Orders by hour
        Map<Integer, Long> ordersByHour = new TreeMap<>();
        orders.forEach(o -> {
            int hour = o.getCreatedAt().getHour();
            ordersByHour.merge(hour, 1L, Long::sum);
        });

        // Popular items
        List<Object[]> popularRaw = orderItemRepository.findPopularItems(branchId, from, to);
        List<ReportResponse.PopularItemReport> popularItems = popularRaw.stream()
                .limit(10)
                .map(row -> ReportResponse.PopularItemReport.builder()
                        .itemName((String) row[0])
                        .totalQuantity(((Number) row[1]).doubleValue())
                        .totalRevenue((BigDecimal) row[2])
                        .build())
                .toList();

        return ReportResponse.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .deliveredOrders(delivered)
                .cancelledOrders(cancelled)
                .averageOrderValue(avgOrderValue)
                .popularItems(popularItems)
                .revenueByDay(revenueByDay)
                .ordersByHour(ordersByHour)
                .build();
    }
}