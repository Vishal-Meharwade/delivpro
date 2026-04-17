// dto/request/BranchSetupRequest.java
package com.delivpro.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class BranchSetupRequest {

    @NotBlank(message = "Branch name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0")
    private BigDecimal latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
    private BigDecimal longitude;

    @NotBlank(message = "UPI ID is required")
    private String upiId;

    @NotBlank(message = "UPI name is required")
    private String upiName;

    @DecimalMin(value = "1.0", message = "Delivery radius must be at least 1km")
    @DecimalMax(value = "50.0", message = "Delivery radius cannot exceed 50km")
    private BigDecimal deliveryRadiusKm = BigDecimal.valueOf(5.0);

    @DecimalMin(value = "0.0", message = "Minimum order value cannot be negative")
    private BigDecimal minOrderValue = BigDecimal.valueOf(500.0);
}