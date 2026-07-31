package com.dio.deliveryapi.order.dto;

import com.dio.deliveryapi.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(@NotNull OrderStatus status) {
}
