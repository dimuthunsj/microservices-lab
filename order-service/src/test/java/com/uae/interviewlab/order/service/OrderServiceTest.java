package com.uae.interviewlab.order.service;

import com.uae.interviewlab.order.client.InventoryClient;
import com.uae.interviewlab.order.dto.*;
import com.uae.interviewlab.order.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock InventoryClient inventoryClient;
    OrderService service;
    @BeforeEach void setUp() { service = new OrderService(inventoryClient); }

    @Test void createsOrderWhenStockIsSufficient() {
        when(inventoryClient.getInventory(101)).thenReturn(new InventoryResponse(101,10,true));
        assertEquals(new OrderResponse(1,101,2,OrderStatus.ACCEPTED), service.createOrder(new CreateOrderRequest(101,2)));
        verify(inventoryClient).getInventory(101);
    }
    @Test void propagatesUnknownProduct() {
        when(inventoryClient.getInventory(999)).thenThrow(new ProductNotFoundException(999));
        assertThrows(ProductNotFoundException.class, () -> service.createOrder(new CreateOrderRequest(999,1)));
    }
    @Test void rejectsUnavailableProduct() {
        when(inventoryClient.getInventory(103)).thenReturn(new InventoryResponse(103,0,false));
        assertThrows(ProductUnavailableException.class, () -> service.createOrder(new CreateOrderRequest(103,1)));
    }
    @Test void rejectsInsufficientQuantity() {
        when(inventoryClient.getInventory(102)).thenReturn(new InventoryResponse(102,5,true));
        assertThrows(InsufficientInventoryException.class, () -> service.createOrder(new CreateOrderRequest(102,6)));
    }
    @Test void propagatesInventoryTimeoutOrConnectionFailure() {
        when(inventoryClient.getInventory(101)).thenThrow(new InventoryServiceUnavailableException());
        assertThrows(InventoryServiceUnavailableException.class, () -> service.createOrder(new CreateOrderRequest(101,1)));
    }
}