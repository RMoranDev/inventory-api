package com.inventory.api.model.dto;

public record CategoryResponse(
        Long id,
        String name,
        String description
) {}
