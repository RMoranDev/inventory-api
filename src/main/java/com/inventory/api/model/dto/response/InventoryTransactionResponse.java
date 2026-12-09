package com.inventory.api.model.dto.response;

import com.inventory.api.model.enums.TransactionType;

import java.time.LocalDateTime;

public record InventoryTransactionResponse(
        Long id,
        Long productId,
        String productSku,
        String productName,
        TransactionType type,
        Integer quantity,
        Integer quantityAfter,
        String notes,
        LocalDateTime createdAt,
        Long userId,
        String userName
) {
}
