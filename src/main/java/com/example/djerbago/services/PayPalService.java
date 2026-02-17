package com.example.djerbago.services;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PayPalService {

    @Value("${paypal.client.id}")
    private String clientId;

    @Value("${paypal.client.secret}")
    private String clientSecret;

    // e.g., https://api-m.sandbox.paypal.com or https://api-m.paypal.com
    @Value("${paypal.api.base:https://api-m.sandbox.paypal.com}")
    private String apiBase;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String getAccessToken() throws IOException, InterruptedException {
        String basicAuth = Base64.getEncoder().encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiBase + "/v1/oauth2/token"))
                .header(HttpHeaders.AUTHORIZATION, "Basic " + basicAuth)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE)
                .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials"))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IOException("Failed to get PayPal access token: " + response.body());
        }
        TokenResponse token = objectMapper.readValue(response.body(), TokenResponse.class);
        return token.accessToken();
    }

    public CreateOrderResponse createOrder(String bookingReference,
                                           BigDecimal amount,
                                           String currency,
                                           String returnUrl,
                                           String cancelUrl) throws IOException, InterruptedException {
        String token = getAccessToken();
        CreateOrderRequest payload = new CreateOrderRequest(
                "CAPTURE",
                new ApplicationContext(returnUrl, cancelUrl),
                List.of(new PurchaseUnit(amount.setScale(2), currency, bookingReference))
        );
        String body = objectMapper.writeValueAsString(payload);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiBase + "/v2/checkout/orders"))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IOException("Failed to create PayPal order: " + response.body());
        }
        return objectMapper.readValue(response.body(), CreateOrderResponse.class);
    }

    public CaptureOrderResponse captureOrder(String orderId) throws IOException, InterruptedException {
        String token = getAccessToken();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiBase + "/v2/checkout/orders/" + orderId + "/capture"))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IOException("Failed to capture PayPal order: " + response.body());
        }
        return objectMapper.readValue(response.body(), CaptureOrderResponse.class);
    }

    // ====== Request/Response DTOs for PayPal REST ======

    public record TokenResponse(@JsonProperty("access_token") String accessToken) {}

    public record CreateOrderRequest(
            String intent,
            @JsonProperty("application_context") ApplicationContext applicationContext,
            @JsonProperty("purchase_units") List<PurchaseUnit> purchaseUnits
    ) {}

    public record ApplicationContext(
            @JsonProperty("return_url") String returnUrl,
            @JsonProperty("cancel_url") String cancelUrl
    ) {}

    public record PurchaseUnit(
            @JsonProperty("amount") Amount amount,
            @JsonProperty("reference_id") String referenceId
    ) {
        public PurchaseUnit(BigDecimal value, String currency, String referenceId) {
            this(new Amount(currency, value.setScale(2).toString()), referenceId);
        }
    }

    public record Amount(
            @JsonProperty("currency_code") String currencyCode,
            @JsonProperty("value") String value
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CreateOrderResponse(
            String id,
            String status,
            List<LinkDesc> links
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CaptureOrderResponse(
            String id,
            String status,
            @JsonProperty("purchase_units") List<CapturedPurchaseUnit> purchaseUnits
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CapturedPurchaseUnit(
            @JsonProperty("reference_id") String referenceId
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LinkDesc(String href, String rel, String method) {}

    public static String findApprovalUrl(CreateOrderResponse resp) {
        if (resp == null || resp.links() == null) return null;
        return resp.links().stream()
                .filter(l -> "approve".equalsIgnoreCase(l.rel()))
                .map(LinkDesc::href)
                .findFirst().orElse(null);
    }
}
