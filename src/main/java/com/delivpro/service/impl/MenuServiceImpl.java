// service/impl/MenuServiceImpl.java
package com.delivpro.service.impl;

import com.delivpro.dto.request.MenuCategoryRequest;
import com.delivpro.dto.request.MenuItemRequest;
import com.delivpro.dto.response.MenuCategoryResponse;
import com.delivpro.dto.response.MenuItemResponse;
import com.delivpro.exception.BusinessException;
import com.delivpro.exception.ResourceNotFoundException;
import com.delivpro.model.Branch;
import com.delivpro.model.MenuCategory;
import com.delivpro.model.MenuItem;
import com.delivpro.repository.BranchRepository;
import com.delivpro.repository.MenuCategoryRepository;
import com.delivpro.repository.MenuItemRepository;
import com.delivpro.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository itemRepository;
    private final BranchRepository branchRepository;

    @Override
    @Transactional
    public MenuCategoryResponse createCategory(Long ownerId, MenuCategoryRequest request) {
        Branch branch = getOwnerBranch(ownerId);

        if (categoryRepository.existsByBranchIdAndNameIgnoreCase(branch.getId(), request.getName())) {
            throw new BusinessException("Category with this name already exists");
        }

        MenuCategory category = MenuCategory.builder()
                .branch(branch)
                .name(request.getName())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .sortOrder(request.getSortOrder())
                .isActive(true)
                .build();

        return toCategoryResponse(categoryRepository.save(category), List.of());
    }

    @Override
    @Transactional
    public MenuCategoryResponse updateCategory(Long ownerId, Long categoryId, MenuCategoryRequest request) {
        Branch branch = getOwnerBranch(ownerId);
        MenuCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getBranch().getId().equals(branch.getId())) {
            throw new BusinessException("Category does not belong to your branch");
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
        category.setSortOrder(request.getSortOrder());

        List<MenuItemResponse> items = itemRepository
                .findByCategoryIdAndIsActiveTrueOrderBySortOrderAsc(categoryId)
                .stream().map(this::toItemResponse).toList();

        return toCategoryResponse(categoryRepository.save(category), items);
    }

    @Override
    @Transactional
    public void deleteCategory(Long ownerId, Long categoryId) {
        Branch branch = getOwnerBranch(ownerId);
        MenuCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getBranch().getId().equals(branch.getId())) {
            throw new BusinessException("Category does not belong to your branch");
        }

        category.setIsActive(false);
        categoryRepository.save(category);
    }

    @Override
    @Transactional
    public MenuItemResponse createItem(Long ownerId, MenuItemRequest request) {
        Branch branch = getOwnerBranch(ownerId);
        MenuCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getBranch().getId().equals(branch.getId())) {
            throw new BusinessException("Category does not belong to your branch");
        }

        MenuItem item = MenuItem.builder()
                .branch(branch)
                .category(category)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .unit(request.getUnit())
                .minQuantity(request.getMinQuantity())
                .maxQuantity(request.getMaxQuantity())
                .imageUrl(request.getImageUrl())
                .sortOrder(request.getSortOrder())
                .isAvailable(true)
                .isActive(true)
                .build();

        return toItemResponse(itemRepository.save(item));
    }

    @Override
    @Transactional
    public MenuItemResponse updateItem(Long ownerId, Long itemId, MenuItemRequest request) {
        Branch branch = getOwnerBranch(ownerId);
        MenuItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        if (!item.getBranch().getId().equals(branch.getId())) {
            throw new BusinessException("Item does not belong to your branch");
        }

        MenuCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        item.setCategory(category);
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setUnit(request.getUnit());
        item.setMinQuantity(request.getMinQuantity());
        item.setMaxQuantity(request.getMaxQuantity());
        item.setImageUrl(request.getImageUrl());
        item.setSortOrder(request.getSortOrder());

        return toItemResponse(itemRepository.save(item));
    }

    @Override
    @Transactional
    public void toggleItemAvailability(Long ownerId, Long itemId) {
        Branch branch = getOwnerBranch(ownerId);
        MenuItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        if (!item.getBranch().getId().equals(branch.getId())) {
            throw new BusinessException("Item does not belong to your branch");
        }

        item.setIsAvailable(!item.getIsAvailable());
        itemRepository.save(item);
    }

    @Override
    @Transactional
    public void deleteItem(Long ownerId, Long itemId) {
        Branch branch = getOwnerBranch(ownerId);
        MenuItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        if (!item.getBranch().getId().equals(branch.getId())) {
            throw new BusinessException("Item does not belong to your branch");
        }

        item.setIsActive(false);
        itemRepository.save(item);
    }

    @Override
    public List<MenuCategoryResponse> getFullMenu(Long branchId) {
        return categoryRepository
                .findByBranchIdAndIsActiveTrueOrderBySortOrderAsc(branchId)
                .stream()
                .map(category -> {
                    List<MenuItemResponse> items = itemRepository
                            .findByCategoryIdAndIsActiveTrueOrderBySortOrderAsc(category.getId())
                            .stream().map(this::toItemResponse).toList();
                    return toCategoryResponse(category, items);
                }).toList();
    }

    private Branch getOwnerBranch(Long ownerId) {
        return branchRepository.findByOwnerId(ownerId).stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private MenuCategoryResponse toCategoryResponse(MenuCategory category, List<MenuItemResponse> items) {
        return MenuCategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .sortOrder(category.getSortOrder())
                .items(items)
                .build();
    }

    private MenuItemResponse toItemResponse(MenuItem item) {
        return MenuItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .unit(item.getUnit())
                .minQuantity(item.getMinQuantity())
                .maxQuantity(item.getMaxQuantity())
                .imageUrl(item.getImageUrl())
                .isAvailable(item.getIsAvailable())
                .sortOrder(item.getSortOrder())
                .build();
    }
}