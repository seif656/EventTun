
package tn.esprit.eventtun.order_service.service;

import tn.esprit.eventtun.order_service.config.RabbitMQConfig;
import tn.esprit.eventtun.order_service.dto.OrderConfirmedEvent;
import tn.esprit.eventtun.order_service.entity.Order;
import tn.esprit.eventtun.order_service.client.UserClient;
import tn.esprit.eventtun.order_service.client.ExternalServiceDtos.UserInfo;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderEventPublisher {

    private static final String ORDER_CONFIRMED_ROUTING_KEY =
        "order.confirmed";

    private final RabbitTemplate rabbitTemplate;
    private final UserClient userClient;

    public OrderEventPublisher(
        RabbitTemplate rabbitTemplate,
        UserClient userClient) {

        this.rabbitTemplate = rabbitTemplate;
        this.userClient = userClient;
    }

    public void publishOrderConfirmed(Order order) {

        // 1. Récupérer les informations du client depuis User Service
        UserInfo user = userClient.getUser(order.getUserId());

        String firstName = null;
        String lastName = null;
        String email = null;

        if (user != null && user.exists()) {
            firstName = user.firstName();
            lastName = user.lastName();
            email = user.email();
        }

        // 2. Construire l'événement
        OrderConfirmedEvent event = new OrderConfirmedEvent(
            UUID.randomUUID().toString(),
            order.getId(),
            order.getUserId(),
            firstName,
            lastName,
            email,
            order.getTotalAmount(),
            LocalDateTime.now(),
            order.getItems().stream()
                .map(item ->
                    new OrderConfirmedEvent.OrderItemEvent(
                        item.getEventId(),
                        item.getCategoryId(),
                        item.getQuantity(),
                        item.getUnitPrice()
                    )
                )
                .toList()
        );

        // 3. Publier l'événement dans RabbitMQ
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EVENT_EXCHANGE,
            ORDER_CONFIRMED_ROUTING_KEY,
            event
        );
    }
}
