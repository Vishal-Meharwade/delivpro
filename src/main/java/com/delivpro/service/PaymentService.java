// service/PaymentService.java
package com.delivpro.service;

import com.delivpro.dto.request.UtrSubmitRequest;
import com.delivpro.dto.response.PaymentResponse;

public interface PaymentService {
    PaymentResponse getPaymentDetails(Long orderId);
    PaymentResponse submitUtr(Long customerId, Long orderId, UtrSubmitRequest request);
    PaymentResponse confirmPayment(Long ownerId, Long orderId);
}