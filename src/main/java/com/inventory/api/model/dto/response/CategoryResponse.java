package com.inventory.api.model.dto.response;

public record CategoryResponse(
        Long id,
        String name,
        String description
) {}
