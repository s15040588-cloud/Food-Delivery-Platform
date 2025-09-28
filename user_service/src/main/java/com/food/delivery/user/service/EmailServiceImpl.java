package com.food.delivery.user.service;

import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {
    @Override
    public void sendEmail(String to, String subject, String body) {
        // fake implementation — just log
        System.out.printf("EMAIL -> to: %s | subj: %s | body: %s%n", to, subject, body);
    }
}
