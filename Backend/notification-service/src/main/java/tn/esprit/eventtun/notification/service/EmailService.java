
package tn.esprit.eventtun.notification.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOrderConfirmationEmail(
        String recipientEmail,
        Long orderId,
        String customerName,
        String totalAmount) {

        if (senderEmail == null || senderEmail.isBlank()) {
            throw new IllegalStateException(
                "MAIL_USERNAME is not configured"
            );
        }

        if (recipientEmail == null || recipientEmail.isBlank()) {
            throw new IllegalArgumentException(
                "Recipient email is required"
            );
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);
        message.setSubject(
            "EventTun - Confirmation de votre commande #" + orderId
        );

        message.setText(
            "Bonjour " + customerName + ",\n\n"
                + "Votre commande #" + orderId
                + " a été confirmée avec succès.\n\n"
                + "Montant total : " + totalAmount + " TND\n\n"
                + "Merci d'avoir choisi EventTun !\n"
                + "L'équipe EventTun"
        );

        mailSender.send(message);
    }
}
