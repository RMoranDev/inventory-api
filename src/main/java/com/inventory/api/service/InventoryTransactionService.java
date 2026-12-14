package com.inventory.api.service;

import com.inventory.api.exception.BadRequestException;
import com.inventory.api.exception.ConflictException;
import com.inventory.api.exception.ResourceNotFoundException;
import com.inventory.api.model.dto.request.InventoryTransactionRequest;
import com.inventory.api.model.dto.response.InventoryTransactionResponse;
import com.inventory.api.model.entities.InventoryTransaction;
import com.inventory.api.model.entities.Product;
import com.inventory.api.model.entities.User;
import com.inventory.api.repository.InventoryTransactionRepository;
import com.inventory.api.repository.ProductRepository;
import com.inventory.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryTransactionService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryTransactionRepository transactionRepository;

    @Transactional
    public InventoryTransactionResponse registerTransaction(InventoryTransactionRequest request, String email) {
        if (request.quantity() == null || request.quantity() <= 0) {
            throw new BadRequestException("Quantidade inválida");
        }

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        int newQuantity = switch (request.type()) {
            case ENTRADA -> product.getQuantity() + request.quantity();
            case SAIDA -> {
                if (product.getQuantity() < request.quantity()) {
                    throw new ConflictException("Estoque insuficiente");
                }
                yield product.getQuantity() - request.quantity();
            }
        };
        product.setQuantity(newQuantity);

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(product);
        transaction.setUser(user);
        transaction.setType(request.type());
        transaction.setQuantity(request.quantity());
        transaction.setNotes(request.notes());

        InventoryTransaction savedTransaction = transactionRepository.save(transaction);

        return toResponse(savedTransaction);
    }

    @Transactional(readOnly = true)
    public List<InventoryTransaction> history(Long productId) {
        return  transactionRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    private InventoryTransactionResponse toResponse(InventoryTransaction inventoryTransaction) {
        return new InventoryTransactionResponse(
                inventoryTransaction.getId(),
                inventoryTransaction.getProduct().getId(),
                inventoryTransaction.getProduct().getSku(),
                inventoryTransaction.getProduct().getName(),
                inventoryTransaction.getType(),
                inventoryTransaction.getQuantity(),
                inventoryTransaction.getProduct().getQuantity(),
                inventoryTransaction.getNotes(),
                inventoryTransaction.getCreatedAt(),
                inventoryTransaction.getUser().getId(),
                inventoryTransaction.getUser().getName()
        );
    }

}
