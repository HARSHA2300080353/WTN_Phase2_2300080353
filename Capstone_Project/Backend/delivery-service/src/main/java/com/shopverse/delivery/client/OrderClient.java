package com.shopverse.delivery.client;

import com.shopverse.delivery.dto.OrderInfo;
import com.shopverse.delivery.dto.OrderStatusUpdateRequest;
import com.shopverse.delivery.entity.ShipmentStatus;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class OrderClient {

        private final RestClient restClient;
        private final ResilientClientCalls resilientCalls;

        public OrderClient(
                        @Value("${order.service.url}") String orderServiceUrl,
                        ResilientClientCalls resilientCalls) {

                this.resilientCalls = resilientCalls;

                HttpClient httpClient = HttpClient.newBuilder()
                                .connectTimeout(Duration.ofSeconds(3))
                                .build();

                JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);

                factory.setReadTimeout(Duration.ofSeconds(5));

                this.restClient = RestClient.builder()
                                .baseUrl(orderServiceUrl)
                                .requestFactory(factory)
                                .build();
        }

        private OrderInfo doGetOrder(
                        Long orderId,
                        String authorization) {

                try {

                        OrderInfo order = restClient.get()
                                        .uri("/api/orders/admin/{orderId}", orderId)
                                        .header(HttpHeaders.AUTHORIZATION, authorization)
                                        .retrieve()
                                        .body(OrderInfo.class);

                        return validateResponse(order, orderId);

                } catch (RestClientResponseException e) {

                        throw translateException(e);

                } catch (RestClientException e) {

                        throw new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Unable to connect to Order Service");
                }
        }

        private OrderInfo doUpdateStatus(
                        Long orderId,
                        ShipmentStatus status,
                        String description,
                        String authorization) {

                try {

                        OrderStatusUpdateRequest request = new OrderStatusUpdateRequest(
                                        status,
                                        description);

                        OrderInfo order = restClient.patch()
                                        .uri("/api/orders/admin/{orderId}/status",
                                                        orderId)
                                        .header(HttpHeaders.AUTHORIZATION, authorization)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .body(request)
                                        .retrieve()
                                        .body(OrderInfo.class);

                        return validateResponse(order, orderId);

                } catch (RestClientResponseException e) {

                        throw translateException(e);

                } catch (RestClientException e) {

                        throw new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Unable to synchronize order status");
                }
        }

        private OrderInfo validateResponse(
                        OrderInfo order,
                        Long orderId) {

                if (order == null
                                || !orderId.equals(order.id())
                                || order.userId() == null
                                || order.userId() <= 0
                                || order.orderNumber() == null
                                || order.orderNumber().isBlank()
                                || order.status() == null
                                || order.paymentStatus() == null
                                || order.inventoryConfirmed() == null) {

                        throw new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Invalid response from Order Service");
                }

                return order;
        }

        public OrderInfo getOrder(
                        Long orderId,
                        String authorization) {

                return resilientCalls.execute(
                                "deliveryGetOrder",
                                () -> doGetOrder(orderId, authorization));
        }

        public OrderInfo updateStatus(
                        Long orderId,
                        ShipmentStatus status,
                        String description,
                        String authorization) {

                return resilientCalls.execute(
                                "deliveryUpdateOrderStatus",
                                () -> doUpdateStatus(
                                                orderId,
                                                status,
                                                description,
                                                authorization));
        }

        private ResponseStatusException translateException(
                        RestClientResponseException e) {

                int status = e.getStatusCode().value();

                return switch (status) {

                        case 401 -> new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid or expired administrator token");

                        case 403 -> new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "Order Service denied access");

                        case 404 -> new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Order not found");

                        case 400, 409, 422 -> new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Order Service rejected the status update");

                        default -> new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Order Service unavailable");
                };
        }
}