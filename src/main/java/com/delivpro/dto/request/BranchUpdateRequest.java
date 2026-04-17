// dto/request/BranchUpdateRequest.java
package com.delivpro.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class BranchUpdateRequest {

    @Size(max = 150)
    private String name;

    private String address;

    @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0")
    private BigDecimal latitude;

    @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
    private BigDecimal longitude;

    private String upiId;
    private String upiName;

    @DecimalMin(value = "1.0") @DecimalMax(value = "50.0")
    private BigDecimal deliveryRadiusKm;

    @DecimalMin(value = "0.0")
    private BigDecimal minOrderValue;

    private Boolean isOpen;
    private Boolean isAcceptingOrders;
}