// dto/request/PlaceOrderRequest.java
package com.delivpro.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter @Setter
public class PlaceOrderRequest {

    @NotNull(message = "Delivery address is required")
    private Long deliveryAddressId;

    @NotEmpty(message = "Order must have at least one item")
    private List<OrderItemRequest> items;

    private String deliveryNote;

    @Getter @Setter
    public static class OrderItemRequest {

        @NotNull(message = "Menu item is required")
        private Long menuItemId;

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.01", message = "Quantity must be greater than 0")
        private java.math.BigDecimal quantity;
    }
}