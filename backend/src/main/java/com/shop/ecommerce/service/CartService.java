package com.shop.ecommerce.service;

import com.shop.ecommerce.dto.Dtos.CartItemRequest;
import com.shop.ecommerce.dto.Dtos.CartItemResponse;
import com.shop.ecommerce.dto.Dtos.CartResponse;
import com.shop.ecommerce.dto.Dtos.ProductResponse;
import com.shop.ecommerce.entity.Cart;
import com.shop.ecommerce.entity.CartItem;
import com.shop.ecommerce.entity.Product;
import com.shop.ecommerce.entity.User;
import com.shop.ecommerce.exception.ApiException;
import com.shop.ecommerce.repository.CartItemRepository;
import com.shop.ecommerce.repository.CartRepository;
import com.shop.ecommerce.repository.ProductRepository;
import com.shop.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public CartService(UserRepository userRepository, ProductRepository productRepository,
                       CartRepository cartRepository, CartItemRepository cartItemRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional
    public CartResponse getCart(String email) {
        return toResponse(getOrCreateCart(email));
    }

    @Transactional
    public CartResponse addItem(String email, CartItemRequest req) {
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> ApiException.notFound("Product not found"));
        Cart cart = getOrCreateCart(email);

        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst().orElse(null);

        int newQuantity = (existing == null ? 0 : existing.getQuantity()) + req.quantity();
        checkStock(product, newQuantity);

        if (existing == null) {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(newQuantity);
            cart.getItems().add(item);
            cartItemRepository.save(item);
        } else {
            existing.setQuantity(newQuantity);
        }
        return toResponse(cart);
    }

    @Transactional
    public CartResponse updateQuantity(String email, Long itemId, int quantity) {
        Cart cart = getOrCreateCart(email);
        CartItem item = findItem(cart, itemId);
        checkStock(item.getProduct(), quantity);
        item.setQuantity(quantity);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(String email, Long itemId) {
        Cart cart = getOrCreateCart(email);
        CartItem item = findItem(cart, itemId);
        cart.getItems().remove(item); // orphanRemoval deletes the row
        return toResponse(cart);
    }

    @Transactional
    public CartResponse clear(String email) {
        Cart cart = getOrCreateCart(email);
        cart.getItems().clear();
        return toResponse(cart);
    }

    // ---------- helpers ----------

    private Cart getOrCreateCart(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });
    }

    /** Only items in the caller's own cart can be touched, so users can't edit each other's carts. */
    private CartItem findItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Cart item not found"));
    }

    private void checkStock(Product product, int quantity) {
        if (quantity > product.getStock()) {
            throw ApiException.badRequest("Only " + product.getStock() + " unit(s) of " + product.getName() + " in stock");
        }
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(i -> new CartItemResponse(i.getId(), ProductResponse.from(i.getProduct()), i.getQuantity(),
                        i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();
        int totalItems = items.stream().mapToInt(CartItemResponse::quantity).sum();
        BigDecimal total = items.stream().map(CartItemResponse::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(items, totalItems, total);
    }
}
