package com.uae.interviewlab.inventory.dto;

public record InventoryResponse(int productId, int availableQuantity, boolean available) {
}