
package com.giantwheel.api.modules.payment.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class RazorpayOrderService {

    private static final Pattern ORDER_ID_PATTERN =
            Pattern.compile("\"id\"\\s*:\\s*\"(order_[A-Za-z0-9]+)\"");

    private final String keyId;
    private final String keySecret;
    private final HttpClient httpClient;

    public RazorpayOrderService(
            @Value("${RAZORPAY_KEY_ID:}") String keyId,
            @Value("${RAZORPAY_KEY_SECRET:}") String keySecret) {

        this.keyId = keyId;
        this.keySecret = keySecret;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    // Create Razorpay Order
    public String createOrder(long amountPaise, String receipt) {

        checkCredentials();

        if (amountPaise < 100) {
            throw new IllegalArgumentException(
                    "Minimum payment amount is 100 paise");
        }

        if (receipt == null ||
                !receipt.matches("[A-Za-z0-9_-]{1,40}")) {
            throw new IllegalArgumentException("Invalid receipt");
        }

        try {
            String requestBody =
                    "{\"amount\":" + amountPaise
                    + ",\"currency\":\"INR\""
                    + ",\"receipt\":\"" + receipt + "\"}";

            HttpRequest request = buildRequest(
                    "https://api.razorpay.com/v1/orders",
                    "POST",
                    requestBody
            );

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Razorpay order creation failed");
            }

            Matcher matcher =
                    ORDER_ID_PATTERN.matcher(response.body());

            if (!matcher.find()) {
                throw new IllegalStateException(
                        "Razorpay Order ID missing");
            }

            return matcher.group(1);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Razorpay request interrupted");

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Razorpay connection failed");
        }
    }

    // Fetch payment details from Razorpay
    public RazorpayPaymentDetails fetchPaymentDetails(String paymentId) {

        checkCredentials();

        if (paymentId == null ||
                !paymentId.matches("pay_[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("Invalid payment ID");
        }

        try {
            HttpRequest request = buildRequest(
                    "https://api.razorpay.com/v1/payments/" + paymentId,
                    "GET",
                    null
            );

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Unable to fetch Razorpay payment");
            }

            String body = response.body();

            String id = extractString(body, "id");
            String orderId = extractString(body, "order_id");
            String currency = extractString(body, "currency");
            String status = extractString(body, "status");

            long amount = Long.parseLong(
                    extractNumber(body, "amount"));

            boolean captured = Boolean.parseBoolean(
                    extractBoolean(body, "captured"));

            return new RazorpayPaymentDetails(
                    id, orderId, currency, status, amount, captured);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Razorpay request interrupted");

        } catch (IOException | NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid Razorpay payment response");
        }
    }

    private HttpRequest buildRequest(
            String url,
            String method,
            String body) {

        String credentials = keyId + ":" + keySecret;

        String authorization = "Basic " +
                Base64.getEncoder().encodeToString(
                        credentials.getBytes(StandardCharsets.UTF_8));

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", authorization)
                .header("Content-Type", "application/json");

        if ("POST".equals(method)) {
            builder.POST(HttpRequest.BodyPublishers.ofString(body));
        } else {
            builder.GET();
        }

        return builder.build();
    }

    private String extractString(String json, String field) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(field) +
                "\"\\s*:\\s*\"([^\"]*)\"");

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IllegalStateException(
                    "Missing field: " + field);
        }

        return matcher.group(1);
    }

    private String extractNumber(String json, String field) {
        return extractValue(json, field, "([0-9]+)");
    }

    private String extractBoolean(String json, String field) {
        return extractValue(json, field, "(true|false)");
    }

    private String extractValue(
            String json, String field, String valuePattern) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(field) +
                "\"\\s*:\\s*" + valuePattern);

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IllegalStateException(
                    "Missing field: " + field);
        }

        return matcher.group(1);
    }

    private void checkCredentials() {
        if (keyId.isBlank() || keySecret.isBlank()) {
            throw new IllegalStateException(
                    "Razorpay credentials are not configured");
        }
    }

    public String getKeyId() {
        return keyId;
    }

    public record RazorpayPaymentDetails(
            String paymentId,
            String orderId,
            String currency,
            String status,
            long amount,
            boolean captured) {
    }
}
