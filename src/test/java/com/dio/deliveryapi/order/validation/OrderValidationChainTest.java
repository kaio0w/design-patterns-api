package com.dio.deliveryapi.order.validation;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dio.deliveryapi.customer.Customer;
import com.dio.deliveryapi.exception.OrderValidationException;
import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.order.entity.OrderItem;
import com.dio.deliveryapi.order.entity.PaymentMethod;
import com.dio.deliveryapi.product.Product;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderValidationChainTest {

    private final OrderValidationChain chain = new OrderValidationChain(
            new CustomerValidator(),
            new ItemsAvailabilityValidator(),
            new DeliveryAddressValidator(),
            new PaymentMethodValidator());

    private Order validOrder() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Pizza");

        Order order = new Order();
        order.setCustomer(new Customer());
        order.setDeliveryAddress("Rua das Flores, 123");
        order.setPaymentMethod(PaymentMethod.PIX);
        order.setItems(List.of(new OrderItem(product, 1, List.of())));
        return order;
    }

    @Test
    void fullyPopulatedOrderPassesTheEntireChain() {
        assertThatCode(() -> chain.validate(validOrder())).doesNotThrowAnyException();
    }

    @Test
    void missingCustomerFailsAtTheFirstHandler() {
        Order order = validOrder();
        order.setCustomer(null);

        assertThatThrownBy(() -> chain.validate(order))
                .isInstanceOf(OrderValidationException.class)
                .hasMessageContaining("customer");
    }

    @Test
    void emptyItemsFailsAtTheSecondHandler() {
        Order order = validOrder();
        order.setItems(List.of());

        assertThatThrownBy(() -> chain.validate(order))
                .isInstanceOf(OrderValidationException.class)
                .hasMessageContaining("item");
    }

    @Test
    void blankDeliveryAddressFailsAtTheThirdHandler() {
        Order order = validOrder();
        order.setDeliveryAddress("  ");

        assertThatThrownBy(() -> chain.validate(order))
                .isInstanceOf(OrderValidationException.class)
                .hasMessageContaining("delivery address");
    }

    @Test
    void missingPaymentMethodFailsAtTheLastHandler() {
        Order order = validOrder();
        order.setPaymentMethod(null);

        assertThatThrownBy(() -> chain.validate(order))
                .isInstanceOf(OrderValidationException.class)
                .hasMessageContaining("payment method");
    }
}
