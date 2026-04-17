// dto/request/MenuItemRequest.java
package com.delivpro.dto.request;

import com.delivpro.enums.ItemUnit;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class MenuItemRequest {

    @NotNull(message = "Category is required")
    private Long categoryId;

    @NotBlank(message = "Item name is required")
    @Size(max = 150)
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.1", message = "Price must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "Unit is required")
    private ItemUnit unit;

    @DecimalMin(value = "0.01")
    private BigDecimal minQuantity = BigDecimal.valueOf(0.25);

    private BigDecimal maxQuantity;
    private String imageUrl;
    private Integer sortOrder = 0;
}