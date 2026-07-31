package com.dio.deliveryapi.shipping;

import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.shipping.external.FastExpressApiClient;
import org.springframework.stereotype.Component;

@Component
public class FastExpressShippingAdapter implements ShippingProviderAdapter {

    private final FastExpressApiClient client = new FastExpressApiClient();

    @Override
    public ShippingProvider getProvider() {
        return ShippingProvider.FAST_EXPRESS;
    }

    @Override
    public String ship(Order order) {
        return client.sendPackage(order.getCustomer().getName(), order.getDeliveryAddress());
    }
}
