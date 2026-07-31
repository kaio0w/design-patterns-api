package com.dio.deliveryapi.customer.dto;

import com.dio.deliveryapi.customer.Customer;
import com.dio.deliveryapi.notification.NotificationChannel;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        String deliveryAddress,
        NotificationChannel notificationChannel) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getDeliveryAddress(),
                customer.getNotificationChannel());
    }
}
