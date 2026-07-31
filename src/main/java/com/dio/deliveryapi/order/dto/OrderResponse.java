package com.dio.deliveryapi.order.dto;

import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.order.entity.OrderStatus;
import com.dio.deliveryapi.order.entity.PaymentMethod;
import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(
        Long id,
        Long customerId,
        String deliveryAddress,
        PaymentMethod paymentMethod,
        OrderStatus status,
        BigDecimal total,
        List<OrderItemResponse> items,
        String shippingProvider,
        String shippingTrackingCode) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getDeliveryAddress(),
                order.getPaymentMethod(),
                order.getStatus(),
                order.getTotal(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                order.getShippingProvider(),
                order.getShippingTrackingCode());
    }
}
