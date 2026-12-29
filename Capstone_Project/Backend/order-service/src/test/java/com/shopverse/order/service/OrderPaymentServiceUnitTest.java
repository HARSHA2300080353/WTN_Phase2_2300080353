package com.shopverse.order.service;

import com.shopverse.order.client.InventoryClient;
import com.shopverse.order.dto.InternalPaymentStartRequest;
import com.shopverse.order.dto.OrderResponse;
import com.shopverse.order.dto.PaymentUpdateRequest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class OrderPaymentServiceUnitTest {

    @Mock
    private OrderPersistenceService persistenceService;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private OrderPaymentService orderPaymentService;

    @Test
    void startPaymentSuccessfully() {

        InternalPaymentStartRequest request = mock(InternalPaymentStartRequest.class);

        OrderResponse order = mock(OrderResponse.class);

        when(persistenceService.beginPayment(8L, request))
                .thenReturn(order);

        assertSame(
                order,
                orderPaymentService.startPayment(8L, request));

        verifyNoInteractions(inventoryClient);
    }

    @Test
    void confirmPaymentForThreeProducts() {

        PaymentUpdateRequest request = mock(PaymentUpdateRequest.class);

        OrderResponse pendingOrder = mock(OrderResponse.class);
        OrderResponse confirmedOrder = mock(OrderResponse.class);

        when(persistenceService.markPaymentCaptured(8L, request))
                .thenReturn(pendingOrder);

        when(pendingOrder.inventoryConfirmed())
                .thenReturn(false);

        when(persistenceService.getPaymentProductIds(8L))
                .thenReturn(List.of(1L, 2L, 3L));

        when(request.paymentReference())
                .thenReturn("pay_test_001");

        when(persistenceService.finishPaymentConfirmation(
                8L, "pay_test_001"))
                .thenReturn(confirmedOrder);

        assertSame(
                confirmedOrder,
                orderPaymentService.confirmPayment(8L, request));

        verify(inventoryClient).confirmReservation(8L, 1L);
        verify(inventoryClient).confirmReservation(8L, 2L);
        verify(inventoryClient).confirmReservation(8L, 3L);

        verify(persistenceService).finishPaymentConfirmation(
                8L, "pay_test_001");
    }

    @Test
    void preventDuplicateInventoryConfirmation() {

        PaymentUpdateRequest request = mock(PaymentUpdateRequest.class);

        OrderResponse order = mock(OrderResponse.class);

        when(persistenceService.markPaymentCaptured(8L, request))
                .thenReturn(order);

        when(order.inventoryConfirmed())
                .thenReturn(true);

        assertSame(
                order,
                orderPaymentService.confirmPayment(8L, request));

        verifyNoInteractions(inventoryClient);

        verify(persistenceService, never())
                .getPaymentProductIds(anyLong());
    }

    @Test
    void rejectMissingOrderItems() {

        PaymentUpdateRequest request = mock(PaymentUpdateRequest.class);

        OrderResponse order = mock(OrderResponse.class);

        when(persistenceService.markPaymentCaptured(8L, request))
                .thenReturn(order);

        when(persistenceService.getPaymentProductIds(8L))
                .thenReturn(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderPaymentService.confirmPayment(8L, request));

        assertEquals(503, exception.getStatusCode().value());

        verifyNoInteractions(inventoryClient);
    }

    @Test
    void handleInventoryServiceFailure() {

        PaymentUpdateRequest request = mock(PaymentUpdateRequest.class);

        OrderResponse order = mock(OrderResponse.class);

        when(persistenceService.markPaymentCaptured(8L, request))
                .thenReturn(order);

        when(persistenceService.getPaymentProductIds(8L))
                .thenReturn(List.of(1L));

        doThrow(new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE))
                .when(inventoryClient)
                .confirmReservation(8L, 1L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderPaymentService.confirmPayment(8L, request));

        assertEquals(503, exception.getStatusCode().value());

        verify(persistenceService, never())
                .finishPaymentConfirmation(anyLong(), anyString());
    }
}