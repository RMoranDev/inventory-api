package com.inventory.api.model.dto.request;

import com.inventory.api.model.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record InventoryTransactionRequest(
        @NotNull
        Long productId,

        @NotNull
        TransactionType type,

        @Size(max = 255)
        String notes,

        @NotNull
        @Positive
        Integer quantity
) {
}
