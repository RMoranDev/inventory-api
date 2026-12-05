package com.inventory.api.model.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CategoryCreateRequest(

        @NotBlank
        String name,

        String description
) {}
