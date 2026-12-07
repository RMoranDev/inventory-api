package com.inventory.api.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductCreateRequest(
    @NotBlank
    String name,

    @NotBlank
    String sku,

    String description,

    @PositiveOrZero
    Integer minQuantity,

    @NotNull
    Long categoryId
) {}
