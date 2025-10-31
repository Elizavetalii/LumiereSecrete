package com.example.LumiereSecrete.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "Sizes")
public class Size {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SizeID")
    private Long id;

    private String size;
}
