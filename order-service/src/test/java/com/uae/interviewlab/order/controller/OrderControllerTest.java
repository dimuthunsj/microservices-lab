package com.uae.interviewlab.order.controller;

import com.uae.interviewlab.order.dto.*;
import com.uae.interviewlab.order.exception.*;
import com.uae.interviewlab.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@Import(OrderExceptionHandler.class)
class OrderControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean OrderService orderService;
    @Test void returnsCreatedOrder() throws Exception {
        when(orderService.createOrder(any())).thenReturn(new OrderResponse(1,101,2,OrderStatus.ACCEPTED));
        mvc.perform(post("/api/v1/orders").contentType("application/json").content("{\"productId\":101,\"quantity\":2}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }
    @Test void validatesPositiveProductAndQuantity() throws Exception {
        mvc.perform(post("/api/v1/orders").contentType("application/json").content("{\"productId\":0,\"quantity\":0}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
    }
    @Test void rejectsNonPositiveQuantity() throws Exception {
        mvc.perform(post("/api/v1/orders").contentType("application/json").content("{\"productId\":101,\"quantity\":0}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("quantity must be a positive integer"));
    }    @Test void returns404ForUnknownProduct() throws Exception {
        when(orderService.createOrder(any())).thenThrow(new ProductNotFoundException(999));
        mvc.perform(post("/api/v1/orders").contentType("application/json").content("{\"productId\":999,\"quantity\":1}"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.message").value("Product 999 was not found in inventory"));
    }
    @Test void returns409ForInsufficientStock() throws Exception {
        when(orderService.createOrder(any())).thenThrow(new InsufficientInventoryException(6,5));
        mvc.perform(post("/api/v1/orders").contentType("application/json").content("{\"productId\":102,\"quantity\":6}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").exists());
    }
    @Test void returns503ForInventoryFailure() throws Exception {
        when(orderService.createOrder(any())).thenThrow(new InventoryServiceUnavailableException());
        mvc.perform(post("/api/v1/orders").contentType("application/json").content("{\"productId\":101,\"quantity\":1}"))
                .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.message").exists());
    }
}