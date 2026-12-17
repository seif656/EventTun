
package tn.esprit.eventtun.notification.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderConfirmedEventDTO(
    String messageId,
    Long orderId,
    Long userId,
    String firstName,
    String lastName,
    String email,
    BigDecimal totalAmount,
    LocalDateTime occurredAt,
    List<OrderItemDTO> items
) {
}
