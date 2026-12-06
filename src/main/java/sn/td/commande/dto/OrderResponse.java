package sn.td.commande.dto;

import sn.td.commande.entity.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, LocalDateTime date, Long clientId, String clientName,
                            List<OrderDetailResponse> details, int quantity, BigDecimal totalPrice) {
    public static OrderResponse from(Order o) {
        return new OrderResponse(
                o.getId(),
                o.getDate(),
                o.getClient().getId(),
                o.getClient().getFirstname() + " " + o.getClient().getLastname(),
                o.getDetails().stream().map(OrderDetailResponse::from).toList(),
                o.getQuantity(),
                o.getTotalPrice());
    }
}
