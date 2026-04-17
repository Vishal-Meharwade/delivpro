// service/impl/BranchServiceImpl.java
package com.delivpro.service.impl;

import com.delivpro.dto.request.BranchSetupRequest;
import com.delivpro.dto.request.BranchUpdateRequest;
import com.delivpro.dto.response.BranchResponse;
import com.delivpro.exception.BusinessException;
import com.delivpro.exception.ResourceNotFoundException;
import com.delivpro.model.Branch;
import com.delivpro.model.User;
import com.delivpro.repository.BranchRepository;
import com.delivpro.repository.UserRepository;
import com.delivpro.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public BranchResponse setupBranch(Long ownerId, BranchSetupRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));

        if (!branchRepository.findByOwnerId(ownerId).isEmpty()) {
            throw new BusinessException("Branch already set up");
        }

        Branch branch = Branch.builder()
                .owner(owner)
                .name(request.getName())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .upiId(request.getUpiId())
                .upiName(request.getUpiName())
                .deliveryRadiusKm(request.getDeliveryRadiusKm())
                .minOrderValue(request.getMinOrderValue())
                .onboardingComplete(true)
                .isOpen(true)
                .isAcceptingOrders(true)
                .build();

        return toResponse(branchRepository.save(branch));
    }

    @Override
    @Transactional
    public BranchResponse updateBranch(Long ownerId, BranchUpdateRequest request) {
        Branch branch = getOwnerBranch(ownerId);

        if (request.getName() != null) branch.setName(request.getName());
        if (request.getAddress() != null) branch.setAddress(request.getAddress());
        if (request.getLatitude() != null) branch.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) branch.setLongitude(request.getLongitude());
        if (request.getUpiId() != null) branch.setUpiId(request.getUpiId());
        if (request.getUpiName() != null) branch.setUpiName(request.getUpiName());
        if (request.getDeliveryRadiusKm() != null) branch.setDeliveryRadiusKm(request.getDeliveryRadiusKm());
        if (request.getMinOrderValue() != null) branch.setMinOrderValue(request.getMinOrderValue());
        if (request.getIsOpen() != null) branch.setIsOpen(request.getIsOpen());
        if (request.getIsAcceptingOrders() != null) branch.setIsAcceptingOrders(request.getIsAcceptingOrders());

        return toResponse(branchRepository.save(branch));
    }

    @Override
    public BranchResponse getBranch(Long ownerId) {
        return toResponse(getOwnerBranch(ownerId));
    }

    private Branch getOwnerBranch(Long ownerId) {
        return branchRepository.findByOwnerId(ownerId).stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private BranchResponse toResponse(Branch branch) {
        return BranchResponse.builder()
                .id(branch.getId())
                .name(branch.getName())
                .address(branch.getAddress())
                .latitude(branch.getLatitude())
                .longitude(branch.getLongitude())
                .deliveryRadiusKm(branch.getDeliveryRadiusKm())
                .minOrderValue(branch.getMinOrderValue())
                .upiId(branch.getUpiId())
                .upiName(branch.getUpiName())
                .isOpen(branch.getIsOpen())
                .isAcceptingOrders(branch.getIsAcceptingOrders())
                .onboardingComplete(branch.getOnboardingComplete())
                .createdAt(branch.getCreatedAt())
                .build();
    }
}