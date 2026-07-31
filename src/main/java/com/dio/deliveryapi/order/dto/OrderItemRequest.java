package com.dio.deliveryapi.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OrderItemRequest(
        @NotNull Long productId,
        @Min(1) int quantity,
        @Valid List<OrderItemExtraRequest> extras) {
}
