package sn.td.commande.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.td.commande.entity.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
