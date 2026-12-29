package com.shopverse.payment.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

@Component
public class PaymentSignatureVerifier {

    private final String keySecret;

    public PaymentSignatureVerifier(
            @Value("${razorpay.key.secret}") String keySecret) {

        this.keySecret = keySecret;
    }

    public boolean verify(
            String storedRazorpayOrderId,
            String razorpayPaymentId,
            String receivedSignature) {

        if (storedRazorpayOrderId == null
                || razorpayPaymentId == null
                || receivedSignature == null
                || !receivedSignature.matches("[a-fA-F0-9]{64}")) {

            return false;
        }

        try {

            String payload = storedRazorpayOrderId
                    + "|"
                    + razorpayPaymentId;

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    keySecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");

            mac.init(secretKey);

            byte[] expectedSignature = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8));

            byte[] actualSignature = HexFormat.of().parseHex(receivedSignature);

            return MessageDigest.isEqual(
                    expectedSignature,
                    actualSignature);

        } catch (IllegalArgumentException ex) {

            return false;

        } catch (GeneralSecurityException ex) {

            throw new IllegalStateException(
                    "Payment signature verification unavailable",
                    ex);
        }
    }
}