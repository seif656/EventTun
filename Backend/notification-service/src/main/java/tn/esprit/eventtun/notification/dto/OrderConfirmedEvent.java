
package tn.esprit.eventtun.notification.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderConfirmedEvent(

    UUID messageId,

    Long orderId,

    Long userId,

    BigDecimal totalAmount,

    List<OrderItemEvent> items,

    List<String> ticketIds,

    LocalDateTime occurredAt

) {

    public record OrderItemEvent(
        Long eventId,
        Long categoryId,
        Integer quantity,
        BigDecimal unitPrice
    ) {}
}
