package com.giantwheel.api.modules.payment.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class RazorpaySignatureService {

    private final String keySecret;
    private final String webhookSecret;

    public RazorpaySignatureService(
            @Value("${RAZORPAY_KEY_SECRET:}") String keySecret,
            @Value("${RAZORPAY_WEBHOOK_SECRET:}") String webhookSecret) {

        this.keySecret = keySecret;
        this.webhookSecret = webhookSecret;
    }

    // Verify Checkout payment signature
    public boolean verifyCheckoutSignature(
            String orderId,
            String paymentId,
            String signature) {

        if (isBlank(orderId) || isBlank(paymentId) || isBlank(keySecret)) {
            return false;
        }

        String message = orderId + "|" + paymentId;

        return verifyHmac(
                message.getBytes(StandardCharsets.UTF_8),
                keySecret,
                signature
        );
    }

    // Verify webhook signature using original request body
    public boolean verifyWebhookSignature(
            byte[] rawBody,
            String signature) {

        if (rawBody == null || isBlank(webhookSecret)) {
            return false;
        }

        return verifyHmac(rawBody, webhookSecret, signature);
    }

    private boolean verifyHmac(
            byte[] message,
            String secret,
            String receivedSignature) {

        if (isBlank(receivedSignature)
                || !receivedSignature.matches("(?i)[0-9a-f]{64}")) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(key);

            byte[] hash = mac.doFinal(message);

            String expectedSignature = HexFormat.of().formatHex(hash);

            return MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.US_ASCII),
                    receivedSignature.toLowerCase(Locale.ROOT)
                            .getBytes(StandardCharsets.US_ASCII)
            );

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Razorpay signature verification failed", e);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}