// service/MenuService.java
package com.delivpro.service;

import com.delivpro.dto.request.MenuCategoryRequest;
import com.delivpro.dto.request.MenuItemRequest;
import com.delivpro.dto.response.MenuCategoryResponse;
import com.delivpro.dto.response.MenuItemResponse;
import java.util.List;

public interface MenuService {
    // Categories
    MenuCategoryResponse createCategory(Long ownerId, MenuCategoryRequest request);
    MenuCategoryResponse updateCategory(Long ownerId, Long categoryId, MenuCategoryRequest request);
    void deleteCategory(Long ownerId, Long categoryId);

    // Items
    MenuItemResponse createItem(Long ownerId, MenuItemRequest request);
    MenuItemResponse updateItem(Long ownerId, Long itemId, MenuItemRequest request);
    void toggleItemAvailability(Long ownerId, Long itemId);
    void deleteItem(Long ownerId, Long itemId);

    // Public
    List<MenuCategoryResponse> getFullMenu(Long branchId);
}