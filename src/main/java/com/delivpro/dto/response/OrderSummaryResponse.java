// dto/response/OrderSummaryResponse.java
package com.delivpro.dto.response;

import com.delivpro.enums.OrderStatus;
import com.delivpro.enums.PaymentStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @Builder
public class OrderSummaryResponse {
    private Long id;
    private String orderNumber;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private BigDecimal totalAmount;
    private Integer itemCount;
    private LocalDateTime createdAt;
}