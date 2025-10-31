package com.example.LumiereSecrete.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data // Или вручную Геттеры/Сеттеры
public class StoreDto {
    private Integer id; // Nullable для новых магазинов

    @NotBlank(message = "Название магазина обязательно.")
    private String name;

    @NotNull(message = "ID адреса обязателен.")
    @Min(value = 1, message = "ID адреса должен быть положительным числом.")
    private Integer addressid;

    @NotBlank(message = "Часы работы обязательны.")
    private String businesshours;

    // ... (и другие поля, если есть)
}