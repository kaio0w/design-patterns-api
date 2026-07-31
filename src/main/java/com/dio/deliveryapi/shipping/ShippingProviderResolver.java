package com.dio.deliveryapi.shipping;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ShippingProviderResolver {

    private final Map<ShippingProvider, ShippingProviderAdapter> adapters;
    private final ShippingProvider activeProvider;

    public ShippingProviderResolver(
            List<ShippingProviderAdapter> adapters,
            @Value("${delivery.shipping.active-provider}") ShippingProvider activeProvider) {
        this.adapters = adapters.stream()
                .collect(Collectors.toMap(ShippingProviderAdapter::getProvider, Function.identity()));
        this.activeProvider = activeProvider;
    }

    public ShippingProviderAdapter resolveActive() {
        return adapters.get(activeProvider);
    }
}
