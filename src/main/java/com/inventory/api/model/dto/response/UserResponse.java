package com.inventory.api.model.dto.response;

public record UserResponse(
        Long id,
        String name,
        String email,
        boolean active
) {}
