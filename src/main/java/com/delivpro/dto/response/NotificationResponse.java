// dto/response/NotificationResponse.java
package com.delivpro.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @Builder
public class NotificationResponse {
    private Long id;
    private String title;
    private String body;
    private Boolean isRead;
    private Long orderId;
    private LocalDateTime sentAt;
}