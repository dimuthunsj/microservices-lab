package com.uae.interviewlab.order.client;

import com.uae.interviewlab.order.dto.InventoryResponse;
import com.uae.interviewlab.order.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class InventoryClientTest {
    MockRestServiceServer server;
    InventoryClient client;
    @BeforeEach void setUp() {
        RestClient.Builder builder=RestClient.builder().baseUrl("http://inventory-service");
        server=MockRestServiceServer.bindTo(builder).build();
        client=new InventoryClient(builder.build());
    }
    @Test void retrievesInventory() {
        server.expect(requestTo("http://inventory-service/api/v1/inventory/101"))
                .andRespond(withSuccess("{\"productId\":101,\"availableQuantity\":10,\"available\":true}",MediaType.APPLICATION_JSON));
        assertEquals(new InventoryResponse(101,10,true),client.getInventory(101)); server.verify();
    }
    @Test void mapsNotFound() {
        server.expect(requestTo("http://inventory-service/api/v1/inventory/999")).andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertThrows(ProductNotFoundException.class,()->client.getInventory(999)); server.verify();
    }
    @Test void mapsDownstreamServerError() {
        server.expect(requestTo("http://inventory-service/api/v1/inventory/101")).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
        assertThrows(InventoryServiceUnavailableException.class,()->client.getInventory(101)); server.verify();
    }
    @Test void mapsTimeoutOrConnectionError() {
        server.expect(requestTo("http://inventory-service/api/v1/inventory/101")).andRespond(withException(new IOException("Read timed out")));
        assertThrows(InventoryServiceUnavailableException.class,()->client.getInventory(101)); server.verify();
    }
}