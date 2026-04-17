// controller/NotificationController.java
package com.delivpro.controller;

import com.delivpro.dto.request.FcmTokenRequest;
import com.delivpro.dto.response.ApiResponse;
import com.delivpro.dto.response.NotificationResponse;
import com.delivpro.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/register-token")
    public ResponseEntity<ApiResponse<Void>> registerToken(
            Authentication auth,
            @Valid @RequestBody FcmTokenRequest request) {
        Long userId = (Long) auth.getPrincipal();
        notificationService.registerToken(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Token registered"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(
            Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Notifications fetched", notificationService.getNotifications(userId)));
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<Void>> markAllRead(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        notificationService.markAllRead(userId);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read"));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> unreadCount(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(ApiResponse.success("Unread count",
                Map.of("count", count)));
    }
}