package com.example.LumiereSecrete.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "Colors")
public class Color {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GemstoneID")
    private Long id;

    private String nameColor;
    private String colorCode;
}
