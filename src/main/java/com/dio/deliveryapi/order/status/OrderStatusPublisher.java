package com.dio.deliveryapi.order.status;

import com.dio.deliveryapi.order.entity.Order;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OrderStatusPublisher {

    private final List<OrderStatusObserver> observers;

    public OrderStatusPublisher(List<OrderStatusObserver> observers) {
        this.observers = observers;
    }

    public void publish(Order order) {
        observers.forEach(observer -> observer.onStatusChanged(order));
    }
}
