package com.shopverse.payment.client;

import com.shopverse.payment.dto.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class RazorpayClient {

    private final RestClient restClient;
    private final String keyId;
    private final ResilientClientCalls resilientCalls;

    public RazorpayClient(
            @Value("${razorpay.api.url}") String baseUrl,
            @Value("${razorpay.key.id}") String keyId,
            @Value("${razorpay.key.secret}") String keySecret,
            ResilientClientCalls resilientCalls) {

        this.resilientCalls = resilientCalls;

        if (!keyId.startsWith("rzp_test_")) {

            throw new IllegalArgumentException(
                    "Only Razorpay Test Mode is allowed");
        }

        if (keySecret.isBlank()) {

            throw new IllegalArgumentException(
                    "Razorpay Key Secret is required");
        }

        this.keyId = keyId;

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(5))
                        .build());

        factory.setReadTimeout(Duration.ofSeconds(15));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeaders(headers -> headers.setBasicAuth(keyId, keySecret))
                .build();
    }

    public String getKeyId() {
        return keyId;
    }

    public long toPaise(BigDecimal amount) {

        try {

            if (amount == null || amount.signum() <= 0) {

                throw new ArithmeticException();
            }

            return amount.movePointRight(2).longValueExact();

        } catch (ArithmeticException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payment amount");
        }
    }

    private RazorpayOrderResponse doCreateOrder(
            BigDecimal amount,
            String currency,
            String receipt) {

        long amountInPaise = toPaise(amount);

        if (!"INR".equals(currency)
                || receipt == null
                || receipt.isBlank()
                || receipt.length() > 40) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid Razorpay order parameters");
        }

        RazorpayOrderRequest request = new RazorpayOrderRequest(
                amountInPaise,
                currency,
                receipt);

        try {

            RazorpayOrderResponse response = restClient.post()
                    .uri("/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(RazorpayOrderResponse.class);

            if (response == null
                    || response.id() == null
                    || !response.id().startsWith("order_")
                    || response.amount() == null
                    || response.amount() != amountInPaise
                    || !currency.equals(response.currency())
                    || !receipt.equals(response.receipt())) {

                throw unavailable();
            }

            return response;

        } catch (RestClientResponseException ex) {

            throw translateException(ex);

        } catch (ResponseStatusException ex) {
            throw ex;

        } catch (Exception ex) {

            throw unavailable();
        }
    }

    private RazorpayOrderResponse doGetOrder(
            String razorpayOrderId) {

        try {

            RazorpayOrderResponse response = restClient.get()
                    .uri("/orders/{id}", razorpayOrderId)
                    .retrieve()
                    .body(RazorpayOrderResponse.class);

            if (response == null
                    || !razorpayOrderId.equals(response.id())) {

                throw unavailable();
            }

            return response;

        } catch (RestClientResponseException ex) {

            throw translateException(ex);

        } catch (ResponseStatusException ex) {
            throw ex;

        } catch (Exception ex) {

            throw unavailable();
        }
    }

    private RazorpayPaymentResponse doGetPayment(
            String razorpayPaymentId) {

        try {

            RazorpayPaymentResponse response = restClient.get()
                    .uri("/payments/{id}", razorpayPaymentId)
                    .retrieve()
                    .body(RazorpayPaymentResponse.class);

            if (response == null
                    || !razorpayPaymentId.equals(response.id())) {

                throw unavailable();
            }

            return response;

        } catch (RestClientResponseException ex) {

            throw translateException(ex);

        } catch (ResponseStatusException ex) {
            throw ex;

        } catch (Exception ex) {

            throw unavailable();
        }
    }

    public RazorpayOrderResponse createOrder(
            BigDecimal amount,
            String currency,
            String receipt) {

        return resilientCalls.execute(
                "razorpayCreateOrder",
                () -> doCreateOrder(amount, currency, receipt));
    }

    public RazorpayOrderResponse getOrder(
            String razorpayOrderId) {

        return resilientCalls.execute(
                "razorpayGetOrder",
                () -> doGetOrder(razorpayOrderId));
    }

    public RazorpayPaymentResponse getPayment(
            String razorpayPaymentId) {

        return resilientCalls.execute(
                "razorpayGetPayment",
                () -> doGetPayment(razorpayPaymentId));
    }

    private ResponseStatusException translateException(
            RestClientResponseException ex) {

        if (ex.getStatusCode().value() == 404) {

            return new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Razorpay resource not found");
        }

        if (ex.getStatusCode().value() == 400) {

            return new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Razorpay rejected the request");
        }

        return unavailable();
    }

    private ResponseStatusException unavailable() {

        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Payment gateway unavailable");
    }
}