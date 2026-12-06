package sn.td.commande.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.td.commande.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
