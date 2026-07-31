package com.dio.deliveryapi.shipping;

import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.shipping.external.LogiCargoApiClient;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class LogiCargoShippingAdapter implements ShippingProviderAdapter {

    private final LogiCargoApiClient client = new LogiCargoApiClient();

    @Override
    public ShippingProvider getProvider() {
        return ShippingProvider.LOGI_CARGO;
    }

    @Override
    public String ship(Order order) {
        Map<String, String> shipmentData = Map.of(
                "customer", order.getCustomer().getName(),
                "address", order.getDeliveryAddress());
        return client.requestPickup(shipmentData).get("trackingCode");
    }
}
