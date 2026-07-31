package com.dio.deliveryapi.order;

import com.dio.deliveryapi.order.dto.OrderPaymentResponse;
import com.dio.deliveryapi.order.dto.OrderRequest;
import com.dio.deliveryapi.order.dto.OrderResponse;
import com.dio.deliveryapi.order.dto.OrderStatusUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderFacade orderFacade;

    public OrderController(OrderFacade orderFacade) {
        this.orderFacade = orderFacade;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@RequestBody @Valid OrderRequest request) {
        return OrderResponse.from(orderFacade.createOrder(request));
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable Long id) {
        return OrderResponse.from(orderFacade.getOrder(id));
    }

    @PostMapping("/{id}/pay")
    public OrderPaymentResponse pay(@PathVariable Long id) {
        return OrderPaymentResponse.from(orderFacade.payOrder(id));
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id, @RequestBody @Valid OrderStatusUpdateRequest request) {
        return OrderResponse.from(orderFacade.advanceStatus(id, request.status()));
    }

    @PostMapping("/{id}/dispatch")
    public OrderResponse dispatch(@PathVariable Long id) {
        return OrderResponse.from(orderFacade.dispatch(id));
    }
}
