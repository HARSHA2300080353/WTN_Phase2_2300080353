package com.shopverse.payment.service;

import com.shopverse.payment.client.OrderClient;
import com.shopverse.payment.client.RazorpayClient;
import com.shopverse.payment.dto.*;
import com.shopverse.payment.entity.Payment;
import com.shopverse.payment.entity.PaymentStatus;
import com.shopverse.payment.repository.PaymentRepository;
import com.shopverse.payment.security.PaymentSignatureVerifier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceUnitTest {

    @Mock
    private PaymentPersistenceService persistenceService;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentMapper mapper;

    @Mock
    private OrderClient orderClient;

    @Mock
    private RazorpayClient razorpayClient;

    @Mock
    private PaymentSignatureVerifier signatureVerifier;

    @InjectMocks
    private PaymentService paymentService;

    private AuthUser customer() {

        AuthUser user = mock(AuthUser.class);

        when(user.id()).thenReturn(1L);
        when(user.role()).thenReturn("CUSTOMER");

        return user;
    }

    @Test
    void rejectUnauthenticatedPaymentCreation() {

        CreatePaymentRequest request = mock(CreatePaymentRequest.class);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.createPayment(
                        null, "", request));

        assertEquals(403, exception.getStatusCode().value());

        verifyNoInteractions(orderClient, razorpayClient);
    }

    @Test
    void rejectInvalidPaymentAmount() {

        AuthUser user = customer();

        CreatePaymentRequest request = mock(CreatePaymentRequest.class);

        OrderInfo order = mock(OrderInfo.class);

        when(request.orderId()).thenReturn(8L);

        when(orderClient.getOrder(
                8L, 1L, "Bearer test-token"))
                .thenReturn(order);

        when(order.totalAmount()).thenReturn(BigDecimal.ZERO);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.createPayment(
                        user, "Bearer test-token", request));

        assertEquals(409, exception.getStatusCode().value());

        verify(orderClient, never()).startPayment(any());
        verifyNoInteractions(razorpayClient);
    }

    @Test
    void rejectRazorpayOrderIdMismatch() {

        AuthUser user = customer();

        VerifyPaymentRequest request = mock(VerifyPaymentRequest.class);

        Payment payment = mock(Payment.class);

        when(request.orderId()).thenReturn(8L);

        when(request.razorpayOrderId())
                .thenReturn("order_wrong");

        when(persistenceService.getOwnedPayment(8L, 1L))
                .thenReturn(payment);

        when(payment.getRazorpayOrderId())
                .thenReturn("order_correct");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.verifyPayment(user, request));

        assertEquals(409, exception.getStatusCode().value());

        verifyNoInteractions(signatureVerifier);
        verifyNoInteractions(razorpayClient);
    }

    @Test
    void rejectInvalidPaymentSignature() {

        AuthUser user = customer();

        VerifyPaymentRequest request = mock(VerifyPaymentRequest.class);

        Payment payment = mock(Payment.class);

        when(request.orderId()).thenReturn(8L);

        when(request.razorpayOrderId())
                .thenReturn("order_test_001");

        when(request.razorpayPaymentId())
                .thenReturn("pay_test_001");

        when(request.razorpaySignature())
                .thenReturn("invalid-signature");

        when(persistenceService.getOwnedPayment(8L, 1L))
                .thenReturn(payment);

        when(payment.getRazorpayOrderId())
                .thenReturn("order_test_001");

        when(signatureVerifier.verify(
                "order_test_001",
                "pay_test_001",
                "invalid-signature"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.verifyPayment(user, request));

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(razorpayClient);
    }

    @Test
    void rejectCustomerAccessToAdminPayments() {

        AuthUser user = customer();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.getAdminPayments(
                        user, null, 0, 10));

        assertEquals(403, exception.getStatusCode().value());

        verifyNoInteractions(paymentRepository);
    }

    @Test
    void returnExistingSynchronizedPayment() {

        AuthUser user = customer();

        Payment payment = mock(Payment.class);

        PaymentResponse response = mock(PaymentResponse.class);

        when(persistenceService.getOwnedPayment(8L, 1L))
                .thenReturn(payment);

        when(payment.getStatus())
                .thenReturn(PaymentStatus.SUCCESS);

        when(payment.isSignatureVerified())
                .thenReturn(true);

        when(payment.getRazorpayPaymentId())
                .thenReturn("pay_test_001");

        when(payment.isOrderSynchronized())
                .thenReturn(true);

        when(payment.isInventoryConfirmed())
                .thenReturn(true);

        when(mapper.toResponse(payment))
                .thenReturn(response);

        assertSame(
                response,
                paymentService.retrySynchronization(user, 8L));

        verifyNoInteractions(orderClient, razorpayClient);
    }

    @Test
    void rejectSynchronizationWithoutSuccessfulPayment() {

        AuthUser user = customer();

        Payment payment = mock(Payment.class);

        when(persistenceService.getOwnedPayment(8L, 1L))
                .thenReturn(payment);

        when(payment.getStatus())
                .thenReturn(PaymentStatus.PENDING);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.retrySynchronization(user, 8L));

        assertEquals(409, exception.getStatusCode().value());

        verifyNoInteractions(orderClient);
    }
}