package com.uae.interviewlab.inventory.service;

import com.uae.interviewlab.inventory.dto.InventoryResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryServiceTest {
    private final InventoryService inventoryService = new InventoryService();

    @Test
    void returnsAvailableProductQuantity() {
        InventoryResponse response = inventoryService.getInventory(101);

        assertEquals(new InventoryResponse(101, 10, true), response);
    }

    @Test
    void returnsUnavailableProductWhenQuantityIsZero() {
        InventoryResponse response = inventoryService.getInventory(103);

        assertEquals(0, response.availableQuantity());
        assertFalse(response.available());
    }

    @Test
    void marksPositiveStockAsAvailable() {
        assertTrue(inventoryService.getInventory(102).available());
    }

    @Test
    void throwsMeaningfulExceptionForUnknownProduct() {
        ProductNotFoundException exception = assertThrows(
                ProductNotFoundException.class,
                () -> inventoryService.getInventory(999)
        );

        assertEquals("Product 999 was not found in inventory", exception.getMessage());
    }
}