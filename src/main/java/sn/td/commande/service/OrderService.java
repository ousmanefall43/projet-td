package sn.td.commande.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.td.commande.dto.OrderDetailRequest;
import sn.td.commande.dto.OrderDetailResponse;
import sn.td.commande.dto.OrderRequest;
import sn.td.commande.dto.OrderResponse;
import sn.td.commande.entity.Order;
import sn.td.commande.entity.OrderDetail;
import sn.td.commande.entity.Product;
import sn.td.commande.exception.BusinessException;
import sn.td.commande.exception.ResourceNotFoundException;
import sn.td.commande.repository.OrderDetailRepository;
import sn.td.commande.repository.OrderRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ClientService clientService;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, OrderDetailRepository orderDetailRepository,
                        ClientService clientService, ProductService productService) {
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
        this.clientService = clientService;
        this.productService = productService;
    }

    // ===================== Commandes =====================

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return OrderResponse.from(getOrder(id));
    }

    public OrderResponse create(OrderRequest req) {
        Order order = new Order();
        order.setClient(clientService.getClient(req.clientId()));
        order.setDate(req.date() != null ? req.date() : LocalDateTime.now());
        for (Map.Entry<Long, Integer> line : mergeLines(req.details()).entrySet()) {
            Product product = productService.getProduct(line.getKey());
            order.addDetail(new OrderDetail(product, line.getValue()));
        }
        return OrderResponse.from(orderRepository.save(order));
    }

    /**
     * Remplace le contenu de la commande : client, date et lignes.
     * Les lignes déjà présentes gardent leur prix d'origine, seules leurs quantités changent.
     */
    public OrderResponse update(Long id, OrderRequest req) {
        Order order = getOrder(id);
        order.setClient(clientService.getClient(req.clientId()));
        if (req.date() != null) {
            order.setDate(req.date());
        }
        Map<Long, Integer> wanted = mergeLines(req.details());

        // 1. Supprimer les lignes dont le produit n'est plus demandé
        for (OrderDetail d : new ArrayList<>(order.getDetails())) {
            if (!wanted.containsKey(d.getProduct().getId())) {
                order.removeDetail(d);
            }
        }
        // 2. Mettre à jour les quantités existantes ou ajouter les nouvelles lignes
        for (Map.Entry<Long, Integer> line : wanted.entrySet()) {
            Optional<OrderDetail> existing = findLine(order, line.getKey());
            if (existing.isPresent()) {
                existing.get().setQuantite(line.getValue());
            } else {
                order.addDetail(new OrderDetail(productService.getProduct(line.getKey()), line.getValue()));
            }
        }
        return OrderResponse.from(orderRepository.saveAndFlush(order));
    }

    public void delete(Long id) {
        orderRepository.delete(getOrder(id)); // les lignes sont supprimées en cascade
    }

    // ===================== Lignes de commande =====================

    @Transactional(readOnly = true)
    public List<OrderDetailResponse> findDetails(Long orderId) {
        return getOrder(orderId).getDetails().stream().map(OrderDetailResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse findDetail(Long orderId, Long detailId) {
        return OrderDetailResponse.from(getDetail(orderId, detailId));
    }

    /** Si le produit est déjà dans la commande, on augmente sa quantité. */
    public OrderDetailResponse addDetail(Long orderId, OrderDetailRequest req) {
        Order order = getOrder(orderId);
        Optional<OrderDetail> existing = findLine(order, req.productId());
        if (existing.isPresent()) {
            OrderDetail d = existing.get();
            d.setQuantite(d.getQuantite() + req.quantite());
            return OrderDetailResponse.from(d);
        }
        OrderDetail detail = new OrderDetail(productService.getProduct(req.productId()), req.quantite());
        order.addDetail(detail);
        // save() fait un merge : l'instance renvoyée porte les ids générés, pas « detail »
        Order saved = orderRepository.saveAndFlush(order);
        return OrderDetailResponse.from(findLine(saved, req.productId()).orElseThrow());
    }

    public OrderDetailResponse updateDetail(Long orderId, Long detailId, OrderDetailRequest req) {
        OrderDetail detail = getDetail(orderId, detailId);
        if (!detail.getProduct().getId().equals(req.productId())) {
            Order order = detail.getOrder();
            if (findLine(order, req.productId()).isPresent()) {
                throw new BusinessException("Ce produit est déjà présent dans la commande : modifiez plutôt sa ligne");
            }
            Product product = productService.getProduct(req.productId());
            detail.setProduct(product);
            detail.setPrix(product.getPrice()); // nouveau produit → prix actuel de ce produit
        }
        detail.setQuantite(req.quantite());
        return OrderDetailResponse.from(detail);
    }

    public void deleteDetail(Long orderId, Long detailId) {
        OrderDetail detail = getDetail(orderId, detailId);
        Order order = detail.getOrder();
        if (order.getDetails().size() <= 1) {
            throw new BusinessException("Une commande doit garder au moins une ligne : supprimez plutôt la commande");
        }
        order.removeDetail(detail);
    }

    // ===================== Outils =====================

    Order getOrder(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Commande", id));
    }

    private OrderDetail getDetail(Long orderId, Long detailId) {
        getOrder(orderId);
        return orderDetailRepository.findByIdAndOrderId(detailId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Ligne de commande", detailId));
    }

    private Optional<OrderDetail> findLine(Order order, Long productId) {
        return order.getDetails().stream().filter(d -> d.getProduct().getId().equals(productId)).findFirst();
    }

    /** Regroupe les lignes qui portent sur le même produit (ex. 2 + 1 chemises → 3). */
    private Map<Long, Integer> mergeLines(List<OrderDetailRequest> lines) {
        Map<Long, Integer> merged = new LinkedHashMap<>();
        for (OrderDetailRequest l : lines) {
            merged.merge(l.productId(), l.quantite(), Integer::sum);
        }
        return merged;
    }
}
