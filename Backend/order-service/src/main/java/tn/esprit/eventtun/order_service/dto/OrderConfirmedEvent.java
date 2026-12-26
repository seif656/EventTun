
package tn.esprit.eventtun.order_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderConfirmedEvent(
    String messageId,
    Long orderId,
    Long userId,
    String firstName,
    String lastName,
    String email,
    BigDecimal totalAmount,
    LocalDateTime occurredAt,
    List<OrderItemEvent> items
) {

    public record OrderItemEvent(
        Long eventId,
        Long categoryId,
        Integer quantity,
        BigDecimal unitPrice
    ) {
    }
}
