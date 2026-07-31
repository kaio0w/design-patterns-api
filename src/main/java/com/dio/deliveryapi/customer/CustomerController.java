package com.dio.deliveryapi.customer;

import com.dio.deliveryapi.customer.dto.CustomerRequest;
import com.dio.deliveryapi.customer.dto.CustomerResponse;
import com.dio.deliveryapi.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@RequestBody @Valid CustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setDeliveryAddress(request.deliveryAddress());
        customer.setNotificationChannel(request.notificationChannel());
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @GetMapping("/{id}")
    public CustomerResponse findById(@PathVariable Long id) {
        return customerRepository.findById(id)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    @GetMapping
    public ResponseEntity<Iterable<CustomerResponse>> findAll() {
        var customers = customerRepository.findAll().stream().map(CustomerResponse::from).toList();
        return ResponseEntity.ok(customers);
    }
}
