package sn.td.commande.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.td.commande.entity.OrderDetail;

import java.util.Optional;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    Optional<OrderDetail> findByIdAndOrderId(Long id, Long orderId);
    boolean existsByProductId(Long productId);
}
