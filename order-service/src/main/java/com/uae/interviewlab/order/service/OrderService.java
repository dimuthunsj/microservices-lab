package com.uae.interviewlab.order.service;

import com.uae.interviewlab.order.client.InventoryClient;
import com.uae.interviewlab.order.dto.CreateOrderRequest;
import com.uae.interviewlab.order.dto.InventoryResponse;
import com.uae.interviewlab.order.dto.OrderResponse;
import com.uae.interviewlab.order.dto.OrderStatus;
import com.uae.interviewlab.order.exception.InsufficientInventoryException;
import com.uae.interviewlab.order.exception.ProductUnavailableException;
import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {
    private final InventoryClient inventoryClient;
    private final AtomicLong nextOrderId = new AtomicLong(1);
    public OrderService(InventoryClient inventoryClient) { this.inventoryClient = inventoryClient; }

    public OrderResponse createOrder(CreateOrderRequest request) {
        InventoryResponse inventory = inventoryClient.getInventory(request.productId());
        if (!inventory.available() || inventory.availableQuantity() <= 0)
            throw new ProductUnavailableException(request.productId());
        if (request.quantity() > inventory.availableQuantity())
            throw new InsufficientInventoryException(request.quantity(), inventory.availableQuantity());
        return new OrderResponse(nextOrderId.getAndIncrement(), request.productId(), request.quantity(), OrderStatus.ACCEPTED);
    }
}