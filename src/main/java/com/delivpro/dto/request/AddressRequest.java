// dto/request/AddressRequest.java
package com.delivpro.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class AddressRequest {

    @Size(max = 50)
    private String label;

    @NotBlank(message = "Address line is required")
    private String addressLine;

    @Size(max = 200)
    private String landmark;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0")
    private BigDecimal latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
    private BigDecimal longitude;

    private Boolean isDefault = false;
}