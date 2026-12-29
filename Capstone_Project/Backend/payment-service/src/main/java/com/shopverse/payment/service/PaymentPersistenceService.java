package com.shopverse.payment.service;

import com.shopverse.payment.dto.*;
import com.shopverse.payment.entity.*;
import com.shopverse.payment.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.Objects;

@Service
@Transactional
public class PaymentPersistenceService {

        private final PaymentRepository paymentRepository;

        private final PaymentTransactionRepository transactionRepository;

        private final PaymentMapper mapper;

        private final NotificationPublisher notificationPublisher;

        public PaymentPersistenceService(
                        PaymentRepository paymentRepository,
                        PaymentTransactionRepository transactionRepository,
                        PaymentMapper mapper,
                        NotificationPublisher notificationPublisher) {

                this.paymentRepository = paymentRepository;
                this.transactionRepository = transactionRepository;
                this.mapper = mapper;
                this.notificationPublisher = notificationPublisher;
        }

        public Payment preparePayment(OrderInfo order) {

                Payment existing = paymentRepository
                                .findByOrderIdForUpdate(order.id())
                                .orElse(null);

                if (existing != null) {

                        if (!existing.getUserId().equals(order.userId())
                                        || existing.getAmount()
                                                        .compareTo(order.totalAmount()) != 0
                                        || !existing.getCurrency()
                                                        .equals(order.currency())) {

                                throw conflict("Existing payment details mismatch");
                        }

                        return existing;
                }

                Payment payment = new Payment();

                payment.setPaymentNumber(
                                "SVP-" + UUID.randomUUID()
                                                .toString()
                                                .replace("-", "")
                                                .toUpperCase(Locale.ROOT));

                payment.setOrderId(order.id());
                payment.setUserId(order.userId());
                payment.setAmount(order.totalAmount());
                payment.setCurrency(order.currency());

                payment.setStatus(PaymentStatus.CREATED);
                payment.setPaymentMethod(PaymentMethod.UNKNOWN);

                payment.setSignatureVerified(false);
                payment.setOrderSynchronized(false);
                payment.setInventoryConfirmed(false);

                return paymentRepository.saveAndFlush(payment);
        }

        public boolean beginProviderCreation(
                        Long orderId,
                        Long userId) {

                Payment payment = findOwnedLocked(
                                orderId,
                                userId);

                if (payment.getStatus() == PaymentStatus.SUCCESS) {

                        throw conflict("Payment already completed");
                }

                if (payment.getRazorpayOrderId() != null
                                && payment.getStatus() == PaymentStatus.PENDING) {

                        return false;
                }

                if (payment.getStatus() == PaymentStatus.PENDING) {

                        throw conflict(
                                        "Provider order creation pending. "
                                                        + "Reconciliation required before retry");
                }

                if (payment.getStatus() != PaymentStatus.CREATED) {

                        throw conflict("Invalid payment initiation state");
                }

                payment.setStatus(PaymentStatus.PENDING);

                paymentRepository.saveAndFlush(payment);

                recordTransaction(
                                payment,
                                TransactionType.PAYMENT_CREATED,
                                TransactionStatus.PENDING,
                                null,
                                "Creating Razorpay order");

                return true;
        }

        public Payment attachProviderOrder(
                        Long orderId,
                        Long userId,
                        RazorpayOrderResponse providerOrder) {

                Payment payment = findOwnedLocked(
                                orderId,
                                userId);

                if (providerOrder == null
                                || providerOrder.id() == null
                                || !providerOrder.id().startsWith("order_")) {

                        throw conflict("Invalid Razorpay order");
                }

                long expectedAmount = payment.getAmount()
                                .movePointRight(2)
                                .longValueExact();

                if (!Objects.equals(
                                providerOrder.amount(),
                                expectedAmount)
                                || !payment.getCurrency()
                                                .equals(providerOrder.currency())
                                || !payment.getPaymentNumber()
                                                .equals(providerOrder.receipt())) {

                        throw conflict("Razorpay order details mismatch");
                }

                if (payment.getRazorpayOrderId() != null) {

                        if (!payment.getRazorpayOrderId()
                                        .equals(providerOrder.id())) {

                                throw conflict(
                                                "A different Razorpay order already exists");
                        }

                        return payment;
                }

                if (payment.getStatus() != PaymentStatus.PENDING
                                || !"created".equals(providerOrder.status())) {

                        throw conflict("Invalid provider order state");
                }

                payment.setRazorpayOrderId(providerOrder.id());

                paymentRepository.saveAndFlush(payment);

                recordTransaction(
                                payment,
                                TransactionType.PAYMENT_CREATED,
                                TransactionStatus.SUCCESS,
                                providerOrder.id(),
                                "Razorpay checkout order created");

                return payment;
        }

        public Payment recordCapturedPayment(
                        Long orderId,
                        Long userId,
                        RazorpayPaymentResponse providerPayment) {

                Payment payment = findOwnedLocked(
                                orderId,
                                userId);

                long expectedAmount = payment.getAmount()
                                .movePointRight(2)
                                .longValueExact();

                if (providerPayment == null
                                || providerPayment.id() == null
                                || !providerPayment.id().startsWith("pay_")
                                || payment.getRazorpayOrderId() == null
                                || !payment.getRazorpayOrderId()
                                                .equals(providerPayment.orderId())
                                || !Objects.equals(
                                                providerPayment.amount(),
                                                expectedAmount)
                                || !payment.getCurrency()
                                                .equals(providerPayment.currency())
                                || !"captured".equals(providerPayment.status())
                                || !Boolean.TRUE.equals(
                                                providerPayment.captured())) {

                        throw conflict(
                                        "Captured payment verification failed");
                }

                if (payment.getStatus() == PaymentStatus.SUCCESS) {

                        if (!providerPayment.id()
                                        .equals(payment.getRazorpayPaymentId())) {

                                throw conflict(
                                                "Order already has a different payment");
                        }

                        return payment;
                }

                if (payment.getStatus() != PaymentStatus.PENDING
                                && payment.getStatus() != PaymentStatus.AUTHORIZED) {

                        throw conflict("Invalid payment state");
                }

                if (paymentRepository.existsByRazorpayPaymentId(
                                providerPayment.id())) {

                        throw conflict(
                                        "Payment reference is already registered");
                }

                payment.setRazorpayPaymentId(
                                providerPayment.id());

                payment.setPaymentMethod(
                                resolvePaymentMethod(
                                                providerPayment.method()));

                payment.setSignatureVerified(true);
                payment.setStatus(PaymentStatus.SUCCESS);

                payment.setFailureReason(null);
                payment.setOrderSynchronized(false);
                payment.setInventoryConfirmed(false);

                payment.setPaidAt(LocalDateTime.now());

                paymentRepository.saveAndFlush(payment);

                recordTransaction(
                                payment,
                                TransactionType.PAYMENT_VERIFIED,
                                TransactionStatus.SUCCESS,
                                providerPayment.id(),
                                "Payment signature and details verified");

                recordTransaction(
                                payment,
                                TransactionType.PAYMENT_SUCCESS,
                                TransactionStatus.SUCCESS,
                                providerPayment.id(),
                                "Razorpay payment captured successfully");

                recordTransaction(
                                payment,
                                TransactionType.ORDER_SYNC_PENDING,
                                TransactionStatus.PENDING,
                                providerPayment.id(),
                                "Awaiting order and inventory synchronization");

                notificationPublisher.enqueue(

                                "payment-" + payment.getId() + "-success",

                                payment.getUserId(),

                                payment.getOrderId(),

                                "PAYMENT_SUCCESS",

                                "Payment Successful",

                                "Your payment of "
                                                + payment.getCurrency()
                                                + " "
                                                + payment.getAmount().toPlainString()
                                                + " has been received successfully "
                                                + "for ShopVerse order #"
                                                + payment.getOrderId()
                                                + ".");

                return payment;
        }

        public Payment markSynchronized(
                        Long orderId,
                        Long userId,
                        String paymentReference) {

                Payment payment = findOwnedLocked(
                                orderId,
                                userId);

                if (payment.getStatus() != PaymentStatus.SUCCESS
                                || !Objects.equals(
                                                payment.getRazorpayPaymentId(),
                                                paymentReference)) {

                        throw conflict(
                                        "Invalid payment synchronization");
                }

                if (payment.isOrderSynchronized()
                                && payment.isInventoryConfirmed()) {

                        return payment;
                }

                payment.setOrderSynchronized(true);
                payment.setInventoryConfirmed(true);

                paymentRepository.saveAndFlush(payment);

                recordTransaction(
                                payment,
                                TransactionType.ORDER_SYNC_COMPLETED,
                                TransactionStatus.SUCCESS,
                                paymentReference,
                                "Order and inventory confirmed");

                return payment;
        }

        public PaymentResponse recordCheckoutFailure(
                        Long orderId,
                        Long userId) {

                Payment payment = findOwnedLocked(
                                orderId,
                                userId);

                if (payment.getStatus() != PaymentStatus.SUCCESS) {

                        recordTransaction(
                                        payment,
                                        TransactionType.PAYMENT_FAILED,
                                        TransactionStatus.FAILED,
                                        payment.getRazorpayOrderId(),
                                        "Customer reported unsuccessful checkout. "
                                                        + "Final provider status not verified");

                        if (payment.getStatus() == PaymentStatus.PENDING
                                        || payment.getStatus() == PaymentStatus.AUTHORIZED) {

                                notificationPublisher.enqueue(

                                                "payment-" + payment.getId()
                                                                + "-checkout-unsuccessful",

                                                payment.getUserId(),

                                                payment.getOrderId(),

                                                "GENERAL",

                                                "Checkout Unsuccessful",

                                                "Checkout for your ShopVerse order #"
                                                                + payment.getOrderId()
                                                                + " was reported as unsuccessful. "
                                                                + "Please check your payment status "
                                                                + "before attempting another payment.");
                        }
                }

                return mapper.toResponse(payment);
        }

        @Transactional(readOnly = true)
        public Payment getOwnedPayment(
                        Long orderId,
                        Long userId) {

                return paymentRepository
                                .findByOrderIdAndUserId(orderId, userId)
                                .orElseThrow(this::notFound);
        }

        @Transactional(readOnly = true)
        public PaymentResponse getPaymentResponse(
                        Long orderId,
                        Long userId) {

                return mapper.toResponse(
                                getOwnedPayment(orderId, userId));
        }

        @Transactional(readOnly = true)
        public List<PaymentTransactionResponse> getTransactions(
                        Long orderId,
                        Long userId) {

                Payment payment = getOwnedPayment(
                                orderId,
                                userId);

                return transactionRepository
                                .findAllByPayment_IdOrderByCreatedAtAscIdAsc(
                                                payment.getId())
                                .stream()
                                .map(mapper::toTransactionResponse)
                                .toList();
        }

        private Payment findOwnedLocked(
                        Long orderId,
                        Long userId) {

                Payment payment = paymentRepository
                                .findByOrderIdForUpdate(orderId)
                                .orElseThrow(this::notFound);

                if (!payment.getUserId().equals(userId)) {

                        throw notFound();
                }

                return payment;
        }

        private void recordTransaction(
                        Payment payment,
                        TransactionType type,
                        TransactionStatus status,
                        String reference,
                        String description) {

                PaymentTransaction transaction = new PaymentTransaction();

                transaction.setPayment(payment);
                transaction.setTransactionType(type);
                transaction.setTransactionStatus(status);
                transaction.setAmount(payment.getAmount());
                transaction.setCurrency(payment.getCurrency());
                transaction.setReferenceId(reference);
                transaction.setDescription(description);

                transactionRepository.save(transaction);
        }

        private PaymentMethod resolvePaymentMethod(
                        String method) {

                if (method == null || method.isBlank()) {

                        return PaymentMethod.UNKNOWN;
                }

                try {

                        return PaymentMethod.valueOf(
                                        method.toUpperCase(Locale.ROOT));

                } catch (IllegalArgumentException ex) {

                        return PaymentMethod.OTHER;
                }
        }

        private ResponseStatusException conflict(
                        String message) {

                return new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                message);
        }

        private ResponseStatusException notFound() {

                return new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Payment not found");
        }
}