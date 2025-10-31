package com.example.LumiereSecrete.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryUpdateRequest(
@NotBlank(message = "Название категории не может быть пустым")
        String name
                ) {}
