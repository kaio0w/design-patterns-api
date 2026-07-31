package com.dio.deliveryapi.order.status;

import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.order.entity.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class KitchenObserver implements OrderStatusObserver {

    @Override
    public void onStatusChanged(Order order) {
        if (order.getStatus() == OrderStatus.IN_PREPARATION) {
            log.info("[KITCHEN] Start preparing order #{} ({} item(s))", order.getId(), order.getItems().size());
        }
    }
}
