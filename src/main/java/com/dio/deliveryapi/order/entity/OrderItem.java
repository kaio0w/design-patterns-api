package com.dio.deliveryapi.order.entity;

import com.dio.deliveryapi.product.Product;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    private Product product;

    private int quantity;

    @ElementCollection
    @CollectionTable(name = "order_item_extra", joinColumns = @JoinColumn(name = "order_item_id"))
    private List<OrderItemExtra> extras = new ArrayList<>();

    private BigDecimal unitPrice;

    private BigDecimal lineTotal;

    public OrderItem(Product product, int quantity, List<OrderItemExtra> extras) {
        this.product = product;
        this.quantity = quantity;
        this.extras = extras;
    }
}
