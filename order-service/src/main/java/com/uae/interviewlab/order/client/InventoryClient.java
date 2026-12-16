package com.uae.interviewlab.order.client;

import com.uae.interviewlab.order.dto.InventoryResponse;
import com.uae.interviewlab.order.exception.InventoryServiceUnavailableException;
import com.uae.interviewlab.order.exception.ProductNotFoundException;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class InventoryClient {
    private final RestClient restClient;
    public InventoryClient(RestClient inventoryRestClient) { this.restClient = inventoryRestClient; }

    public InventoryResponse getInventory(int productId) {
        try {
            InventoryResponse response = restClient.get().uri("/api/v1/inventory/{productId}", productId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, result) -> {
                        if (result.getStatusCode().value() == 404) throw new ProductNotFoundException(productId);
                        throw new InventoryServiceUnavailableException();
                    }).body(InventoryResponse.class);
            if (response == null) throw new InventoryServiceUnavailableException();
            return response;
        } catch (ProductNotFoundException | InventoryServiceUnavailableException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new InventoryServiceUnavailableException(exception);
        }
    }
}