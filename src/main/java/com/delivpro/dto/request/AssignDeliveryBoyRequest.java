// dto/request/AssignDeliveryBoyRequest.java
package com.delivpro.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AssignDeliveryBoyRequest {

    @NotNull(message = "Delivery boy ID is required")
    private Long deliveryBoyId;
}