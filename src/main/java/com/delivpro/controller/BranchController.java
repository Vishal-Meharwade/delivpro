// controller/BranchController.java
package com.delivpro.controller;

import com.delivpro.dto.request.BranchSetupRequest;
import com.delivpro.dto.request.BranchUpdateRequest;
import com.delivpro.dto.response.ApiResponse;
import com.delivpro.dto.response.BranchResponse;
import com.delivpro.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/branch")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @PostMapping("/setup")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<BranchResponse>> setup(
            Authentication auth,
            @Valid @RequestBody BranchSetupRequest request) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Branch setup complete", branchService.setupBranch(ownerId, request)));
    }

    @PatchMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<BranchResponse>> update(
            Authentication auth,
            @Valid @RequestBody BranchUpdateRequest request) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Branch updated", branchService.updateBranch(ownerId, request)));
    }

    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<BranchResponse>> get(Authentication auth) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Branch details", branchService.getBranch(ownerId)));
    }
}