package com.buildmatch.backend.service;

import com.buildmatch.backend.model.PaymentEmailRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    // Mailjet settings
    @Value("${MAILJET_API_KEY:}")
    private String mailjetApiKey;

    @Value("${MAILJET_SECRET_KEY:}")
    private String mailjetSecretKey;

    @Value("${MAIL_USERNAME:}")
    private String senderEmail;

    // JSON mapper
    private final ObjectMapper objectMapper;

    public EmailService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // Send email
    public void sendPaymentEmail(PaymentEmailRequest request)
            throws Exception {
        String client = clean(request.getClientEmail());
        String worker = clean(request.getWorkerEmail());
        sendOne(client, request.getSubject(), request.getBody());
        if (!worker.equalsIgnoreCase(client)) {
            sendOne(worker, request.getSubject(), request.getBody());
        }
    }

    // Send one
    private void sendOne(String to, String subject, String body)
            throws Exception {
        if (to.isEmpty()) return;
        if (mailjetApiKey == null || mailjetApiKey.trim().isEmpty()) {
            throw new IllegalStateException("MAILJET_API_KEY missing");
        }
        if (mailjetSecretKey == null
                || mailjetSecretKey.trim().isEmpty()) {
            throw new IllegalStateException("MAILJET_SECRET_KEY missing");
        }
        if (senderEmail == null || senderEmail.trim().isEmpty()) {
            throw new IllegalStateException("MAIL_USERNAME missing");
        }

        // Email body
        Map<String, Object> message = Map.of(
                "From", Map.of(
                        "Email", senderEmail.trim(),
                        "Name", "BuildMatch"),
                "To", List.of(Map.of("Email", to)),
                "Subject", subject != null && !subject.trim().isEmpty()
                        ? subject : "BuildMatch Transaction",
                "TextPart", body != null ? body : "");
        Map<String, Object> payload = Map.of(
                "Messages", List.of(message));

        // Basic auth
        String auth = Base64.getEncoder().encodeToString(
                (mailjetApiKey.trim() + ":" + mailjetSecretKey.trim())
                        .getBytes(StandardCharsets.UTF_8));

        // Mailjet request
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://api.mailjet.com/v3.1/send"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Basic " + auth)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        objectMapper.writeValueAsString(payload)))
                .build();

        // Mailjet response
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200
                && response.statusCode() != 201) {
            throw new IllegalStateException("Mailjet email failed: "
                    + response.statusCode() + " " + response.body());
        }

        // Message status
        JsonNode messages = objectMapper.readTree(response.body())
                .path("Messages");
        String messageStatus = messages.isArray() && messages.size() > 0
                ? messages.get(0).path("Status").asText("") : "";
        if (!"success".equalsIgnoreCase(messageStatus)) {
            throw new IllegalStateException("Mailjet email failed: "
                    + response.body());
        }
    }

    // Clean email
    private String clean(String email) {
        return email != null ? email.trim() : "";
    }
}
