package com.example.LumiereSecrete.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "Stores")
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "StoreID")
    private Long id;

    private String name;
    private String businessHours;
    private String photo;

    @ManyToOne
    @JoinColumn(name = "AddressID")
    private Address address;
}
