package com.dio.deliveryapi.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record OrderItemExtraRequest(
        @NotBlank String name,
        @NotNull @DecimalMin("0.0") BigDecimal price) {
}
