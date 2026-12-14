package com.inventory.api.controller;

import com.inventory.api.model.dto.request.InventoryTransactionRequest;
import com.inventory.api.model.dto.response.InventoryTransactionResponse;
import com.inventory.api.service.InventoryTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class InventoryTransactionController {

    private final InventoryTransactionService inventoryTransactionService;

    @PostMapping
    public ResponseEntity<InventoryTransactionResponse> create(@Valid @RequestBody InventoryTransactionRequest request,
                                                               @AuthenticationPrincipal UserDetails usuarioLogado) {

        InventoryTransactionResponse inventoryTransactionResponse = inventoryTransactionService.registerTransaction(request, usuarioLogado.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryTransactionResponse);
    }
}
