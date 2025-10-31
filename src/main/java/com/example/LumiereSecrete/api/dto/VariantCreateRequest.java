package com.example.LumiereSecrete.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record VariantCreateRequest(
@NotNull Integer productId,
@NotNull Integer colorId,
@NotNull Integer sizeId,
        String structure,
@NotNull @Min(0) Double price,
        String photo,
        String description,
@NotNull @Min(0) Integer quantity,
@NotNull Integer storeId
        ) {}
