// service/OrderService.java
package com.delivpro.service;

import com.delivpro.dto.request.AssignDeliveryBoyRequest;
import com.delivpro.dto.request.PlaceOrderRequest;
import com.delivpro.dto.request.UpdateOrderStatusRequest;
import com.delivpro.dto.response.OrderResponse;
import com.delivpro.dto.response.OrderSummaryResponse;
import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(Long customerId, PlaceOrderRequest request);
    OrderResponse cancelOrder(Long customerId, Long orderId);
    OrderResponse getOrderById(Long orderId);
    List<OrderSummaryResponse> getCustomerOrders(Long customerId);
    List<OrderResponse> getBranchOrders(Long ownerId, String status);
    List<OrderResponse> getWorkerOrders(Long workerId);
    List<OrderResponse> getDeliveryBoyOrders(Long deliveryBoyId);
    OrderResponse updateOrderStatus(Long userId, Long orderId, UpdateOrderStatusRequest request);
    OrderResponse assignDeliveryBoy(Long ownerId, Long orderId, AssignDeliveryBoyRequest request);
    OrderResponse reorder(Long customerId, Long orderId);
}