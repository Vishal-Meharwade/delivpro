// dto/response/MenuItemResponse.java
package com.delivpro.dto.response;

import com.delivpro.enums.ItemUnit;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @Builder
public class MenuItemResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private ItemUnit unit;
    private BigDecimal minQuantity;
    private BigDecimal maxQuantity;
    private String imageUrl;
    private Boolean isAvailable;
    private Integer sortOrder;
}