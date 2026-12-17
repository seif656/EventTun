package tn.esprit.eventtun.notification.dto;

import java.math.BigDecimal;

public record OrderItemDTO(
    Long eventId,
    Long categoryId,
    Integer quantity,
    BigDecimal unitPrice
) {
}
