package com.dio.deliveryapi.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dio.deliveryapi.order.entity.PaymentMethod;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class PaymentStrategyTest {

    @Test
    void creditCardPaymentIsApprovedImmediately() {
        PaymentResult result = new CreditCardPaymentStrategy().pay(new BigDecimal("50.00"));

        assertThat(result.approved()).isTrue();
        assertThat(result.transactionId()).startsWith("CC-");
    }

    @Test
    void pixPaymentIsApprovedImmediately() {
        PaymentResult result = new PixPaymentStrategy().pay(new BigDecimal("50.00"));

        assertThat(result.approved()).isTrue();
        assertThat(result.transactionId()).startsWith("PIX-");
    }

    @Test
    void boletoPaymentStaysPendingUntilCompensated() {
        PaymentResult result = new BoletoPaymentStrategy().pay(new BigDecimal("50.00"));

        assertThat(result.approved()).isFalse();
        assertThat(result.transactionId()).startsWith("BOL-");
    }

    @Test
    void resolverDispatchesToTheStrategyMatchingTheOrderPaymentMethod() {
        PaymentStrategyResolver resolver = new PaymentStrategyResolver(List.of(
                new CreditCardPaymentStrategy(), new PixPaymentStrategy(), new BoletoPaymentStrategy()));

        assertThat(resolver.resolve(PaymentMethod.PIX)).isInstanceOf(PixPaymentStrategy.class);
    }

    @Test
    void resolverThrowsWhenNoStrategyIsRegisteredForAMethod() {
        PaymentStrategyResolver resolver = new PaymentStrategyResolver(List.of(new PixPaymentStrategy()));

        assertThatThrownBy(() -> resolver.resolve(PaymentMethod.CREDIT_CARD))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
