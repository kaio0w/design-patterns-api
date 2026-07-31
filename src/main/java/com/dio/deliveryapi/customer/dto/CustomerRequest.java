package com.dio.deliveryapi.customer.dto;

import com.dio.deliveryapi.notification.NotificationChannel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CustomerRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String phone,
        @NotBlank String deliveryAddress,
        @NotNull NotificationChannel notificationChannel) {
}
