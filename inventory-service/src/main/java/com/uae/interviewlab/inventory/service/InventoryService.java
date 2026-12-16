package com.uae.interviewlab.inventory.service;

import com.uae.interviewlab.inventory.dto.InventoryResponse;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class InventoryService {
    private final Map<Integer, Integer> availableQuantities = Map.of(
            101, 10,
            102, 5,
            103, 0
    );

    public InventoryResponse getInventory(int productId) {
        Integer quantity = availableQuantities.get(productId);
        if (quantity == null) {
            throw new ProductNotFoundException(productId);
        }
        return new InventoryResponse(productId, quantity, quantity > 0);
    }
}