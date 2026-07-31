package com.dio.deliveryapi.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.dio.deliveryapi.customer.Customer;
import com.dio.deliveryapi.customer.CustomerRepository;
import com.dio.deliveryapi.exception.IllegalOrderStateException;
import com.dio.deliveryapi.exception.ResourceNotFoundException;
import com.dio.deliveryapi.order.dto.OrderItemRequest;
import com.dio.deliveryapi.order.dto.OrderRequest;
import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.order.entity.OrderStatus;
import com.dio.deliveryapi.order.entity.PaymentMethod;
import com.dio.deliveryapi.order.status.OrderStatusPublisher;
import com.dio.deliveryapi.order.validation.OrderValidationChain;
import com.dio.deliveryapi.payment.PaymentResult;
import com.dio.deliveryapi.payment.PaymentStrategy;
import com.dio.deliveryapi.payment.PaymentStrategyResolver;
import com.dio.deliveryapi.pricing.OrderItemPricingCalculator;
import com.dio.deliveryapi.product.Product;
import com.dio.deliveryapi.product.ProductRepository;
import com.dio.deliveryapi.shipping.ShippingProvider;
import com.dio.deliveryapi.shipping.ShippingProviderAdapter;
import com.dio.deliveryapi.shipping.ShippingProviderResolver;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderFacadeTest {

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderStatusPublisher statusPublisher;
    @Mock
    private ShippingProviderResolver shippingProviderResolver;
    @Mock
    private PaymentStrategyResolver paymentStrategyResolver;
    @Mock
    private PaymentStrategy paymentStrategy;
    @Mock
    private ShippingProviderAdapter shippingProviderAdapter;

    private OrderFacade orderFacade;

    @BeforeEach
    void setUp() {
        orderFacade = new OrderFacade(
                customerRepository,
                productRepository,
                orderRepository,
                new OrderValidationChain(
                        new com.dio.deliveryapi.order.validation.CustomerValidator(),
                        new com.dio.deliveryapi.order.validation.ItemsAvailabilityValidator(),
                        new com.dio.deliveryapi.order.validation.DeliveryAddressValidator(),
                        new com.dio.deliveryapi.order.validation.PaymentMethodValidator()),
                new OrderItemPricingCalculator(),
                paymentStrategyResolver,
                statusPublisher,
                shippingProviderResolver);
    }

    @Test
    void createOrderResolvesCustomerAndProductsPricesItemsAndPublishesStatus() {
        Customer customer = new Customer();
        customer.setId(1L);
        Product product = new Product();
        product.setId(10L);
        product.setBasePrice(new BigDecimal("20.00"));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderRequest request = new OrderRequest(1L, "Rua A, 100", PaymentMethod.PIX,
                List.of(new OrderItemRequest(10L, 2, List.of())));

        Order created = orderFacade.createOrder(request);

        assertThat(created.getStatus()).isEqualTo(OrderStatus.VALIDATED);
        assertThat(created.getTotal()).isEqualByComparingTo("40.00");
        verify(statusPublisher).publish(created);
    }

    @Test
    void createOrderFailsFastWhenCustomerDoesNotExist() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        OrderRequest request = new OrderRequest(1L, "Rua A, 100", PaymentMethod.PIX,
                List.of(new OrderItemRequest(10L, 1, List.of())));

        assertThatThrownBy(() -> orderFacade.createOrder(request))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(productRepository, orderRepository, statusPublisher);
    }

    @Test
    void payOrderMovesValidatedOrderToPaidWhenApproved() {
        Order order = new Order();
        order.setId(5L);
        order.setStatus(OrderStatus.VALIDATED);
        order.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        order.setTotal(new BigDecimal("40.00"));

        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));
        when(paymentStrategyResolver.resolve(PaymentMethod.CREDIT_CARD)).thenReturn(paymentStrategy);
        when(paymentStrategy.pay(new BigDecimal("40.00")))
                .thenReturn(new PaymentResult(true, "CC-1", "approved"));
        when(orderRepository.save(order)).thenReturn(order);

        OrderPaymentOutcome outcome = orderFacade.payOrder(5L);

        assertThat(outcome.order().getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(outcome.paymentResult().approved()).isTrue();
        verify(statusPublisher).publish(order);
    }

    @Test
    void payOrderKeepsPendingStatusWhenPaymentIsNotApproved() {
        Order order = new Order();
        order.setId(5L);
        order.setStatus(OrderStatus.VALIDATED);
        order.setPaymentMethod(PaymentMethod.BOLETO);
        order.setTotal(new BigDecimal("40.00"));

        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));
        when(paymentStrategyResolver.resolve(PaymentMethod.BOLETO)).thenReturn(paymentStrategy);
        when(paymentStrategy.pay(new BigDecimal("40.00")))
                .thenReturn(new PaymentResult(false, "BOL-1", "pending"));

        OrderPaymentOutcome outcome = orderFacade.payOrder(5L);

        assertThat(outcome.order().getStatus()).isEqualTo(OrderStatus.VALIDATED);
        verifyNoInteractions(statusPublisher);
    }

    @Test
    void payOrderRejectsOrderThatIsNotYetValidated() {
        Order order = new Order();
        order.setId(5L);
        order.setStatus(OrderStatus.CREATED);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderFacade.payOrder(5L)).isInstanceOf(IllegalOrderStateException.class);
    }

    @Test
    void advanceStatusRejectsSkippingLifecycleSteps() {
        Order order = new Order();
        order.setId(7L);
        order.setStatus(OrderStatus.VALIDATED);
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderFacade.advanceStatus(7L, OrderStatus.OUT_FOR_DELIVERY))
                .isInstanceOf(IllegalOrderStateException.class);
    }

    @Test
    void advanceStatusAllowsCancellingAnActiveOrder() {
        Order order = new Order();
        order.setId(7L);
        order.setStatus(OrderStatus.PAID);
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        Order result = orderFacade.advanceStatus(7L, OrderStatus.CANCELLED);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void dispatchRequiresOrderToBeOutForDelivery() {
        Order order = new Order();
        order.setId(9L);
        order.setStatus(OrderStatus.PAID);
        when(orderRepository.findById(9L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderFacade.dispatch(9L)).isInstanceOf(IllegalOrderStateException.class);
    }

    @Test
    void dispatchUsesTheActiveShippingAdapterAndRecordsTrackingCode() {
        Order order = new Order();
        order.setId(9L);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        when(orderRepository.findById(9L)).thenReturn(Optional.of(order));
        when(shippingProviderResolver.resolveActive()).thenReturn(shippingProviderAdapter);
        when(shippingProviderAdapter.getProvider()).thenReturn(ShippingProvider.FAST_EXPRESS);
        when(shippingProviderAdapter.ship(order)).thenReturn("FASTEXPRESS-123");
        when(orderRepository.save(order)).thenReturn(order);

        Order result = orderFacade.dispatch(9L);

        assertThat(result.getShippingTrackingCode()).isEqualTo("FASTEXPRESS-123");
        assertThat(result.getShippingProvider()).isEqualTo("FAST_EXPRESS");
    }
}
