// dto/response/ReportResponse.java
package com.delivpro.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter @Setter @Builder
public class ReportResponse {
    private BigDecimal totalRevenue;
    private Long totalOrders;
    private Long deliveredOrders;
    private Long cancelledOrders;
    private BigDecimal averageOrderValue;
    private List<PopularItemReport> popularItems;
    private Map<String, BigDecimal> revenueByDay;
    private Map<Integer, Long> ordersByHour;

    @Getter @Setter @Builder
    public static class PopularItemReport {
        private String itemName;
        private Double totalQuantity;
        private BigDecimal totalRevenue;
    }
}