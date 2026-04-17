// dto/response/PaymentResponse.java
package com.delivpro.dto.response;

import com.delivpro.enums.PaymentStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @Builder
public class PaymentResponse {
    private Long id;
    private String orderNumber;
    private BigDecimal amount;
    private String upiId;
    private String upiDeepLink;
    private String utrNumber;
    private PaymentStatus status;
    private LocalDateTime confirmedAt;
}