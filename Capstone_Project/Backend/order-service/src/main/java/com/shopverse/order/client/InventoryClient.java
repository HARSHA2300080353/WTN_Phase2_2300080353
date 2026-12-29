package com.shopverse.order.client;

import com.shopverse.order.dto.StockReservationRequest;
import com.shopverse.order.dto.StockReservationResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class InventoryClient {

        private final RestClient restClient;
        private final ResilientClientCalls resilientCalls;

        public InventoryClient(
                        @Value("${inventory.service.url}") String baseUrl,
                        @Value("${internal.service.key}") String serviceKey,
                        ResilientClientCalls resilientCalls) {

                this.resilientCalls = resilientCalls;

                HttpClient httpClient = HttpClient.newBuilder()
                                .connectTimeout(Duration.ofSeconds(3))
                                .build();

                JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);

                factory.setReadTimeout(Duration.ofSeconds(5));

                this.restClient = RestClient.builder()
                                .baseUrl(baseUrl)
                                .requestFactory(factory)
                                .defaultHeader(
                                                "X-Internal-Service-Key",
                                                serviceKey)
                                .build();
        }

        private StockReservationResponse doReserveStock(
                        Long orderId,
                        Long productId,
                        int quantity) {

                try {

                        StockReservationResponse response = restClient.post()
                                        .uri("/api/inventory/reservations")
                                        .body(new StockReservationRequest(
                                                        orderId,
                                                        productId,
                                                        quantity))
                                        .retrieve()
                                        .body(StockReservationResponse.class);

                        return validateResponse(
                                        response,
                                        orderId,
                                        productId,
                                        "RESERVED");

                } catch (RestClientResponseException ex) {

                        throw mapException(ex);

                } catch (ResponseStatusException ex) {

                        throw ex;

                } catch (Exception ex) {

                        throw unavailable();
                }
        }

        public StockReservationResponse reserveStock(
                        Long orderId,
                        Long productId,
                        int quantity) {

                return resilientCalls.execute(
                                "inventoryReserveStock",
                                () -> doReserveStock(orderId, productId, quantity));
        }

        public StockReservationResponse confirmReservation(
                        Long orderId,
                        Long productId) {

                return updateReservation(
                                orderId,
                                productId,
                                "confirm",
                                "CONFIRMED");
        }

        public StockReservationResponse releaseReservation(
                        Long orderId,
                        Long productId) {

                return updateReservation(
                                orderId,
                                productId,
                                "release",
                                "RELEASED");
        }

        private StockReservationResponse doUpdateReservation(
                        Long orderId,
                        Long productId,
                        String action,
                        String expectedStatus) {

                try {

                        StockReservationResponse response = restClient.patch()
                                        .uri(
                                                        "/api/inventory/reservations/"
                                                                        + "{orderId}/product/{productId}/"
                                                                        + action,
                                                        orderId,
                                                        productId)
                                        .retrieve()
                                        .body(StockReservationResponse.class);

                        return validateResponse(
                                        response,
                                        orderId,
                                        productId,
                                        expectedStatus);

                } catch (RestClientResponseException ex) {

                        throw mapException(ex);

                } catch (ResponseStatusException ex) {

                        throw ex;

                } catch (Exception ex) {

                        throw unavailable();
                }
        }

        private StockReservationResponse updateReservation(
                        Long orderId,
                        Long productId,
                        String action,
                        String expectedStatus) {

                return resilientCalls.execute(
                                "inventoryReservation-" + action,
                                () -> doUpdateReservation(
                                                orderId,
                                                productId,
                                                action,
                                                expectedStatus));
        }

        private StockReservationResponse doGetReservation(
                        Long orderId,
                        Long productId) {

                try {

                        StockReservationResponse response = restClient.get()
                                        .uri(
                                                        "/api/inventory/reservations/"
                                                                        + "{orderId}/product/{productId}",
                                                        orderId,
                                                        productId)
                                        .retrieve()
                                        .body(StockReservationResponse.class);

                        return validateResponse(
                                        response,
                                        orderId,
                                        productId,
                                        null);

                } catch (RestClientResponseException ex) {

                        throw mapException(ex);

                } catch (ResponseStatusException ex) {

                        throw ex;

                } catch (Exception ex) {

                        throw unavailable();
                }
        }

        public StockReservationResponse getReservation(
                        Long orderId,
                        Long productId) {

                return resilientCalls.execute(
                                "inventoryGetReservation",
                                () -> doGetReservation(orderId, productId));
        }

        private StockReservationResponse validateResponse(
                        StockReservationResponse response,
                        Long orderId,
                        Long productId,
                        String expectedStatus) {

                if (response == null
                                || !orderId.equals(response.orderId())
                                || !productId.equals(response.productId())
                                || (expectedStatus != null
                                                && !expectedStatus.equals(response.status()))) {

                        throw new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Invalid inventory reservation response");
                }

                return response;
        }

        private ResponseStatusException mapException(
                        RestClientResponseException ex) {

                int status = ex.getStatusCode().value();

                if (status == 404) {

                        return new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Product or reservation not found");
                }

                if (status == 409) {

                        return new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Insufficient stock or reservation conflict");
                }

                return unavailable();
        }

        private ResponseStatusException unavailable() {

                return new ResponseStatusException(
                                HttpStatus.SERVICE_UNAVAILABLE,
                                "Inventory Service unavailable");
        }
}