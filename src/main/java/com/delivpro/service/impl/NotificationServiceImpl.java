// service/impl/NotificationServiceImpl.java
package com.delivpro.service.impl;

import com.delivpro.dto.request.FcmTokenRequest;
import com.delivpro.dto.response.NotificationResponse;
import com.delivpro.enums.UserRole;
import com.delivpro.model.*;
import com.delivpro.model.Notification;
import com.delivpro.repository.*;
import com.delivpro.service.NotificationService;
import com.google.firebase.messaging.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final FcmTokenRepository fcmTokenRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final BranchStaffRepository branchStaffRepository;

    @Override
    @Transactional
    public void registerToken(Long userId, FcmTokenRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        fcmTokenRepository.findByToken(request.getToken()).ifPresentOrElse(
                existing -> {
                    existing.setIsActive(true);
                    existing.setDeviceInfo(request.getDeviceInfo());
                    fcmTokenRepository.save(existing);
                },
                () -> fcmTokenRepository.save(FcmToken.builder()
                        .user(user)
                        .token(request.getToken())
                        .deviceInfo(request.getDeviceInfo())
                        .isActive(true)
                        .build())
        );
    }

    @Override
    public List<NotificationResponse> getNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderBySentAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void markAllRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Override
    @Transactional
    public void sendOrderNotification(Order order, String title, String body) {
        // Notify customer
        sendToUser(order.getCustomer(), order, title, body);

        // Notify owner
        branchRepository.findByOwnerId(order.getBranch().getOwner().getId())
                .stream().findFirst()
                .ifPresent(b -> sendToUser(b.getOwner(), order, title, body));

        // Notify workers and delivery boy
        branchStaffRepository.findByBranchIdAndIsActive(order.getBranch().getId(), true)
                .forEach(staff -> sendToUser(staff.getUser(), order, title, body));
    }

    private void sendToUser(User user, Order order, String title, String body) {
        notificationRepository.save(Notification.builder()
                .user(user)
                .order(order)
                .title(title)
                .body(body)
                .isRead(false)
                .build());

        List<String> tokens = fcmTokenRepository.findByUserIdAndIsActiveTrue(user.getId())
                .stream().map(FcmToken::getToken).toList();

        if (tokens.isEmpty()) return;

        MulticastMessage message = MulticastMessage.builder()
                .setNotification(com.google.firebase.messaging.Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .addAllTokens(tokens)
                .build();

        try {
            FirebaseMessaging.getInstance().sendEachForMulticast(message);
        } catch (FirebaseMessagingException e) {
            log.error("Failed to send FCM notification: {}", e.getMessage());
        }
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .title(n.getTitle())
                .body(n.getBody())
                .isRead(n.getIsRead())
                .orderId(n.getOrder() != null ? n.getOrder().getId() : null)
                .sentAt(n.getSentAt())
                .build();
    }
}