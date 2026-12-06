package sn.td.commande.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * "order" est un mot réservé en SQL : la table s'appelle donc "orders".
 * quantity et totalPrice ne sont PAS stockés : ils sont calculés à partir des lignes
 * (order_details), ce qui évite toute incohérence.
 * Le nom JPQL "CustomerOrder" évite aussi le mot-clé ORDER dans les requêtes générées.
 */
@Entity(name = "CustomerOrder")
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime date;

    /** Une commande appartient à exactement 1 client. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    /** Une commande contient 1..* lignes. Supprimer la commande supprime ses lignes. */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderDetail> details = new ArrayList<>();

    public Order() {}

    public void addDetail(OrderDetail detail) {
        detail.setOrder(this);
        details.add(detail);
    }

    public void removeDetail(OrderDetail detail) {
        details.remove(detail);
        detail.setOrder(null);
    }

    /** Nombre total d'articles de la commande. */
    @Transient
    public int getQuantity() {
        return details.stream().mapToInt(OrderDetail::getQuantite).sum();
    }

    /** Montant total = somme des sous-totaux des lignes. */
    @Transient
    public BigDecimal getTotalPrice() {
        return details.stream().map(OrderDetail::getSousTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public List<OrderDetail> getDetails() { return details; }
}
