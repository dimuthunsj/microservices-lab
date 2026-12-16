package com.uae.interviewlab.order.dto;

public record InventoryResponse(int productId, int availableQuantity, boolean available) { }