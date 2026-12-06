package sn.td.commande.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.td.commande.entity.Order;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByClientIdOrderByDateDesc(Long clientId);
    boolean existsByClientId(Long clientId);
}
