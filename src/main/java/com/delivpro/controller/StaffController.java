// controller/StaffController.java
package com.delivpro.controller;

import com.delivpro.dto.request.AddStaffRequest;
import com.delivpro.dto.response.ApiResponse;
import com.delivpro.dto.response.StaffResponse;
import com.delivpro.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<StaffResponse>> addStaff(
            Authentication auth,
            @Valid @RequestBody AddStaffRequest request) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Staff added", staffService.addStaff(ownerId, request)));
    }

    @PatchMapping("/{staffId}/toggle")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> toggleStaff(
            Authentication auth,
            @PathVariable Long staffId) {
        Long ownerId = (Long) auth.getPrincipal();
        staffService.toggleStaffActive(ownerId, staffId);
        return ResponseEntity.ok(ApiResponse.success("Staff status updated"));
    }

    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<List<StaffResponse>>> getStaff(
            Authentication auth,
            @RequestParam(required = false) String role) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Staff fetched", staffService.getStaff(ownerId, role)));
    }
}