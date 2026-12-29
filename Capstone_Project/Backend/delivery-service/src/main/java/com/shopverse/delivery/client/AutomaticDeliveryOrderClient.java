package com.shopverse.delivery.client;

import com.shopverse.delivery.dto.AutomaticOrderInfo;
import com.shopverse.delivery.dto.OrderStatusUpdateRequest;
import com.shopverse.delivery.entity.ShipmentStatus;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
@ConditionalOnProperty(name = "shopverse.delivery.automation.enabled", havingValue = "true")
public class AutomaticDeliveryOrderClient {

    private final RestClient restClient;

    public AutomaticDeliveryOrderClient(

            @Value("${order.service.url}") String orderServiceUrl,

            @Value("${SHOPVERSE_DELIVERY_INTERNAL_KEY:}") String deliveryKey) {

        if (deliveryKey == null
                || deliveryKey.length() < 32) {

            throw new IllegalStateException(
                    "Delivery automation requires a valid internal service key");
        }

        HttpClient httpClient = HttpClient.newBuilder()

                .connectTimeout(Duration.ofSeconds(3))

                .build();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()

                .baseUrl(orderServiceUrl)

                .requestFactory(factory)

                .defaultHeader(
                        "X-Delivery-Service-Key",
                        deliveryKey)

                .build();
    }

    public List<AutomaticOrderInfo> getEligibleOrders(
            long afterId,
            LocalDateTime confirmedFrom) {

        List<AutomaticOrderInfo> orders = restClient.get()

                .uri(builder -> builder

                        .path(
                                "/internal/delivery/orders/eligible")

                        .queryParam("afterId", afterId)

                        .queryParam("size", 50)

                        .queryParam(
                                "confirmedFrom",
                                confirmedFrom.toString())

                        .build())

                .retrieve()

                .body(
                        new ParameterizedTypeReference<List<AutomaticOrderInfo>>() {
                        });

        if (orders == null) {

            throw new IllegalStateException(
                    "Invalid eligible orders response");
        }

        return orders;
    }

    public AutomaticOrderInfo getOrder(Long orderId) {

        return validateOrder(

                restClient.get()

                        .uri(
                                "/internal/delivery/orders/{orderId}",
                                orderId)

                        .retrieve()

                        .body(AutomaticOrderInfo.class),

                orderId);
    }

    public AutomaticOrderInfo updateStatus(

            Long orderId,

            ShipmentStatus status,

            String description) {

        OrderStatusUpdateRequest request = new OrderStatusUpdateRequest(
                status,
                description);

        return validateOrder(

                restClient.patch()

                        .uri(
                                "/internal/delivery/orders/{orderId}/status",
                                orderId)

                        .contentType(MediaType.APPLICATION_JSON)

                        .body(request)

                        .retrieve()

                        .body(AutomaticOrderInfo.class),

                orderId);
    }

    private AutomaticOrderInfo validateOrder(

            AutomaticOrderInfo order,

            Long orderId) {

        if (order == null
                || !orderId.equals(order.id())
                || order.userId() == null
                || order.orderNumber() == null
                || order.status() == null
                || !"PAID".equals(order.paymentStatus())
                || !Boolean.TRUE.equals(
                        order.inventoryConfirmed())) {

            throw new IllegalStateException(
                    "Invalid or ineligible order response");
        }

        return order;
    }
}