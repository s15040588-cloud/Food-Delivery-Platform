package com.food.delivery.user.service;

public interface EmailService {
    void sendEmail(String to, String subject, String body);
}
