package com.inventory.api.model.dto.response;

import com.inventory.api.model.enums.Role;

public record LoginResponse(
        String token,
        String type,
        Long id,
        String name,
        String email,
        Role role) {
}
