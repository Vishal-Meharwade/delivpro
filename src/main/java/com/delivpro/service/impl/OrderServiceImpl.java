// service/impl/OrderServiceImpl.java
package com.delivpro.service.impl;

import com.delivpro.dto.request.AssignDeliveryBoyRequest;
import com.delivpro.dto.request.PlaceOrderRequest;
import com.delivpro.dto.request.UpdateOrderStatusRequest;
import com.delivpro.dto.response.*;
import com.delivpro.enums.OrderStatus;
import com.delivpro.enums.PaymentStatus;
import com.delivpro.enums.UserRole;
import com.delivpro.exception.BusinessException;
import com.delivpro.exception.ResourceNotFoundException;
import com.delivpro.exception.UnauthorizedException;
import com.delivpro.model.*;
import com.delivpro.repository.*;
import com.delivpro.service.NotificationService;
import com.delivpro.service.OrderService;
import com.delivpro.util.HaversineUtil;
import com.delivpro.util.OrderNumberUtil;
import com.delivpro.util.UpiQrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final CustomerAddressRepository addressRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final BranchStaffRepository branchStaffRepository;
    private final HaversineUtil haversineUtil;
    private final OrderNumberUtil orderNumberUtil;
    private final UpiQrUtil upiQrUtil;
    private final NotificationService notificationService;

    @Value("${delivpro.order.cancellation-window-seconds}")
    private int cancellationWindowSeconds;

    @Override
    @Transactional
    public OrderResponse placeOrder(Long customerId, PlaceOrderRequest request) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        CustomerAddress address = addressRepository
                .findByIdAndCustomerId(request.getDeliveryAddressId(), customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        Branch branch = branchRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found"));

        if (!branch.getIsAcceptingOrders()) {
            throw new BusinessException("Shop is not accepting orders right now");
        }

        boolean withinRadius = haversineUtil.isWithinRadius(
                branch.getLatitude(), branch.getLongitude(),
                address.getLatitude(), address.getLongitude(),
                branch.getDeliveryRadiusKm());

        if (!withinRadius) {
            double distance = haversineUtil.calculateDistance(
                    branch.getLatitude(), branch.getLongitude(),
                    address.getLatitude(), address.getLongitude());
            throw new BusinessException(String.format(
                    "Sorry! We deliver within %.1fkm. Your location is %.1fkm away.",
                    branch.getDeliveryRadiusKm().doubleValue(), distance));
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (PlaceOrderRequest.OrderItemRequest itemReq : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Menu item not found: " + itemReq.getMenuItemId()));

            if (!menuItem.getIsAvailable() || !menuItem.getIsActive()) {
                throw new BusinessException(menuItem.getName() + " is currently unavailable");
            }

            if (menuItem.getMinQuantity() != null &&
                    itemReq.getQuantity().compareTo(menuItem.getMinQuantity()) < 0) {
                throw new BusinessException("Minimum quantity for " +
                        menuItem.getName() + " is " + menuItem.getMinQuantity());
            }

            BigDecimal itemTotal = menuItem.getPrice().multiply(itemReq.getQuantity());
            subtotal = subtotal.add(itemTotal);

            orderItems.add(OrderItem.builder()
                    .menuItem(menuItem)
                    .name(menuItem.getName())
                    .unit(menuItem.getUnit())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(menuItem.getPrice())
                    .totalPrice(itemTotal)
                    .build());
        }

        if (subtotal.compareTo(branch.getMinOrderValue()) < 0) {
            throw new BusinessException(String.format(
                    "Minimum order value is ₹%.0f. Your order is ₹%.0f.",
                    branch.getMinOrderValue().doubleValue(), subtotal.doubleValue()));
        }

        Map<String, Object> addressSnap = new LinkedHashMap<>();
        addressSnap.put("addressLine", address.getAddressLine());
        addressSnap.put("landmark", address.getLandmark());
        addressSnap.put("label", address.getLabel());
        addressSnap.put("latitude", address.getLatitude());
        addressSnap.put("longitude", address.getLongitude());

        Order order = Order.builder()
                .orderNumber(orderNumberUtil.generate())
                .branch(branch)
                .customer(customer)
                .deliveryAddress(address)
                .deliveryAddressSnap(addressSnap)
                .deliveryNote(request.getDeliveryNote())
                .status(OrderStatus.PLACED)
                .paymentStatus(PaymentStatus.PENDING)
                .subtotal(subtotal)
                .deliveryCharge(BigDecimal.ZERO)
                .totalAmount(subtotal)
                .cancellationDeadline(
                        LocalDateTime.now().plusSeconds(cancellationWindowSeconds))
                .build();

        Order savedOrder = orderRepository.save(order);

        orderItems.forEach(item -> item.setOrder(savedOrder));
        orderItemRepository.saveAll(orderItems);

        saveStatusHistory(savedOrder, null, OrderStatus.PLACED, customer, "Order placed");

        notificationService.sendOrderNotification(savedOrder,
                "New Order Received!",
                "Order " + savedOrder.getOrderNumber() + " has been placed");

        return toOrderResponse(savedOrder, orderItems, branch);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long customerId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("You can only cancel your own orders");
        }

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BusinessException("Order can no longer be cancelled");
        }

        if (LocalDateTime.now().isAfter(order.getCancellationDeadline())) {
            throw new BusinessException(
                    "Cancellation window has expired. Please contact the shop.");
        }

        User customer = userRepository.findById(customerId).orElseThrow();
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        order.setCancellationReason("Cancelled by customer");
        orderRepository.save(order);

        saveStatusHistory(order, OrderStatus.PLACED, OrderStatus.CANCELLED,
                customer, "Cancelled by customer");

        notificationService.sendOrderNotification(order,
                "Order Cancelled",
                "Order " + order.getOrderNumber() + " has been cancelled");

        return toOrderResponse(order,
                orderItemRepository.findByOrderId(orderId),
                order.getBranch());
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return toOrderResponse(order,
                orderItemRepository.findByOrderId(orderId),
                order.getBranch());
    }

    @Override
    public List<OrderSummaryResponse> getCustomerOrders(Long customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(this::toSummaryResponse).toList();
    }

    @Override
    public List<OrderResponse> getBranchOrders(Long ownerId, String status) {
        Branch branch = branchRepository.findByOwnerId(ownerId).stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        List<Order> orders = status != null && !status.isBlank()
                ? orderRepository.findByBranchIdAndStatusOrderByCreatedAtDesc(
                branch.getId(), OrderStatus.valueOf(status.toUpperCase()))
                : orderRepository.findByBranchIdOrderByCreatedAtDesc(branch.getId());

        return orders.stream().map(o -> toOrderResponse(o,
                orderItemRepository.findByOrderId(o.getId()), branch)).toList();
    }

    @Override
    public List<OrderResponse> getWorkerOrders(Long workerId) {
        BranchStaff staff = branchStaffRepository.findAll().stream()
                .filter(s -> s.getUser().getId().equals(workerId) && s.getIsActive())
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found"));

        Branch branch = staff.getBranch();
        List<OrderStatus> activeStatuses = List.of(
                OrderStatus.CONFIRMED, OrderStatus.PREPARING, OrderStatus.READY_FOR_PICKUP);

        return orderRepository.findByBranchIdOrderByCreatedAtDesc(branch.getId())
                .stream()
                .filter(o -> activeStatuses.contains(o.getStatus()))
                .map(o -> toOrderResponse(o,
                        orderItemRepository.findByOrderId(o.getId()), branch))
                .toList();
    }

    @Override
    public List<OrderResponse> getDeliveryBoyOrders(Long deliveryBoyId) {
        return orderRepository
                .findByDeliveryBoyIdAndStatusOrderByCreatedAtDesc(
                        deliveryBoyId, OrderStatus.OUT_FOR_DELIVERY)
                .stream().map(o -> toOrderResponse(o,
                        orderItemRepository.findByOrderId(o.getId()), o.getBranch()))
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long userId, Long orderId,
                                           UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        validateStatusTransition(order.getStatus(), request.getStatus(), user.getRole());

        OrderStatus previousStatus = order.getStatus();
        order.setStatus(request.getStatus());
        setStatusTimestamp(order, request.getStatus());
        orderRepository.save(order);

        saveStatusHistory(order, previousStatus, request.getStatus(), user, request.getNote());

        String notifTitle = "Order Update";
        String notifBody = "Your order " + order.getOrderNumber() +
                " is now " + request.getStatus().name().replace("_", " ").toLowerCase();
        notificationService.sendOrderNotification(order, notifTitle, notifBody);

        return toOrderResponse(order,
                orderItemRepository.findByOrderId(orderId), order.getBranch());
    }

    @Override
    @Transactional
    public OrderResponse assignDeliveryBoy(Long ownerId, Long orderId,
                                           AssignDeliveryBoyRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        User deliveryBoy = userRepository.findById(request.getDeliveryBoyId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery boy not found"));

        if (deliveryBoy.getRole() != UserRole.DELIVERY_BOY) {
            throw new BusinessException("Selected user is not a delivery boy");
        }

        order.setDeliveryBoy(deliveryBoy);
        orderRepository.save(order);

        notificationService.sendOrderNotification(order,
                "Order Assigned",
                "You have been assigned order " + order.getOrderNumber());

        return toOrderResponse(order,
                orderItemRepository.findByOrderId(orderId), order.getBranch());
    }

    @Override
    @Transactional
    public OrderResponse reorder(Long customerId, Long orderId) {
        Order previousOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!previousOrder.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("Access denied");
        }

        List<OrderItem> previousItems = orderItemRepository.findByOrderId(orderId);

        PlaceOrderRequest reorderRequest = new PlaceOrderRequest();
        reorderRequest.setDeliveryAddressId(previousOrder.getDeliveryAddress().getId());
        reorderRequest.setDeliveryNote(previousOrder.getDeliveryNote());

        List<PlaceOrderRequest.OrderItemRequest> items = previousItems.stream().map(item -> {
            PlaceOrderRequest.OrderItemRequest itemReq = new PlaceOrderRequest.OrderItemRequest();
            itemReq.setMenuItemId(item.getMenuItem().getId());
            itemReq.setQuantity(item.getQuantity());
            return itemReq;
        }).toList();

        reorderRequest.setItems(items);
        return placeOrder(customerId, reorderRequest);
    }

    private void validateStatusTransition(OrderStatus current,
                                          OrderStatus next, UserRole role) {
        Map<OrderStatus, List<OrderStatus>> allowed = new EnumMap<>(OrderStatus.class);
        allowed.put(OrderStatus.PLACED, List.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED));
        allowed.put(OrderStatus.CONFIRMED, List.of(OrderStatus.PREPARING));
        allowed.put(OrderStatus.PREPARING, List.of(OrderStatus.READY_FOR_PICKUP));
        allowed.put(OrderStatus.READY_FOR_PICKUP, List.of(OrderStatus.OUT_FOR_DELIVERY));
        allowed.put(OrderStatus.OUT_FOR_DELIVERY, List.of(OrderStatus.DELIVERED));

        if (!allowed.getOrDefault(current, List.of()).contains(next)) {
            throw new BusinessException("Invalid status transition from " +
                    current + " to " + next);
        }
    }

    private void setStatusTimestamp(Order order, OrderStatus status) {
        switch (status) {
            case CONFIRMED -> order.setConfirmedAt(LocalDateTime.now());
            case PREPARING -> order.setPreparingAt(LocalDateTime.now());
            case READY_FOR_PICKUP -> order.setReadyAt(LocalDateTime.now());
            case OUT_FOR_DELIVERY -> order.setDispatchedAt(LocalDateTime.now());
            case DELIVERED -> order.setDeliveredAt(LocalDateTime.now());
            default -> {}
        }
    }

    private void saveStatusHistory(Order order, OrderStatus from,
                                   OrderStatus to, User changedBy, String note) {
        statusHistoryRepository.save(OrderStatusHistory.builder()
                .order(order)
                .changedBy(changedBy)
                .fromStatus(from)
                .toStatus(to)
                .note(note)
                .build());
    }

    private OrderSummaryResponse toSummaryResponse(Order order) {
        return OrderSummaryResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus())
                .paymentStatus(order.getPaymentStatus())
                .totalAmount(order.getTotalAmount())
                .itemCount(order.getOrderItems() != null ? order.getOrderItems().size() : 0)
                .createdAt(order.getCreatedAt())
                .build();
    }

    private OrderResponse toOrderResponse(Order order,
                                          List<OrderItem> items, Branch branch) {
        String upiDeepLink = upiQrUtil.generateUpiDeepLink(
                branch.getUpiId(), branch.getUpiName(),
                order.getTotalAmount(), order.getOrderNumber());

        List<OrderItemResponse> itemResponses = items.stream().map(item ->
                OrderItemResponse.builder()
                        .id(item.getId())
                        .name(item.getName())
                        .unit(item.getUnit())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .build()).toList();

        AddressResponse addressResponse = AddressResponse.builder()
                .id(order.getDeliveryAddress().getId())
                .label(order.getDeliveryAddress().getLabel())
                .addressLine(order.getDeliveryAddress().getAddressLine())
                .landmark(order.getDeliveryAddress().getLandmark())
                .latitude(order.getDeliveryAddress().getLatitude())
                .longitude(order.getDeliveryAddress().getLongitude())
                .isDefault(order.getDeliveryAddress().getIsDefault())
                .build();

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus())
                .paymentStatus(order.getPaymentStatus())
                .customerName(order.getCustomer().getName())
                .customerPhone(order.getCustomer().getPhone())
                .deliveryBoyName(order.getDeliveryBoy() != null ?
                        order.getDeliveryBoy().getName() : null)
                .deliveryBoyPhone(order.getDeliveryBoy() != null ?
                        order.getDeliveryBoy().getPhone() : null)
                .deliveryAddress(addressResponse)
                .deliveryNote(order.getDeliveryNote())
                .items(itemResponses)
                .subtotal(order.getSubtotal())
                .deliveryCharge(order.getDeliveryCharge())
                .totalAmount(order.getTotalAmount())
                .utrNumber(order.getUtrNumber())
                .upiId(branch.getUpiId())
                .upiDeepLink(upiDeepLink)
                .cancellationDeadline(order.getCancellationDeadline())
                .createdAt(order.getCreatedAt())
                .confirmedAt(order.getConfirmedAt())
                .preparingAt(order.getPreparingAt())
                .readyAt(order.getReadyAt())
                .dispatchedAt(order.getDispatchedAt())
                .deliveredAt(order.getDeliveredAt())
                .paymentConfirmedAt(order.getPaymentConfirmedAt())
                .build();
    }
}