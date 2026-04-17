// service/impl/PaymentServiceImpl.java
package com.delivpro.service.impl;

import com.delivpro.dto.request.UtrSubmitRequest;
import com.delivpro.dto.response.PaymentResponse;
import com.delivpro.enums.PaymentStatus;
import com.delivpro.exception.BusinessException;
import com.delivpro.exception.ResourceNotFoundException;
import com.delivpro.model.Order;
import com.delivpro.model.PaymentAttempt;
import com.delivpro.model.User;
import com.delivpro.repository.OrderRepository;
import com.delivpro.repository.PaymentAttemptRepository;
import com.delivpro.repository.UserRepository;
import com.delivpro.service.NotificationService;
import com.delivpro.service.PaymentService;
import com.delivpro.util.UpiQrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final UserRepository userRepository;
    private final UpiQrUtil upiQrUtil;
    private final NotificationService notificationService;

    @Override
    public PaymentResponse getPaymentDetails(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        String upiDeepLink = upiQrUtil.generateUpiDeepLink(
                order.getBranch().getUpiId(),
                order.getBranch().getUpiName(),
                order.getTotalAmount(),
                order.getOrderNumber());

        PaymentAttempt latest = paymentAttemptRepository
                .findTopByOrderIdOrderByCreatedAtDesc(orderId).orElse(null);

        return PaymentResponse.builder()
                .id(latest != null ? latest.getId() : null)
                .orderNumber(order.getOrderNumber())
                .amount(order.getTotalAmount())
                .upiId(order.getBranch().getUpiId())
                .upiDeepLink(upiDeepLink)
                .utrNumber(latest != null ? latest.getUtrNumber() : null)
                .status(order.getPaymentStatus())
                .confirmedAt(latest != null ? latest.getConfirmedAt() : null)
                .build();
    }

    @Override
    @Transactional
    public PaymentResponse submitUtr(Long customerId, Long orderId, UtrSubmitRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Access denied");
        }

        if (order.getPaymentStatus() == PaymentStatus.CONFIRMED) {
            throw new BusinessException("Payment already confirmed");
        }

        if (paymentAttemptRepository.existsByUtrNumber(request.getUtrNumber())) {
            throw new BusinessException("This UTR number has already been used");
        }

        PaymentAttempt attempt = PaymentAttempt.builder()
                .order(order)
                .utrNumber(request.getUtrNumber())
                .amount(order.getTotalAmount())
                .upiId(order.getBranch().getUpiId())
                .screenshotUrl(request.getScreenshotUrl())
                .status(PaymentStatus.UTR_SUBMITTED)
                .build();

        paymentAttemptRepository.save(attempt);

        order.setUtrNumber(request.getUtrNumber());
        order.setPaymentStatus(PaymentStatus.UTR_SUBMITTED);
        orderRepository.save(order);

        notificationService.sendOrderNotification(order,
                "Payment Submitted",
                "Customer submitted UTR for order " + order.getOrderNumber());

        return getPaymentDetails(orderId);
    }

    @Override
    @Transactional
    public PaymentResponse confirmPayment(Long ownerId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getPaymentStatus() != PaymentStatus.UTR_SUBMITTED) {
            throw new BusinessException("No pending payment to confirm");
        }

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));

        PaymentAttempt attempt = paymentAttemptRepository
                .findTopByOrderIdOrderByCreatedAtDesc(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment attempt not found"));

        attempt.setStatus(PaymentStatus.CONFIRMED);
        attempt.setConfirmedBy(owner);
        attempt.setConfirmedAt(LocalDateTime.now());
        paymentAttemptRepository.save(attempt);

        order.setPaymentStatus(PaymentStatus.CONFIRMED);
        order.setPaymentConfirmedAt(LocalDateTime.now());
        orderRepository.save(order);

        notificationService.sendOrderNotification(order,
                "Payment Confirmed!",
                "Your payment for order " + order.getOrderNumber() + " is confirmed");

        return getPaymentDetails(orderId);
    }
}