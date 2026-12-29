package com.shopverse.cart.client;

import com.shopverse.cart.dto.AvailabilityResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class InventoryClient {

        private final RestClient restClient;

        public InventoryClient(
                        @Value("${inventory.service.url}") String inventoryServiceUrl) {

                SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

                factory.setConnectTimeout(3000);
                factory.setReadTimeout(5000);

                this.restClient = RestClient.builder()
                                .baseUrl(inventoryServiceUrl)
                                .requestFactory(factory)
                                .build();
        }

        public AvailabilityResponse checkAvailability(
                        Long productId,
                        int quantity) {

                if (quantity < 1 || quantity > 100) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Quantity must be between 1 and 100");
                }

                try {

                        AvailabilityResponse response = restClient.get()
                                        .uri(uriBuilder -> uriBuilder
                                                        .path("/api/inventory/product/{id}/availability")
                                                        .queryParam("quantity", quantity)
                                                        .build(productId))
                                        .retrieve()
                                        .body(AvailabilityResponse.class);

                        if (response == null
                                        || !productId.equals(response.productId())
                                        || response.requestedQuantity() != quantity
                                        || response.availableQuantity() < 0
                                        || response.available() != (response.availableQuantity() >= quantity)) {

                                throw new ResponseStatusException(
                                                HttpStatus.SERVICE_UNAVAILABLE,
                                                "Invalid inventory response");
                        }

                        return response;

                } catch (RestClientResponseException ex) {

                        if (ex.getStatusCode().value() == 404) {

                                throw new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Product not found or inactive");
                        }

                        throw new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Inventory Service is unavailable");

                } catch (RestClientException ex) {

                        throw new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Unable to communicate with Inventory Service");
                }
        }
}