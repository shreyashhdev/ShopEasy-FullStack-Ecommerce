package com.shop.ecommerce.repository;

import com.shop.ecommerce.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    void deleteByProductId(Long productId);
}
