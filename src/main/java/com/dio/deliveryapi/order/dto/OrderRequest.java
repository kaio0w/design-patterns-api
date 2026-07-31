package com.dio.deliveryapi.order.dto;

import com.dio.deliveryapi.order.entity.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OrderRequest(
        @NotNull Long customerId,
        @NotBlank String deliveryAddress,
        @NotNull PaymentMethod paymentMethod,
        @NotEmpty @Valid List<OrderItemRequest> items) {
}
