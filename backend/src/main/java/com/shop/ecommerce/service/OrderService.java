package com.shop.ecommerce.service;

import com.shop.ecommerce.dto.Dtos.CheckoutRequest;
import com.shop.ecommerce.dto.Dtos.CheckoutResponse;
import com.shop.ecommerce.dto.Dtos.FailureRequest;
import com.shop.ecommerce.dto.Dtos.OrderResponse;
import com.shop.ecommerce.dto.Dtos.VerifyRequest;
import com.shop.ecommerce.entity.*;
import com.shop.ecommerce.exception.ApiException;
import com.shop.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Payment flow:
 *  1. checkout()  -> save order (CREATED) + create Razorpay order, return details to the browser
 *  2. browser opens Razorpay popup, user pays
 *  3. verifyPayment() -> check the HMAC signature on the server, then mark order PAID
 *  (recordFailure() stores a failed attempt)
 */
@Service
public class OrderService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final RazorpayService razorpayService;

    public OrderService(UserRepository userRepository, CartRepository cartRepository,
                        OrderRepository orderRepository, PaymentRepository paymentRepository,
                        ProductRepository productRepository, RazorpayService razorpayService) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.productRepository = productRepository;
        this.razorpayService = razorpayService;
    }

    @Transactional
    public CheckoutResponse checkout(String email, CheckoutRequest req) {
        User user = findUser(email);
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> ApiException.badRequest("Your cart is empty"));
        if (cart.getItems().isEmpty()) {
            throw ApiException.badRequest("Your cart is empty");
        }

        CustomerOrder order = new CustomerOrder();
        order.setUser(user);
        order.setShippingName(req.name().trim());
        order.setShippingPhone(req.phone());
        order.setShippingAddress(req.address().trim());

        // The total is ALWAYS calculated on the server from DB prices - never trusted from the browser.
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            if (cartItem.getQuantity() > product.getStock()) {
                throw ApiException.badRequest("Not enough stock for " + product.getName());
            }
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(cartItem.getQuantity());
            order.getItems().add(item);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }
        order.setTotalAmount(total);
        CustomerOrder saved = orderRepository.save(order); // gets its id

        // If Razorpay fails (e.g. wrong keys) an exception is thrown and the whole transaction rolls back.
        String razorpayOrderId = razorpayService.createOrder(total, "order_" + saved.getId());
        saved.setRazorpayOrderId(razorpayOrderId);

        return new CheckoutResponse(saved.getId(), razorpayOrderId, razorpayService.toPaise(total), "INR",
                razorpayService.getKeyId(), user.getName(), user.getEmail());
    }

    /** noRollbackFor: when the signature is invalid we still want to save the FAILED status before throwing. */
    @Transactional(noRollbackFor = ApiException.class)
    public OrderResponse verifyPayment(String email, VerifyRequest req) {
        CustomerOrder order = findOwnedOrder(email, req.orderId());

        if (order.getStatus() == OrderStatus.PAID) {
            return OrderResponse.from(order); // already verified (e.g. double click) - idempotent
        }
        // The Razorpay order id from the browser must be the one WE created for this order.
        // Otherwise someone could pay a cheap Razorpay order and claim an expensive one.
        if (!req.razorpayOrderId().equals(order.getRazorpayOrderId())) {
            throw ApiException.badRequest("Payment does not belong to this order");
        }

        Payment payment = paymentRepository.findByOrderId(order.getId()).orElseGet(() -> {
            Payment p = new Payment();
            p.setOrder(order);
            return p;
        });
        payment.setRazorpayOrderId(req.razorpayOrderId());
        payment.setRazorpayPaymentId(req.razorpayPaymentId());
        payment.setRazorpaySignature(req.razorpaySignature());

        boolean valid = razorpayService.verifySignature(req.razorpayOrderId(), req.razorpayPaymentId(), req.razorpaySignature());
        if (!valid) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Signature verification failed");
            paymentRepository.save(payment);
            order.setStatus(OrderStatus.FAILED);
            throw ApiException.badRequest("Payment verification failed");
        }

        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setFailureReason(null);
        paymentRepository.save(payment);
        order.setStatus(OrderStatus.PAID);

        // Reduce stock and empty the cart only after money is confirmed.
        for (OrderItem item : order.getItems()) {
            productRepository.findById(item.getProductId())
                    .ifPresent(p -> p.setStock(Math.max(0, p.getStock() - item.getQuantity())));
        }
        cartRepository.findByUser(order.getUser()).ifPresent(cart -> cart.getItems().clear());

        return OrderResponse.from(order);
    }

    @Transactional
    public void recordFailure(String email, FailureRequest req) {
        CustomerOrder order = findOwnedOrder(email, req.orderId());
        if (order.getStatus() == OrderStatus.PAID) {
            return; // never downgrade a paid order
        }
        order.setStatus(OrderStatus.FAILED);

        Payment payment = paymentRepository.findByOrderId(order.getId()).orElseGet(() -> {
            Payment p = new Payment();
            p.setOrder(order);
            return p;
        });
        payment.setRazorpayOrderId(order.getRazorpayOrderId());
        payment.setRazorpayPaymentId(req.razorpayPaymentId());
        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason(req.reason());
        paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> myOrders(String email) {
        return orderRepository.findByUserOrderByCreatedAtDesc(findUser(email)).stream()
                .map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(String email, Long id) {
        return OrderResponse.from(findOwnedOrder(email, id));
    }

    // ---------- helpers ----------

    private User findUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> ApiException.notFound("User not found"));
    }

    /** Users can only see/pay their own orders; anything else looks like "not found". */
    private CustomerOrder findOwnedOrder(String email, Long id) {
        CustomerOrder order = orderRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (!order.getUser().getEmail().equals(email)) {
            throw ApiException.notFound("Order not found");
        }
        return order;
    }
}
