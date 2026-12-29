package com.shopverse.payment.service;

import com.shopverse.payment.client.OrderClient;
import com.shopverse.payment.client.RazorpayClient;
import com.shopverse.payment.dto.*;
import com.shopverse.payment.entity.Payment;
import com.shopverse.payment.entity.PaymentStatus;
import com.shopverse.payment.repository.PaymentRepository;
import com.shopverse.payment.security.PaymentSignatureVerifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentPersistenceService persistenceService;

    private final PaymentRepository paymentRepository;

    private final PaymentMapper mapper;

    private final OrderClient orderClient;

    private final RazorpayClient razorpayClient;

    private final PaymentSignatureVerifier signatureVerifier;

    public PaymentService(
            PaymentPersistenceService persistenceService,
            PaymentRepository paymentRepository,
            PaymentMapper mapper,
            OrderClient orderClient,
            RazorpayClient razorpayClient,
            PaymentSignatureVerifier signatureVerifier) {

        this.persistenceService = persistenceService;
        this.paymentRepository = paymentRepository;
        this.mapper = mapper;
        this.orderClient = orderClient;
        this.razorpayClient = razorpayClient;
        this.signatureVerifier = signatureVerifier;
    }

    public PaymentCheckoutResponse createPayment(
            AuthUser user,
            String authorization,
            CreatePaymentRequest request) {

        requireCustomer(user);

        OrderInfo order = orderClient.getOrder(
                request.orderId(),
                user.id(),
                authorization);

        validateOrder(order);

        orderClient.startPayment(order);

        Payment payment = persistenceService.preparePayment(order);

        boolean createProviderOrder = persistenceService.beginProviderCreation(
                order.id(),
                user.id());

        if (createProviderOrder) {

            RazorpayOrderResponse providerOrder = razorpayClient.createOrder(
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getPaymentNumber());

            payment = persistenceService.attachProviderOrder(
                    order.id(),
                    user.id(),
                    providerOrder);

            log.info(
                    "Razorpay checkout created for order {}",
                    order.id());

        } else {

            payment = persistenceService.getOwnedPayment(
                    order.id(),
                    user.id());

            RazorpayOrderResponse providerOrder = razorpayClient.getOrder(
                    payment.getRazorpayOrderId());

            validateProviderOrderDetails(
                    payment,
                    providerOrder);

            if ("paid".equals(providerOrder.status())) {

                throw conflict(
                        "Provider order is already paid. "
                                + "Payment verification required");
            }
        }

        return mapper.toCheckoutResponse(
                payment,
                order,
                razorpayClient.getKeyId());
    }

    public PaymentResponse verifyPayment(
            AuthUser user,
            VerifyPaymentRequest request) {

        requireCustomer(user);

        Payment payment = persistenceService.getOwnedPayment(
                request.orderId(),
                user.id());

        if (payment.getRazorpayOrderId() == null

                || !payment.getRazorpayOrderId()
                        .equals(request.razorpayOrderId())) {

            throw conflict("Razorpay order ID mismatch");
        }

        boolean validSignature = signatureVerifier.verify(

                payment.getRazorpayOrderId(),

                request.razorpayPaymentId(),

                request.razorpaySignature());

        if (!validSignature) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payment signature");
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {

            if (!request.razorpayPaymentId()
                    .equals(payment.getRazorpayPaymentId())) {

                throw conflict(
                        "Order already has another payment");
            }

            return synchronizePayment(payment);
        }

        if (payment.getStatus() != PaymentStatus.PENDING
                && payment.getStatus() != PaymentStatus.AUTHORIZED) {

            throw conflict(
                    "Payment cannot be verified in current state");
        }

        RazorpayPaymentResponse providerPayment = razorpayClient.getPayment(
                request.razorpayPaymentId());

        validateCapturedPayment(
                payment,
                request.razorpayPaymentId(),
                providerPayment);

        RazorpayOrderResponse providerOrder = razorpayClient.getOrder(
                payment.getRazorpayOrderId());

        validatePaidProviderOrder(
                payment,
                providerOrder);

        Payment capturedPayment = persistenceService.recordCapturedPayment(
                payment.getOrderId(),
                user.id(),
                providerPayment);

        log.info(
                "Payment verified for order {}",
                payment.getOrderId());

        return synchronizePayment(capturedPayment);
    }

    public PaymentResponse reportFailure(
            AuthUser user,
            PaymentFailureRequest request) {

        requireCustomer(user);

        return persistenceService.recordCheckoutFailure(
                request.orderId(),
                user.id());
    }

    public PaymentResponse getPayment(
            AuthUser user,
            Long orderId) {

        requireCustomer(user);

        return persistenceService.getPaymentResponse(
                orderId,
                user.id());
    }

    public List<PaymentTransactionResponse> getTransactions(
            AuthUser user,
            Long orderId) {

        requireCustomer(user);

        return persistenceService.getTransactions(
                orderId,
                user.id());
    }

    public PageResponse<PaymentResponse> getMyPayments(
            AuthUser user,
            int page,
            int size) {

        requireCustomer(user);

        Pageable pageable = createPageable(page, size);

        Page<PaymentResponse> result = paymentRepository.findByUserId(
                user.id(),
                pageable)
                .map(mapper::toResponse);

        return PageResponse.from(result);
    }

    public PaymentResponse retrySynchronization(
            AuthUser user,
            Long orderId) {

        requireCustomer(user);

        Payment payment = persistenceService.getOwnedPayment(
                orderId,
                user.id());

        validateSuccessfulPayment(payment);

        return synchronizePayment(payment);
    }

    public PageResponse<PaymentResponse> getAdminPayments(
            AuthUser admin,
            PaymentStatus status,
            int page,
            int size) {

        requireAdmin(admin);

        Pageable pageable = createPageable(page, size);

        Page<Payment> payments = status == null

                ? paymentRepository.findAll(pageable)

                : paymentRepository.findByStatus(
                        status,
                        pageable);

        return PageResponse.from(
                payments.map(mapper::toResponse));
    }

    public PaymentResponse getAdminPayment(
            AuthUser admin,
            Long orderId) {

        requireAdmin(admin);

        return mapper.toResponse(
                findPayment(orderId));
    }

    public List<PaymentTransactionResponse> getAdminTransactions(
            AuthUser admin,
            Long orderId) {

        requireAdmin(admin);

        Payment payment = findPayment(orderId);

        return persistenceService.getTransactions(
                orderId,
                payment.getUserId());
    }

    public PaymentResponse retryAdminSynchronization(
            AuthUser admin,
            Long orderId) {

        requireAdmin(admin);

        Payment payment = findPayment(orderId);

        validateSuccessfulPayment(payment);

        return synchronizePayment(payment);
    }

    private PaymentResponse synchronizePayment(
            Payment payment) {

        validateSuccessfulPayment(payment);

        if (payment.isOrderSynchronized()
                && payment.isInventoryConfirmed()) {

            return mapper.toResponse(payment);
        }

        PaymentUpdateRequest updateRequest = new PaymentUpdateRequest(

                "PAID",

                payment.getRazorpayPaymentId(),

                payment.getAmount(),

                payment.getCurrency());

        OrderSyncResponse order;

        try {

            order = orderClient.confirmPayment(
                    payment.getOrderId(),
                    updateRequest);

        } catch (ResponseStatusException ex) {

            log.warn(
                    "Payment captured but order synchronization "
                            + "is pending for order {}",
                    payment.getOrderId());

            return mapper.toResponse(payment);
        }

        if (!payment.getUserId().equals(order.userId())) {

            log.error(
                    "Order synchronization ownership mismatch "
                            + "for order {}",
                    payment.getOrderId());

            return mapper.toResponse(payment);
        }

        Payment synchronizedPayment = persistenceService.markSynchronized(
                payment.getOrderId(),
                payment.getUserId(),
                payment.getRazorpayPaymentId());

        log.info(
                "Payment and order synchronization completed "
                        + "for order {}",
                payment.getOrderId());

        return mapper.toResponse(synchronizedPayment);
    }

    private void validateOrder(OrderInfo order) {

        if (order.totalAmount() == null
                || order.totalAmount().signum() <= 0
                || !"INR".equals(order.currency())) {

            throw conflict("Invalid order payment amount");
        }

        if (!"PENDING".equals(order.paymentStatus())
                || !order.inventoryReserved()
                || order.inventoryConfirmed()) {

            throw conflict(
                    "Order is not eligible for payment");
        }

        if (!"PENDING_PAYMENT".equals(order.status())

                && !"PAYMENT_IN_PROGRESS"
                        .equals(order.status())) {

            throw conflict(
                    "Payment cannot be initiated for this order");
        }
    }

    private void validateCapturedPayment(
            Payment payment,
            String requestedPaymentId,
            RazorpayPaymentResponse providerPayment) {

        long amountInPaise = payment.getAmount()
                .movePointRight(2)
                .longValueExact();

        if (providerPayment == null

                || !requestedPaymentId.equals(
                        providerPayment.id())

                || !payment.getRazorpayOrderId()
                        .equals(providerPayment.orderId())

                || !Objects.equals(
                        providerPayment.amount(),
                        amountInPaise)

                || !payment.getCurrency()
                        .equals(providerPayment.currency())) {

            throw conflict("Payment details mismatch");
        }

        if (!"captured".equals(providerPayment.status())

                || !Boolean.TRUE.equals(
                        providerPayment.captured())) {

            throw conflict(
                    "Payment is not captured. "
                            + "Verify again after confirmation");
        }
    }

    private void validateProviderOrderDetails(
            Payment payment,
            RazorpayOrderResponse providerOrder) {

        long amountInPaise = payment.getAmount()
                .movePointRight(2)
                .longValueExact();

        if (providerOrder == null

                || !payment.getRazorpayOrderId()
                        .equals(providerOrder.id())

                || !Objects.equals(
                        providerOrder.amount(),
                        amountInPaise)

                || !payment.getCurrency()
                        .equals(providerOrder.currency())

                || !payment.getPaymentNumber()
                        .equals(providerOrder.receipt())) {

            throw conflict("Provider order details mismatch");
        }
    }

    private void validatePaidProviderOrder(
            Payment payment,
            RazorpayOrderResponse providerOrder) {

        validateProviderOrderDetails(
                payment,
                providerOrder);

        long amountInPaise = payment.getAmount()
                .movePointRight(2)
                .longValueExact();

        if (!"paid".equals(providerOrder.status())

                || !Objects.equals(
                        providerOrder.amountPaid(),
                        amountInPaise)

                || !Objects.equals(
                        providerOrder.amountDue(),
                        0L)) {

            throw conflict(
                    "Provider order is not fully paid");
        }
    }

    private void validateSuccessfulPayment(
            Payment payment) {

        if (payment.getStatus() != PaymentStatus.SUCCESS
                || !payment.isSignatureVerified()
                || payment.getRazorpayPaymentId() == null) {

            throw conflict(
                    "Successful verified payment required");
        }
    }

    private Payment findPayment(Long orderId) {

        return paymentRepository.findByOrderId(orderId)

                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));
    }

    private Pageable createPageable(
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination values");
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"));
    }

    private void requireCustomer(AuthUser user) {

        if (user == null
                || user.id() == null
                || !"CUSTOMER".equals(user.role())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer access required");
        }
    }

    private void requireAdmin(AuthUser user) {

        if (user == null
                || user.id() == null
                || !"ADMIN".equals(user.role())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator access required");
        }
    }

    private ResponseStatusException conflict(String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message);
    }
}