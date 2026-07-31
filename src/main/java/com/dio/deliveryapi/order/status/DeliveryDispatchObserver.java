package com.dio.deliveryapi.order.status;

import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.order.entity.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DeliveryDispatchObserver implements OrderStatusObserver {

    @Override
    public void onStatusChanged(Order order) {
        if (order.getStatus() == OrderStatus.OUT_FOR_DELIVERY) {
            log.info("[DISPATCH] Order #{} is ready for carrier pickup at {}",
                    order.getId(), order.getDeliveryAddress());
        }
    }
}
