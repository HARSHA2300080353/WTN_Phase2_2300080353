package com.shopverse.order.dto;

import com.shopverse.order.entity.Order;
import com.shopverse.order.entity.OrderStatus;
import com.shopverse.order.entity.PaymentStatus;

import java.time.LocalDateTime;

public record DeliveryOrderResponse(

        Long id,

        String orderNumber,

        Long userId,

        OrderStatus status,

        PaymentStatus paymentStatus,

        boolean inventoryConfirmed,

        LocalDateTime confirmedAt

) {

    public static DeliveryOrderResponse from(Order order) {

        return new DeliveryOrderResponse(

                order.getId(),

                order.getOrderNumber(),

                order.getUserId(),

                order.getStatus(),

                order.getPaymentStatus(),

                order.isInventoryConfirmed(),

                order.getConfirmedAt());
    }

    public static DeliveryOrderResponse from(
            OrderResponse order) {

        return new DeliveryOrderResponse(

                order.id(),

                order.orderNumber(),

                order.userId(),

                order.status(),

                order.paymentStatus(),

                order.inventoryConfirmed(),

                order.confirmedAt());
    }
}