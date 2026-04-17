// dto/response/BranchResponse.java
package com.delivpro.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @Builder
public class BranchResponse {
    private Long id;
    private String name;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private BigDecimal deliveryRadiusKm;
    private BigDecimal minOrderValue;
    private String upiId;
    private String upiName;
    private Boolean isOpen;
    private Boolean isAcceptingOrders;
    private Boolean onboardingComplete;
    private LocalDateTime createdAt;
}