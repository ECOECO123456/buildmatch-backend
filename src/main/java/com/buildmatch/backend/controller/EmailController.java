package com.buildmatch.backend.controller;

import com.buildmatch.backend.model.PaymentEmailRequest;
import com.buildmatch.backend.service.EmailService;
import com.buildmatch.backend.service.FirebaseService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    // Services
    private final EmailService emailService;
    private final FirebaseService firebaseService;

    public EmailController(EmailService emailService,
                           FirebaseService firebaseService) {
        this.emailService = emailService;
        this.firebaseService = firebaseService;
    }

    // Payment email
    @PostMapping("/payment")
    public ResponseEntity<Map<String, String>> paymentEmail(
            @RequestHeader("Authorization") String authToken,
            @RequestBody PaymentEmailRequest request) throws Exception {
        firebaseService.verifyToken(authToken);
        emailService.sendPaymentEmail(request);
        return ResponseEntity.ok(Map.of("message", "Email sent"));
    }
}
