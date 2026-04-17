// service/NotificationService.java
package com.delivpro.service;

import com.delivpro.dto.request.FcmTokenRequest;
import com.delivpro.dto.response.NotificationResponse;
import com.delivpro.model.Order;
import java.util.List;

public interface NotificationService {
    void registerToken(Long userId, FcmTokenRequest request);
    List<NotificationResponse> getNotifications(Long userId);
    void markAllRead(Long userId);
    long getUnreadCount(Long userId);
    void sendOrderNotification(Order order, String title, String body);
}