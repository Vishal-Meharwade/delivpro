// controller/MenuController.java
package com.delivpro.controller;

import com.delivpro.dto.request.MenuCategoryRequest;
import com.delivpro.dto.request.MenuItemRequest;
import com.delivpro.dto.response.ApiResponse;
import com.delivpro.dto.response.MenuCategoryResponse;
import com.delivpro.dto.response.MenuItemResponse;
import com.delivpro.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    // ── Public ──────────────────────────────────────────

    @GetMapping("/public/{branchId}")
    public ResponseEntity<ApiResponse<List<MenuCategoryResponse>>> getPublicMenu(
            @PathVariable Long branchId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Menu fetched", menuService.getFullMenu(branchId)));
    }

    // ── Categories ──────────────────────────────────────

    @PostMapping("/categories")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<MenuCategoryResponse>> createCategory(
            Authentication auth,
            @Valid @RequestBody MenuCategoryRequest request) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Category created", menuService.createCategory(ownerId, request)));
    }

    @PutMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<MenuCategoryResponse>> updateCategory(
            Authentication auth,
            @PathVariable Long categoryId,
            @Valid @RequestBody MenuCategoryRequest request) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Category updated", menuService.updateCategory(ownerId, categoryId, request)));
    }

    @DeleteMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            Authentication auth,
            @PathVariable Long categoryId) {
        Long ownerId = (Long) auth.getPrincipal();
        menuService.deleteCategory(ownerId, categoryId);
        return ResponseEntity.ok(ApiResponse.success("Category deleted"));
    }

    // ── Items ────────────────────────────────────────────

    @PostMapping("/items")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> createItem(
            Authentication auth,
            @Valid @RequestBody MenuItemRequest request) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Item created", menuService.createItem(ownerId, request)));
    }

    @PutMapping("/items/{itemId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> updateItem(
            Authentication auth,
            @PathVariable Long itemId,
            @Valid @RequestBody MenuItemRequest request) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Item updated", menuService.updateItem(ownerId, itemId, request)));
    }

    @PatchMapping("/items/{itemId}/toggle-availability")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> toggleAvailability(
            Authentication auth,
            @PathVariable Long itemId) {
        Long ownerId = (Long) auth.getPrincipal();
        menuService.toggleItemAvailability(ownerId, itemId);
        return ResponseEntity.ok(ApiResponse.success("Item availability updated"));
    }

    @DeleteMapping("/items/{itemId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            Authentication auth,
            @PathVariable Long itemId) {
        Long ownerId = (Long) auth.getPrincipal();
        menuService.deleteItem(ownerId, itemId);
        return ResponseEntity.ok(ApiResponse.success("Item deleted"));
    }
}