package com.dio.deliveryapi.order.builder;

import com.dio.deliveryapi.customer.Customer;
import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.order.entity.OrderItem;
import com.dio.deliveryapi.order.entity.OrderItemExtra;
import com.dio.deliveryapi.order.entity.OrderStatus;
import com.dio.deliveryapi.order.entity.PaymentMethod;
import com.dio.deliveryapi.product.Product;
import java.util.ArrayList;
import java.util.List;

public class OrderBuilder {

    private final Order order = new Order();
    private final List<OrderItem> items = new ArrayList<>();

    public OrderBuilder withCustomer(Customer customer) {
        order.setCustomer(customer);
        return this;
    }

    public OrderBuilder withDeliveryAddress(String deliveryAddress) {
        order.setDeliveryAddress(deliveryAddress);
        return this;
    }

    public OrderBuilder withPaymentMethod(PaymentMethod paymentMethod) {
        order.setPaymentMethod(paymentMethod);
        return this;
    }

    public OrderBuilder addItem(Product product, int quantity, List<OrderItemExtra> extras) {
        items.add(new OrderItem(product, quantity, extras));
        return this;
    }

    public Order build() {
        if (order.getCustomer() == null) {
            throw new IllegalStateException("Customer is required to build an order");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("At least one item is required to build an order");
        }
        order.setItems(items);
        order.setStatus(OrderStatus.CREATED);
        return order;
    }
}
