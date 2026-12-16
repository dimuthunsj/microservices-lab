package com.uae.interviewlab.order.dto;

public record OrderResponse(long orderId, int productId, int quantity, OrderStatus status) { }