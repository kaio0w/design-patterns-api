package com.dio.deliveryapi.shipping.external;

import java.util.UUID;

/**
 * Stand-in for a 3rd-party SDK we don't control: a simple two-argument call.
 */
public class FastExpressApiClient {

    public String sendPackage(String recipientName, String address) {
        return "FASTEXPRESS-" + UUID.randomUUID();
    }
}
