package sn.td.commande.dto;

import sn.td.commande.entity.OrderDetail;

import java.math.BigDecimal;

public record OrderDetailResponse(Long id, Long productId, String productName,
                                  BigDecimal prix, int quantite, BigDecimal sousTotal) {
    public static OrderDetailResponse from(OrderDetail d) {
        return new OrderDetailResponse(d.getId(), d.getProduct().getId(), d.getProduct().getName(),
                d.getPrix(), d.getQuantite(), d.getSousTotal());
    }
}
