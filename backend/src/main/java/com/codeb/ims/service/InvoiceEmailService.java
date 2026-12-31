package com.codeb.ims.service;

import com.codeb.ims.model.Invoice;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class InvoiceEmailService {
    private static final Logger logger = LoggerFactory.getLogger(InvoiceEmailService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final boolean mailEnabled;
    private final String from;

    public InvoiceEmailService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${app.mail.from:}") String from) {
        this.mailSenderProvider = mailSenderProvider;
        this.mailEnabled = mailEnabled;
        this.from = from;
    }

    public DeliveryResult send(Invoice invoice, byte[] pdf) {
        if (!mailEnabled) {
            return new DeliveryResult(false, "Invoice created; email not sent because SMTP is not enabled.");
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            return new DeliveryResult(false, "Invoice created; SMTP mail sender is unavailable.");
        }

        try {
            var message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(invoice.getEmailId());
            helper.setSubject("Invoice " + invoice.getInvoiceNumber() + " from Code-B");
            helper.setText("Please find your invoice attached. Invoice balance: INR "
                    + invoice.getBalance() + ".");
            helper.addAttachment(invoice.getInvoiceNumber() + ".pdf",
                    new ByteArrayResource(pdf), "application/pdf");
            mailSender.send(message);
            return new DeliveryResult(true, "Invoice emailed successfully.");
        } catch (MessagingException | MailException exception) {
            logger.error("Email delivery failed for invoice {}", invoice.getInvoiceNumber(), exception);
            return new DeliveryResult(false,
                    "Invoice created; email delivery failed. Check SMTP settings and retry from Manage Invoices.");
        }
    }

    public record DeliveryResult(boolean sent, String message) {
    }
}
