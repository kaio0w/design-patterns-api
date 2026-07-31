package com.dio.deliveryapi.product;

import com.dio.deliveryapi.exception.ResourceNotFoundException;
import com.dio.deliveryapi.product.dto.ProductRequest;
import com.dio.deliveryapi.product.dto.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@RequestBody @Valid ProductRequest request) {
        Product product = new Product();
        product.setName(request.name());
        product.setCategory(request.category());
        product.setBasePrice(request.basePrice());
        return ProductResponse.from(productRepository.save(product));
    }

    @GetMapping("/{id}")
    public ProductResponse findById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    @GetMapping
    public ResponseEntity<Iterable<ProductResponse>> findAll() {
        var products = productRepository.findAll().stream().map(ProductResponse::from).toList();
        return ResponseEntity.ok(products);
    }
}
