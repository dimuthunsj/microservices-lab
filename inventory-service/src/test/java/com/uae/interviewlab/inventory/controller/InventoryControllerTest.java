package com.uae.interviewlab.inventory.controller;

import com.uae.interviewlab.inventory.dto.InventoryResponse;
import com.uae.interviewlab.inventory.service.InventoryService;
import com.uae.interviewlab.inventory.service.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class InventoryControllerTest {
    @Mock
    private InventoryService inventoryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new InventoryController(inventoryService))
                .setControllerAdvice(new InventoryExceptionHandler())
                .build();
    }

    @Test
    void returnsInventoryForKnownProduct() throws Exception {
        when(inventoryService.getInventory(101)).thenReturn(new InventoryResponse(101, 10, true));

        mockMvc.perform(get("/api/v1/inventory/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(101))
                .andExpect(jsonPath("$.availableQuantity").value(10))
                .andExpect(jsonPath("$.available").value(true));

        verify(inventoryService).getInventory(101);
    }

    @Test
    void returnsNotFoundWithMessageForUnknownProduct() throws Exception {
        when(inventoryService.getInventory(999)).thenThrow(new ProductNotFoundException(999));

        mockMvc.perform(get("/api/v1/inventory/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product 999 was not found in inventory"));

        verify(inventoryService).getInventory(999);
    }
}