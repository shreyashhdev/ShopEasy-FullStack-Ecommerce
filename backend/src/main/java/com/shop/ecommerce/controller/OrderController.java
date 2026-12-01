package com.shop.ecommerce.controller;

import com.shop.ecommerce.dto.Dtos.CheckoutRequest;
import com.shop.ecommerce.dto.Dtos.CheckoutResponse;
import com.shop.ecommerce.dto.Dtos.FailureRequest;
import com.shop.ecommerce.dto.Dtos.OrderResponse;
import com.shop.ecommerce.dto.Dtos.VerifyRequest;
import com.shop.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Creates our order + the Razorpay order. */
    @PostMapping("/checkout")
    public CheckoutResponse checkout(Authentication auth, @Valid @RequestBody CheckoutRequest request) {
        return orderService.checkout(auth.getName(), request);
    }

    /** Called by the browser after a successful payment; the signature is verified here. */
    @PostMapping("/verify")
    public OrderResponse verify(Authentication auth, @Valid @RequestBody VerifyRequest request) {
        return orderService.verifyPayment(auth.getName(), request);
    }

    /** Called by the browser when Razorpay reports a failed payment attempt. */
    @PostMapping("/failure")
    public ResponseEntity<Void> failure(Authentication auth, @Valid @RequestBody FailureRequest request) {
        orderService.recordFailure(auth.getName(), request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<OrderResponse> myOrders(Authentication auth) {
        return orderService.myOrders(auth.getName());
    }

    @GetMapping("/{id}")
    public OrderResponse get(Authentication auth, @PathVariable Long id) {
        return orderService.getOrder(auth.getName(), id);
    }
}
