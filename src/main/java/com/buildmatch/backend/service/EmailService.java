package com.buildmatch.backend.service;

import com.buildmatch.backend.model.PaymentEmailRequest;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    // Mail sender
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Send email
    public void sendPaymentEmail(PaymentEmailRequest request) {
        sendOne(request.getClientEmail(),
                request.getSubject(), request.getBody());
        sendOne(request.getWorkerEmail(),
                request.getSubject(), request.getBody());
    }

    // Send one
    private void sendOne(String to, String subject, String body) {
        if (to == null || to.trim().isEmpty()) return;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to.trim());
        message.setSubject(subject != null
                ? subject : "BuildMatch Transaction");
        message.setText(body != null ? body : "");
        mailSender.send(message);
    }
}
