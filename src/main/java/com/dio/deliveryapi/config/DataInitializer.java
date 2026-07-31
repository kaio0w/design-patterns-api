package com.dio.deliveryapi.config;

import com.dio.deliveryapi.product.Product;
import com.dio.deliveryapi.product.ProductRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    public DataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        seed("Pizza Margherita", "Pizza", new BigDecimal("39.90"));
        seed("Cheeseburger", "Burger", new BigDecimal("24.90"));
        seed("Coca-Cola 350ml", "Beverage", new BigDecimal("6.50"));
    }

    private void seed(String name, String category, BigDecimal price) {
        Product product = new Product();
        product.setName(name);
        product.setCategory(category);
        product.setBasePrice(price);
        productRepository.save(product);
    }
}
