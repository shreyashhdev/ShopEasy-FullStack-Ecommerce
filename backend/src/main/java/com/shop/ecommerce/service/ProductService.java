package com.shop.ecommerce.service;

import com.shop.ecommerce.dto.Dtos.ProductRequest;
import com.shop.ecommerce.dto.Dtos.ProductResponse;
import com.shop.ecommerce.entity.Product;
import com.shop.ecommerce.exception.ApiException;
import com.shop.ecommerce.repository.CartItemRepository;
import com.shop.ecommerce.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    public ProductService(ProductRepository productRepository, CartItemRepository cartItemRepository) {
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
    }

    /** Search + filter + sort. Every filter is optional. */
    @Transactional(readOnly = true)
    public List<ProductResponse> search(String text, String category, BigDecimal minPrice,
                                        BigDecimal maxPrice, String sort) {
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (text != null && !text.isBlank()) {
                String like = "%" + text.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort order = switch (sort == null ? "" : sort) {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            default -> Sort.by("id").descending(); // newest first
        };
        return productRepository.findAll(spec, order).stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<String> categories() {
        return productRepository.findAllCategories();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return ProductResponse.from(find(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {
        Product product = new Product();
        apply(product, req);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        Product product = find(id);
        apply(product, req);
        return ProductResponse.from(product); // managed entity: changes are saved on commit
    }

    @Transactional
    public void delete(Long id) {
        Product product = find(id);
        cartItemRepository.deleteByProductId(id); // remove it from every cart first (foreign key)
        productRepository.delete(product);
    }

    private Product find(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Product not found"));
    }

    private void apply(Product product, ProductRequest req) {
        product.setName(req.name().trim());
        product.setDescription(req.description());
        product.setPrice(req.price());
        product.setImageUrl(req.imageUrl() == null || req.imageUrl().isBlank() ? null : req.imageUrl().trim());
        product.setCategory(req.category().trim());
        product.setStock(req.stock());
    }
}
