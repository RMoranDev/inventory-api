package com.inventory.api.model.dto.requets;

import jakarta.validation.constraints.NotBlank;

public record CategoryCreateRequest(

        @NotBlank
        String name,

        String description
) {}
