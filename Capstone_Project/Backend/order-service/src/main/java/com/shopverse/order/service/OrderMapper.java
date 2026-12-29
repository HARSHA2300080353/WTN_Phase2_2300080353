package com.shopverse.order.service;

import com.shopverse.order.dto.*;
import com.shopverse.order.entity.*;
import com.shopverse.order.repository.*;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    private final OrderItemRepository itemRepository;
    private final OrderAddressRepository addressRepository;
    private final OrderStatusHistoryRepository historyRepository;

    public OrderMapper(
            OrderItemRepository itemRepository,
            OrderAddressRepository addressRepository,
            OrderStatusHistoryRepository historyRepository) {

        this.itemRepository = itemRepository;
        this.addressRepository = addressRepository;
        this.historyRepository = historyRepository;
    }

    public OrderResponse toResponse(Order order) {

        List<OrderItemResponse> items = itemRepository
                .findAllByOrder_IdOrderByIdAsc(order.getId())
                .stream()
                .map(this::toItemResponse)
                .toList();

        OrderAddressResponse address = addressRepository.findByOrder_Id(order.getId())
                .map(this::toAddressResponse)
                .orElse(null);

        List<OrderStatusHistoryResponse> history = historyRepository
                .findAllByOrder_IdOrderByChangedAtAscIdAsc(
                        order.getId())
                .stream()
                .map(this::toHistoryResponse)
                .toList();

        int totalQuantity = items.stream()
                .mapToInt(OrderItemResponse::quantity)
                .sum();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getUserId(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                items,
                address,
                items.size(),
                totalQuantity,
                order.getSubtotal(),
                order.getShippingCharge(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getPaymentReference(),
                order.getCancellationReason(),
                order.isInventoryReserved(),
                order.isInventoryConfirmed(),
                history,
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getConfirmedAt(),
                order.getCancelledAt());
    }

    public OrderSummaryResponse toSummary(Order order) {

        List<OrderItem> items = itemRepository
                .findAllByOrder_IdOrderByIdAsc(order.getId());

        int totalQuantity = items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();

        return new OrderSummaryResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getUserId(),
                order.getCustomerName(),
                items.size(),
                totalQuantity,
                order.getTotalAmount(),
                order.getCurrency(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt());
    }

    private OrderItemResponse toItemResponse(OrderItem item) {

        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getSku(),
                item.getProductName(),
                item.getBrand(),
                item.getImageUrl(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal());
    }

    private OrderAddressResponse toAddressResponse(
            OrderAddress address) {

        return new OrderAddressResponse(
                address.getId(),
                address.getSourceAddressId(),
                address.getFullName(),
                address.getPhone(),
                address.getAddressLine(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getAddressType());
    }

    private OrderStatusHistoryResponse toHistoryResponse(
            OrderStatusHistory history) {

        return new OrderStatusHistoryResponse(
                history.getId(),
                history.getPreviousStatus(),
                history.getStatus(),
                history.getDescription(),
                history.getChangedBy(),
                history.getChangedAt());
    }
}