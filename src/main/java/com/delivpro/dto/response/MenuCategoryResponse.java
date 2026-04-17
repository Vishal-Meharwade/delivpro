// dto/response/MenuCategoryResponse.java
package com.delivpro.dto.response;

import lombok.*;
import java.util.List;

@Getter @Setter @Builder
public class MenuCategoryResponse {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Integer sortOrder;
    private List<MenuItemResponse> items;
}