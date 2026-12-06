package sn.td.commande.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.td.commande.dto.ProductRequest;
import sn.td.commande.dto.ProductResponse;
import sn.td.commande.entity.Product;
import sn.td.commande.exception.BusinessException;
import sn.td.commande.exception.ResourceNotFoundException;
import sn.td.commande.repository.OrderDetailRepository;
import sn.td.commande.repository.ProductRepository;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderDetailRepository orderDetailRepository;

    public ProductService(ProductRepository productRepository, OrderDetailRepository orderDetailRepository) {
        this.productRepository = productRepository;
        this.orderDetailRepository = orderDetailRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(getProduct(id));
    }

    public ProductResponse create(ProductRequest req) {
        return ProductResponse.from(productRepository.save(new Product(req.name().trim(), req.price())));
    }

    /** Changer le prix ne modifie pas les commandes existantes (le prix est copié dans chaque ligne). */
    public ProductResponse update(Long id, ProductRequest req) {
        Product product = getProduct(id);
        product.setName(req.name().trim());
        product.setPrice(req.price());
        return ProductResponse.from(product);
    }

    public void delete(Long id) {
        Product product = getProduct(id);
        if (orderDetailRepository.existsByProductId(id)) {
            throw new BusinessException("Impossible de supprimer ce produit : il figure dans des commandes");
        }
        productRepository.delete(product);
    }

    Product getProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Produit", id));
    }
}
