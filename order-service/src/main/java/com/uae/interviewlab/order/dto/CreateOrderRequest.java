package com.uae.interviewlab.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest(
        @NotNull(message = "productId is required") @Positive(message = "productId must be a positive integer") Integer productId,
        @NotNull(message = "quantity is required") @Positive(message = "quantity must be a positive integer") Integer quantity) { }