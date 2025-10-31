package com.example.LumiereSecrete.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
@Entity
@Table(name = "Address")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AddressID")
    private Long id;

    @NotBlank(message = "Город обязателен для заполнения")
    @Size(min = 2, message = "Название города должно содержать минимум 2 символа")
    private String city;
    @Size(min = 2, message = "Название улицы должно содержать минимум 2 символа")
    private String street;
}
