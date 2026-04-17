// service/impl/StaffServiceImpl.java
package com.delivpro.service.impl;

import com.delivpro.dto.request.AddStaffRequest;
import com.delivpro.dto.response.StaffResponse;
import com.delivpro.enums.UserRole;
import com.delivpro.exception.BusinessException;
import com.delivpro.exception.ResourceNotFoundException;
import com.delivpro.model.Branch;
import com.delivpro.model.BranchStaff;
import com.delivpro.model.User;
import com.delivpro.repository.BranchRepository;
import com.delivpro.repository.BranchStaffRepository;
import com.delivpro.repository.UserRepository;
import com.delivpro.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StaffServiceImpl implements StaffService {

    private final BranchStaffRepository branchStaffRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public StaffResponse addStaff(Long ownerId, AddStaffRequest request) {
        Branch branch = branchRepository.findByOwnerId(ownerId).stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        if (request.getRole() == UserRole.OWNER || request.getRole() == UserRole.CUSTOMER) {
            throw new BusinessException("Invalid role. Only WORKER or DELIVERY_BOY allowed");
        }

        User staffUser = userRepository.findByPhone(request.getPhone())
                .orElseGet(() -> userRepository.save(User.builder()
                        .name(request.getName())
                        .phone(request.getPhone())
                        .role(request.getRole())
                        .isActive(true)
                        .build()));

        if (branchStaffRepository.existsByBranchIdAndUserId(branch.getId(), staffUser.getId())) {
            throw new BusinessException("Staff already added to this branch");
        }

        BranchStaff staff = BranchStaff.builder()
                .branch(branch)
                .user(staffUser)
                .isActive(true)
                .build();

        BranchStaff saved = branchStaffRepository.save(staff);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void toggleStaffActive(Long ownerId, Long staffId) {
        BranchStaff staff = branchStaffRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found"));

        if (!staff.getBranch().getOwner().getId().equals(ownerId)) {
            throw new BusinessException("Access denied");
        }

        staff.setIsActive(!staff.getIsActive());
        branchStaffRepository.save(staff);
    }

    @Override
    public List<StaffResponse> getStaff(Long ownerId, String role) {
        Branch branch = branchRepository.findByOwnerId(ownerId).stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        if (role != null && !role.isBlank()) {
            return branchStaffRepository
                    .findActiveStaffByRole(branch.getId(), UserRole.valueOf(role.toUpperCase()))
                    .stream().map(this::toResponse).toList();
        }

        return branchStaffRepository.findByBranchIdAndIsActive(branch.getId(), true)
                .stream().map(this::toResponse).toList();
    }

    private StaffResponse toResponse(BranchStaff staff) {
        return StaffResponse.builder()
                .userId(staff.getUser().getId())
                .staffId(staff.getId())
                .name(staff.getUser().getName())
                .phone(staff.getUser().getPhone())
                .role(staff.getUser().getRole())
                .isActive(staff.getIsActive())
                .joinedAt(staff.getJoinedAt())
                .build();
    }
}