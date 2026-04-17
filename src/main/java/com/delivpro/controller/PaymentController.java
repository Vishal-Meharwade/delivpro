// controller/PaymentController.java
package com.delivpro.controller;

import com.delivpro.dto.request.UtrSubmitRequest;
import com.delivpro.dto.response.ApiResponse;
import com.delivpro.dto.response.PaymentResponse;
import com.delivpro.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentDetails(
            @PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Payment details", paymentService.getPaymentDetails(orderId)));
    }

    @PostMapping("/{orderId}/submit-utr")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> submitUtr(
            Authentication auth,
            @PathVariable Long orderId,
            @Valid @RequestBody UtrSubmitRequest request) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "UTR submitted successfully", paymentService.submitUtr(customerId, orderId, request)));
    }

    @PostMapping("/{orderId}/confirm")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> confirmPayment(
            Authentication auth,
            @PathVariable Long orderId) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Payment confirmed", paymentService.confirmPayment(ownerId, orderId)));
    }
}