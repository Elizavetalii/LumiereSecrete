package com.example.LumiereSecrete.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "ProductVariant")
public class ProductVariant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProductVariantID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ProductID")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "ColorID")
    private Color color;

    @ManyToOne
    @JoinColumn(name = "SizeID")
    private Size size;

    private String structure;
    private BigDecimal price;
    private String photo;
    private String description;
    private Integer quantity;

    @ManyToOne
    @JoinColumn(name = "StoreID")
    private Store store;
}
