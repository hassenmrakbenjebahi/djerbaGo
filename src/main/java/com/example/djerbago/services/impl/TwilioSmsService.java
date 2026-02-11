package com.example.djerbago.services.impl;

import com.example.djerbago.services.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
@Slf4j
public class TwilioSmsService implements SmsService {

    @Value("${twilio.accountSid}")
    private String accountSid;

    @Value("${twilio.authToken}")
    private String authToken;

    @Value("${twilio.fromNumber}")
    private String fromNumber;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void sendSms(String toPhoneNumber, String message) {
        if (accountSid == null || accountSid.isBlank() || authToken == null || authToken.isBlank() || fromNumber == null || fromNumber.isBlank()) {
            log.warn("Twilio credentials or fromNumber are not configured. Skipping SMS send to {}. Message: {}", toPhoneNumber, message);
            return;
        }
        String url = "https://api.twilio.com/2010-04-01/Accounts/" + accountSid + "/Messages.json";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        String auth = accountSid + ":" + authToken;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", "Basic " + encodedAuth);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("To", toPhoneNumber);
        form.add("From", fromNumber);
        form.add("Body", message);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(form, headers);
        try {
            restTemplate.postForEntity(url, request, String.class);
        } catch (HttpClientErrorException e) {
            log.error("Twilio SMS failed. Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getResponseBodyAsString().contains("21408")) {
                throw new RuntimeException("SMS permission denied for this region (" + toPhoneNumber + "). Please enable this country in your Twilio console: https://console.twilio.com/us1/develop/sms/settings/geo-permissions");
            }
            throw new RuntimeException("Failed to send verification SMS via Twilio: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("Unexpected error sending SMS", e);
            throw new RuntimeException("Failed to send verification SMS due to an unexpected error.");
        }
    }
}
