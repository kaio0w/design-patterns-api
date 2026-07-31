package com.dio.deliveryapi.shipping.external;

import java.util.Map;
import java.util.UUID;

/**
 * Stand-in for a different 3rd-party SDK with an incompatible, map-based contract.
 */
public class LogiCargoApiClient {

    public Map<String, String> requestPickup(Map<String, String> shipmentData) {
        return Map.of("trackingCode", "LOGICARGO-" + UUID.randomUUID(), "status", "SCHEDULED");
    }
}
