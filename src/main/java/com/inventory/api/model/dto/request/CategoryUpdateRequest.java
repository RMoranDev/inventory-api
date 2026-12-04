package com.inventory.api.model.dto.requets;

import jakarta.validation.constraints.Size;

public record CategoryUpdateRequest(
        @Size(min = 2, max = 100)
        String name,

        @Size(max = 255)
        String description
) {
}
