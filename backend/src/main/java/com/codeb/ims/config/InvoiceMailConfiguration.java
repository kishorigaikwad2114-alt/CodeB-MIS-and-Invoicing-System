package com.codeb.ims.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class InvoiceMailConfiguration {
    @Bean
    @ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
    JavaMailSender invoiceMailSender(
            @Value("${app.mail.host:}") String host,
            @Value("${app.mail.port:587}") int port,
            @Value("${app.mail.username:}") String username,
            @Value("${app.mail.password:}") String password,
            @Value("${app.mail.from:}") String from,
            @Value("${app.mail.smtp-auth:true}") boolean smtpAuth,
            @Value("${app.mail.starttls:true}") boolean startTls) {
        if (host.isBlank() || from.isBlank()) {
            throw new IllegalStateException("MAIL_HOST and MAIL_FROM are required when MAIL_ENABLED is true.");
        }
        if (smtpAuth && (username.isBlank() || password.isBlank())) {
            throw new IllegalStateException(
                    "MAIL_USERNAME and MAIL_PASSWORD are required when SMTP authentication is enabled.");
        }

        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setUsername(username);
        sender.setPassword(password);
        sender.setDefaultEncoding("UTF-8");

        Properties mailProperties = sender.getJavaMailProperties();
        mailProperties.put("mail.smtp.auth", smtpAuth);
        mailProperties.put("mail.smtp.starttls.enable", startTls);
        mailProperties.put("mail.smtp.starttls.required", startTls);
        mailProperties.put("mail.smtp.connectiontimeout", "5000");
        mailProperties.put("mail.smtp.timeout", "5000");
        mailProperties.put("mail.smtp.writetimeout", "5000");
        return sender;
    }
}
