package com.shop.ecommerce.controller;

import com.shop.ecommerce.dto.Dtos.CartItemRequest;
import com.shop.ecommerce.dto.Dtos.CartResponse;
import com.shop.ecommerce.dto.Dtos.QuantityRequest;
import com.shop.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Every endpoint works on the cart of the logged-in user (identified by the JWT). */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse get(Authentication auth) {
        return cartService.getCart(auth.getName());
    }

    @PostMapping("/items")
    public CartResponse add(Authentication auth, @Valid @RequestBody CartItemRequest request) {
        return cartService.addItem(auth.getName(), request);
    }

    @PutMapping("/items/{itemId}")
    public CartResponse updateQuantity(Authentication auth, @PathVariable Long itemId,
                                       @Valid @RequestBody QuantityRequest request) {
        return cartService.updateQuantity(auth.getName(), itemId, request.quantity());
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse remove(Authentication auth, @PathVariable Long itemId) {
        return cartService.removeItem(auth.getName(), itemId);
    }

    @DeleteMapping
    public CartResponse clear(Authentication auth) {
        return cartService.clear(auth.getName());
    }
}
