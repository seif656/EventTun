
package tn.esprit.eventtun.notification.messaging;

import tn.esprit.eventtun.notification.config.RabbitMQConfig;
import tn.esprit.eventtun.notification.dto.OrderConfirmedEventDTO;
import tn.esprit.eventtun.notification.entity.Notification;
import tn.esprit.eventtun.notification.service.NotificationService;
import tn.esprit.eventtun.notification.service.EmailService;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderConfirmedConsumer {

    private final NotificationService notificationService;
    private final EmailService emailService;

    public OrderConfirmedConsumer(
        NotificationService notificationService,
        EmailService emailService) {

        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_CONFIRMED_QUEUE)
    public void receiveOrderConfirmed(OrderConfirmedEventDTO event) {

        System.out.println("====================================");
        System.out.println("ORDER CONFIRMED EVENT RECEIVED");
        System.out.println("Order ID : " + event.orderId());
        System.out.println("User ID : " + event.userId());

        // 1. Créer la notification In-App
        String notificationMessage =
            "Votre commande #" + event.orderId()
                + " a été confirmée avec succès. "
                + "Montant total : " + event.totalAmount() + " TND";

        try {
            Notification notification =
                notificationService.createInAppNotification(
                    event.userId(),
                    event.orderId(),
                    "Commande confirmée",
                    notificationMessage
                );

            if (notification != null) {
                System.out.println("In-App notification saved!");
            } else {
                System.out.println(
                    "In-App notification already exists. Skipping."
                );
            }

        } catch (Exception e) {
            System.err.println(
                "In-App notification failed for order "
                    + event.orderId()
            );
            System.err.println("Reason: " + e.getMessage());
            throw e;
        }

        // 2. Envoyer l'email sans bloquer RabbitMQ
        if (event.email() != null && !event.email().isBlank()) {

            String customerName =
                ((event.firstName() == null ? "" : event.firstName())
                    + " "
                    + (event.lastName() == null ? "" : event.lastName()))
                    .trim();

            if (customerName.isBlank()) {
                customerName = "Client EventTun";
            }

            try {
                emailService.sendOrderConfirmationEmail(
                    event.email(),
                    event.orderId(),
                    customerName,
                    event.totalAmount().toString()
                );

                System.out.println("Confirmation email sent!");

            } catch (Exception e) {
                System.err.println(
                    "Email sending failed for order "
                        + event.orderId()
                );
                System.err.println("Reason: " + e.getMessage());
            }

        } else {
            System.out.println(
                "No customer email found. Email not sent."
            );
        }

        System.out.println("====================================");
    }
}
