package com.example.LumiereSecrete.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductUpdateRequest(
@NotBlank(message = "Название обязательно")
        String name,
@NotNull(message = "categoryId обязателен")
        Integer categoryId
                ) {}
