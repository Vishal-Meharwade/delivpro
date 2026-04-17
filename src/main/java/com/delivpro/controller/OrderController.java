// controller/OrderController.java
package com.delivpro.controller;

import com.delivpro.dto.request.AssignDeliveryBoyRequest;
import com.delivpro.dto.request.PlaceOrderRequest;
import com.delivpro.dto.request.UpdateOrderStatusRequest;
import com.delivpro.dto.response.ApiResponse;
import com.delivpro.dto.response.OrderResponse;
import com.delivpro.dto.response.OrderSummaryResponse;
import com.delivpro.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ── Customer ─────────────────────────────────────────

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            Authentication auth,
            @Valid @RequestBody PlaceOrderRequest request) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Order placed successfully", orderService.placeOrder(customerId, request)));
    }

    @PostMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            Authentication auth,
            @PathVariable Long orderId) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Order cancelled", orderService.cancelOrder(customerId, orderId)));
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<OrderSummaryResponse>>> myOrders(
            Authentication auth) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Orders fetched", orderService.getCustomerOrders(customerId)));
    }

    @PostMapping("/{orderId}/reorder")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> reorder(
            Authentication auth,
            @PathVariable Long orderId) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Order placed", orderService.reorder(customerId, orderId)));
    }

    // ── Shared (all roles can view order detail) ─────────

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
            @PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Order fetched", orderService.getOrderById(orderId)));
    }

    // ── Owner ────────────────────────────────────────────

    @GetMapping("/branch")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> branchOrders(
            Authentication auth,
            @RequestParam(required = false) String status) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Orders fetched", orderService.getBranchOrders(ownerId, status)));
    }

    @PostMapping("/{orderId}/assign")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<OrderResponse>> assignDeliveryBoy(
            Authentication auth,
            @PathVariable Long orderId,
            @Valid @RequestBody AssignDeliveryBoyRequest request) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Delivery boy assigned", orderService.assignDeliveryBoy(ownerId, orderId, request)));
    }

    // ── Worker ───────────────────────────────────────────

    @GetMapping("/worker")
    @PreAuthorize("hasRole('WORKER')")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> workerOrders(
            Authentication auth) {
        Long workerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Orders fetched", orderService.getWorkerOrders(workerId)));
    }

    // ── Delivery Boy ─────────────────────────────────────

    @GetMapping("/delivery")
    @PreAuthorize("hasRole('DELIVERY_BOY')")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> deliveryOrders(
            Authentication auth) {
        Long deliveryBoyId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Orders fetched", orderService.getDeliveryBoyOrders(deliveryBoyId)));
    }

    // ── Status Update (Worker + Delivery Boy + Owner) ────

    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasAnyRole('OWNER','WORKER','DELIVERY_BOY')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            Authentication auth,
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Status updated", orderService.updateOrderStatus(userId, orderId, request)));
    }
}