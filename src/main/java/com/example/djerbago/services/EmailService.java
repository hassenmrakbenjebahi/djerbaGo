package com.example.djerbago.services;

import java.util.Map;

public interface EmailService {
    void sendEmail(String to, String subject, String body);
    void sendHtmlEmail(String to, String subject, String templateName, Map<String, Object> model);
}
