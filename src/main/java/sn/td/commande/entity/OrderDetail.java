package sn.td.commande.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Ligne de commande : table d'association entre Order et Product,
 * porteuse des attributs prix et quantite.
 * Le prix est copié depuis le produit au moment de la commande :
 * si le prix du produit change plus tard, les anciennes commandes restent justes.
 */
@Entity
@Table(name = "order_details",
       uniqueConstraints = @UniqueConstraint(columnNames = {"order_id", "product_id"}))
public class OrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prix;

    @Column(nullable = false)
    private int quantite;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    public OrderDetail() {}

    public OrderDetail(Product product, int quantite) {
        this.product = product;
        this.prix = product.getPrice();
        this.quantite = quantite;
    }

    @Transient
    public BigDecimal getSousTotal() {
        return prix.multiply(BigDecimal.valueOf(quantite));
    }

    public Long getId() { return id; }
    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
}
