package com.dio.deliveryapi.order.entity;

public enum OrderStatus {
    CREATED,
    VALIDATED,
    PAID,
    IN_PREPARATION,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED
}
