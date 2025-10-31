package com.example.LumiereSecrete.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "Orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OrderID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "UserID")
    private User user;

    @ManyToOne
    @JoinColumn(name = "StoreID")
    private Store store;

    @ManyToOne
    @JoinColumn(name = "StatusID")
    private Status status;

    private String createdAt;
    private BigDecimal totalAmount;
}
