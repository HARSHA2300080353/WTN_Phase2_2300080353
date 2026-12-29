package com.shopverse.payment.client;

import com.shopverse.payment.dto.OrderInfo;
import com.shopverse.payment.dto.OrderSyncResponse;
import com.shopverse.payment.dto.PaymentUpdateRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;

@Component
public class OrderClient {

        private final RestClient restClient;

        private final ResilientClientCalls resilientCalls;

        private final String internalServiceKey;

        public OrderClient(
                        @Value("${order.service.url}") String baseUrl,
                        @Value("${internal.service.key}") String internalServiceKey,
                        ResilientClientCalls resilientCalls) {

                this.resilientCalls = resilientCalls;

                this.internalServiceKey = internalServiceKey;

                HttpClient httpClient = HttpClient.newBuilder()

                                .connectTimeout(Duration.ofSeconds(3))
                                .build();

                JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);

                factory.setReadTimeout(Duration.ofSeconds(10));

                this.restClient = RestClient.builder()

                                .baseUrl(baseUrl)
                                .requestFactory(factory)
                                .build();
        }

        private OrderInfo doGetOrder(
                        Long orderId,
                        Long userId,
                        String authorization) {

                try {

                        OrderInfo order = restClient.get()

                                        .uri("/api/orders/{orderId}", orderId)

                                        .header(
                                                        HttpHeaders.AUTHORIZATION,
                                                        authorization)

                                        .retrieve()
                                        .body(OrderInfo.class);

                        if (order == null
                                        || !orderId.equals(order.id())
                                        || !userId.equals(order.userId())
                                        || order.totalAmount() == null
                                        || order.currency() == null) {

                                throw unavailable();
                        }

                        return order;

                } catch (RestClientResponseException ex) {

                        throw mapException(ex);

                } catch (RestClientException ex) {

                        throw unavailable();
                }
        }

        private OrderSyncResponse doStartPayment(OrderInfo order) {

                try {

                        OrderSyncResponse response = restClient.patch()

                                        .uri(
                                                        "/api/orders/internal/{orderId}/payment-start",
                                                        order.id())

                                        .header(
                                                        "X-Internal-Service-Key",
                                                        internalServiceKey)

                                        .body(Map.of(

                                                        "userId", order.userId(),

                                                        "amount", order.totalAmount(),

                                                        "currency", order.currency()))

                                        .retrieve()
                                        .body(OrderSyncResponse.class);

                        if (response == null
                                        || !order.id().equals(response.id())
                                        || !order.userId().equals(response.userId())
                                        || response.totalAmount() == null

                                        || order.totalAmount().compareTo(
                                                        response.totalAmount()) != 0

                                        || !order.currency()
                                                        .equals(response.currency())

                                        || !"PAYMENT_IN_PROGRESS"
                                                        .equals(response.status())

                                        || !"PENDING"
                                                        .equals(response.paymentStatus())

                                        || !response.inventoryReserved()

                                        || response.inventoryConfirmed()) {

                                throw unavailable();
                        }

                        return response;

                } catch (RestClientResponseException ex) {

                        throw mapException(ex);

                } catch (RestClientException ex) {

                        throw unavailable();
                }
        }

        private OrderSyncResponse doConfirmPayment(
                        Long orderId,
                        PaymentUpdateRequest request) {

                try {

                        OrderSyncResponse response = restClient.patch()

                                        .uri(
                                                        "/api/orders/internal/{orderId}/payment",
                                                        orderId)

                                        .header(
                                                        "X-Internal-Service-Key",
                                                        internalServiceKey)

                                        .body(request)

                                        .retrieve()
                                        .body(OrderSyncResponse.class);

                        if (response == null
                                        || !orderId.equals(response.id())
                                        || response.totalAmount() == null

                                        || request.amount().compareTo(
                                                        response.totalAmount()) != 0

                                        || !request.currency()
                                                        .equals(response.currency())

                                        || !"PAID".equals(response.paymentStatus())

                                        || !Objects.equals(
                                                        request.paymentReference(),
                                                        response.paymentReference())

                                        || !response.inventoryConfirmed()

                                        || response.inventoryReserved()) {

                                throw unavailable();
                        }

                        return response;

                } catch (RestClientResponseException ex) {

                        throw mapException(ex);

                } catch (RestClientException ex) {

                        throw unavailable();
                }
        }

        private ResponseStatusException mapException(
                        RestClientResponseException ex) {

                int status = ex.getStatusCode().value();

                if (status == 404) {

                        return new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Order not found");
                }

                if (status == 409 || status == 400) {

                        return new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Order state or payment details conflict");
                }

                if (status == 401 || status == 403) {

                        return new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "Order Service rejected authorization");
                }

                return unavailable();
        }

        public OrderInfo getOrder(
                        Long orderId,
                        Long userId,
                        String authorization) {

                return resilientCalls.execute(
                                "paymentGetOrder",
                                () -> doGetOrder(orderId, userId, authorization));
        }

        public OrderSyncResponse startPayment(OrderInfo order) {

                return resilientCalls.execute(
                                "paymentStart",
                                () -> doStartPayment(order));
        }

        public OrderSyncResponse confirmPayment(
                        Long orderId,
                        PaymentUpdateRequest request) {

                return resilientCalls.execute(
                                "paymentConfirm",
                                () -> doConfirmPayment(orderId, request));
        }

        private ResponseStatusException unavailable() {

                return new ResponseStatusException(
                                HttpStatus.SERVICE_UNAVAILABLE,
                                "Order Service unavailable or invalid response");
        }
}