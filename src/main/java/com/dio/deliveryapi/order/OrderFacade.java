package com.dio.deliveryapi.order;

import com.dio.deliveryapi.customer.Customer;
import com.dio.deliveryapi.customer.CustomerRepository;
import com.dio.deliveryapi.exception.IllegalOrderStateException;
import com.dio.deliveryapi.exception.ResourceNotFoundException;
import com.dio.deliveryapi.order.builder.OrderBuilder;
import com.dio.deliveryapi.order.dto.OrderItemRequest;
import com.dio.deliveryapi.order.dto.OrderRequest;
import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.order.entity.OrderItem;
import com.dio.deliveryapi.order.entity.OrderItemExtra;
import com.dio.deliveryapi.order.entity.OrderStatus;
import com.dio.deliveryapi.order.status.OrderStatusPublisher;
import com.dio.deliveryapi.order.validation.OrderValidationChain;
import com.dio.deliveryapi.payment.PaymentResult;
import com.dio.deliveryapi.payment.PaymentStrategy;
import com.dio.deliveryapi.payment.PaymentStrategyResolver;
import com.dio.deliveryapi.pricing.OrderItemPricingCalculator;
import com.dio.deliveryapi.product.Product;
import com.dio.deliveryapi.product.ProductRepository;
import com.dio.deliveryapi.shipping.ShippingProviderAdapter;
import com.dio.deliveryapi.shipping.ShippingProviderResolver;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Single entry point used by {@link OrderController}. Coordinates the Builder, Chain of
 * Responsibility, Decorator, Strategy, Observer and Adapter pieces so the controller never
 * has to know how an order is assembled, validated, priced, paid, or shipped.
 */
@Service
public class OrderFacade {

    private static final List<OrderStatus> LIFECYCLE = List.of(
            OrderStatus.CREATED, OrderStatus.VALIDATED, OrderStatus.PAID,
            OrderStatus.IN_PREPARATION, OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED);

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderValidationChain validationChain;
    private final OrderItemPricingCalculator pricingCalculator;
    private final PaymentStrategyResolver paymentStrategyResolver;
    private final OrderStatusPublisher statusPublisher;
    private final ShippingProviderResolver shippingProviderResolver;

    public OrderFacade(
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            OrderValidationChain validationChain,
            OrderItemPricingCalculator pricingCalculator,
            PaymentStrategyResolver paymentStrategyResolver,
            OrderStatusPublisher statusPublisher,
            ShippingProviderResolver shippingProviderResolver) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.validationChain = validationChain;
        this.pricingCalculator = pricingCalculator;
        this.paymentStrategyResolver = paymentStrategyResolver;
        this.statusPublisher = statusPublisher;
        this.shippingProviderResolver = shippingProviderResolver;
    }

    @Transactional
    public Order createOrder(OrderRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));

        OrderBuilder builder = new OrderBuilder()
                .withCustomer(customer)
                .withDeliveryAddress(request.deliveryAddress())
                .withPaymentMethod(request.paymentMethod());

        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + itemRequest.productId()));
            List<OrderItemExtra> extras = itemRequest.extras() == null
                    ? List.of()
                    : itemRequest.extras().stream()
                            .map(extra -> new OrderItemExtra(extra.name(), extra.price()))
                            .toList();
            builder.addItem(product, itemRequest.quantity(), extras);
        }

        Order order = builder.build();
        validationChain.validate(order);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            item.setUnitPrice(pricingCalculator.calculateUnitPrice(item));
            item.setLineTotal(pricingCalculator.calculateLineTotal(item));
            total = total.add(item.getLineTotal());
        }
        order.setTotal(total);
        order.setStatus(OrderStatus.VALIDATED);

        Order saved = orderRepository.save(order);
        statusPublisher.publish(saved);
        return saved;
    }

    public Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    @Transactional
    public OrderPaymentOutcome payOrder(Long orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.VALIDATED) {
            throw new IllegalOrderStateException(
                    "Order must be VALIDATED to be paid, current status: " + order.getStatus());
        }

        PaymentStrategy strategy = paymentStrategyResolver.resolve(order.getPaymentMethod());
        PaymentResult result = strategy.pay(order.getTotal());

        if (result.approved()) {
            order.setStatus(OrderStatus.PAID);
            orderRepository.save(order);
            statusPublisher.publish(order);
        }
        return new OrderPaymentOutcome(order, result);
    }

    @Transactional
    public Order advanceStatus(Long orderId, OrderStatus newStatus) {
        Order order = getOrder(orderId);
        assertValidTransition(order.getStatus(), newStatus);
        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);
        statusPublisher.publish(saved);
        return saved;
    }

    @Transactional
    public Order dispatch(Long orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.OUT_FOR_DELIVERY) {
            throw new IllegalOrderStateException(
                    "Order must be OUT_FOR_DELIVERY to dispatch, current status: " + order.getStatus());
        }
        ShippingProviderAdapter adapter = shippingProviderResolver.resolveActive();
        String trackingCode = adapter.ship(order);
        order.setShippingProvider(adapter.getProvider().name());
        order.setShippingTrackingCode(trackingCode);
        return orderRepository.save(order);
    }

    private void assertValidTransition(OrderStatus current, OrderStatus next) {
        if (next == OrderStatus.CANCELLED) {
            if (current == OrderStatus.DELIVERED || current == OrderStatus.CANCELLED) {
                throw new IllegalOrderStateException("Cannot cancel an order that is " + current);
            }
            return;
        }
        int currentIndex = LIFECYCLE.indexOf(current);
        int nextIndex = LIFECYCLE.indexOf(next);
        if (currentIndex < 0 || nextIndex != currentIndex + 1) {
            throw new IllegalOrderStateException("Cannot move order from " + current + " to " + next);
        }
    }
}
