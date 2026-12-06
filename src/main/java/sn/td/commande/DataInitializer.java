package sn.td.commande;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sn.td.commande.entity.Client;
import sn.td.commande.entity.Order;
import sn.td.commande.entity.OrderDetail;
import sn.td.commande.entity.Product;
import sn.td.commande.repository.ClientRepository;
import sn.td.commande.repository.OrderRepository;
import sn.td.commande.repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Données de démonstration, insérées seulement si la base est vide. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ClientRepository clients;
    private final ProductRepository products;
    private final OrderRepository orders;

    public DataInitializer(ClientRepository clients, ProductRepository products, OrderRepository orders) {
        this.clients = clients;
        this.products = products;
        this.orders = orders;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (clients.count() > 0) return;

        Client awa = clients.save(new Client("Awa", "Diop", "awa.diop@example.com"));
        clients.save(new Client("Moussa", "Ndiaye", "moussa.ndiaye@example.com"));

        Product chemise = products.save(new Product("Chemise en lin", new BigDecimal("15000")));
        Product sac = products.save(new Product("Sac en cuir", new BigDecimal("35000")));
        products.save(new Product("Montre classique", new BigDecimal("40000")));

        Order order = new Order();
        order.setClient(awa);
        order.setDate(LocalDateTime.now());
        order.addDetail(new OrderDetail(chemise, 2));
        order.addDetail(new OrderDetail(sac, 1));
        orders.save(order);
    }
}
