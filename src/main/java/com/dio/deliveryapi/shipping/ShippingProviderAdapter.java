package com.dio.deliveryapi.shipping;

import com.dio.deliveryapi.order.entity.Order;

public interface ShippingProviderAdapter {

    ShippingProvider getProvider();

    String ship(Order order);
}
