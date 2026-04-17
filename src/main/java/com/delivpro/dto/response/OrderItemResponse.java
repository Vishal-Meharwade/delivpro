// dto/response/OrderItemResponse.java
package com.delivpro.dto.response;

import com.delivpro.enums.ItemUnit;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @Builder
public class OrderItemResponse {
    private Long id;
    private String name;
    private ItemUnit unit;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
}