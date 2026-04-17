// dto/response/OrderResponse.java
package com.delivpro.dto.response;

import com.delivpro.enums.OrderStatus;
import com.delivpro.enums.PaymentStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @Builder
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private String customerName;
    private String customerPhone;
    private String deliveryBoyName;
    private String deliveryBoyPhone;
    private AddressResponse deliveryAddress;
    private String deliveryNote;
    private List<OrderItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal deliveryCharge;
    private BigDecimal totalAmount;
    private String utrNumber;
    private String upiId;
    private String upiDeepLink;
    private LocalDateTime cancellationDeadline;
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime preparingAt;
    private LocalDateTime readyAt;
    private LocalDateTime dispatchedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime paymentConfirmedAt;
}