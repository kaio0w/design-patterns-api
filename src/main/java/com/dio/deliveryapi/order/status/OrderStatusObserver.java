package com.dio.deliveryapi.order.status;

import com.dio.deliveryapi.order.entity.Order;

public interface OrderStatusObserver {

    void onStatusChanged(Order order);
}
