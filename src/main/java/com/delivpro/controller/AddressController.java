// controller/AddressController.java
package com.delivpro.controller;

import com.delivpro.dto.request.AddressRequest;
import com.delivpro.dto.response.AddressResponse;
import com.delivpro.dto.response.ApiResponse;
import com.delivpro.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAll(Authentication auth) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Addresses fetched", addressService.getAddresses(customerId)));
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<AddressResponse>> add(
            Authentication auth,
            @Valid @RequestBody AddressRequest request) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Address added", addressService.addAddress(customerId, request)));
    }

    @PutMapping("/{addressId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<AddressResponse>> update(
            Authentication auth,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Address updated", addressService.updateAddress(customerId, addressId, request)));
    }

    @DeleteMapping("/{addressId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Void>> delete(
            Authentication auth,
            @PathVariable Long addressId) {
        Long customerId = (Long) auth.getPrincipal();
        addressService.deleteAddress(customerId, addressId);
        return ResponseEntity.ok(ApiResponse.success("Address deleted"));
    }
}