// dto/request/UpdateOrderStatusRequest.java
package com.delivpro.dto.request;

import com.delivpro.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UpdateOrderStatusRequest {

    @NotNull(message = "Status is required")
    private OrderStatus status;

    private String note;
}