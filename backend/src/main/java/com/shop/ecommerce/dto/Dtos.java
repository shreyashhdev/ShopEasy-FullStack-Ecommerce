package com.shop.ecommerce.dto;

import com.shop.ecommerce.entity.CustomerOrder;
import com.shop.ecommerce.entity.Product;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * All request/response shapes in one file. DTOs keep entities (and password hashes)
 * out of the JSON we send to the browser.
 */
public final class Dtos {

    private Dtos() {}

    // ---------- Auth ----------
    public record RegisterRequest(
            @NotBlank(message = "Name is required") @Size(max = 100) String name,
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be 6-100 characters") String password) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            @NotBlank(message = "Password is required") String password) {}

    public record AuthResponse(String token, Long id, String name, String email, String role) {}

    // ---------- Products ----------
    public record ProductRequest(
            @NotBlank(message = "Name is required") @Size(max = 200) String name,
            @Size(max = 2000, message = "Description is too long") String description,
            @NotNull(message = "Price is required") @DecimalMin(value = "0.01", message = "Price must be at least 0.01") BigDecimal price,
            @Size(max = 500) String imageUrl,
            @NotBlank(message = "Category is required") @Size(max = 100) String category,
            @NotNull(message = "Stock is required") @Min(value = 0, message = "Stock cannot be negative") Integer stock) {}

    public record ProductResponse(Long id, String name, String description, BigDecimal price,
                                  String imageUrl, String category, int stock) {
        public static ProductResponse from(Product p) {
            return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                    p.getImageUrl(), p.getCategory(), p.getStock());
        }
    }

    // ---------- Cart ----------
    public record CartItemRequest(
            @NotNull(message = "productId is required") Long productId,
            @NotNull(message = "Quantity is required") @Min(value = 1, message = "Quantity must be at least 1") Integer quantity) {}

    public record QuantityRequest(
            @NotNull(message = "Quantity is required") @Min(value = 1, message = "Quantity must be at least 1") Integer quantity) {}

    public record CartItemResponse(Long id, ProductResponse product, int quantity, BigDecimal lineTotal) {}

    public record CartResponse(List<CartItemResponse> items, int totalItems, BigDecimal totalPrice) {}

    // ---------- Orders & payments ----------
    public record CheckoutRequest(
            @NotBlank(message = "Name is required") @Size(max = 100) String name,
            @NotBlank(message = "Phone is required")
            @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits") String phone,
            @NotBlank(message = "Address is required") @Size(max = 500) String address) {}

    /** What the browser needs to open the Razorpay popup. keyId is the PUBLIC key; the secret never leaves the server. */
    public record CheckoutResponse(Long orderId, String razorpayOrderId, long amount, String currency,
                                   String keyId, String customerName, String customerEmail) {}

    public record VerifyRequest(
            @NotNull Long orderId,
            @NotBlank String razorpayOrderId,
            @NotBlank String razorpayPaymentId,
            @NotBlank String razorpaySignature) {}

    public record FailureRequest(@NotNull Long orderId, String razorpayPaymentId, @Size(max = 500) String reason) {}

    public record OrderItemResponse(Long productId, String productName, BigDecimal unitPrice, int quantity) {}

    public record OrderResponse(Long id, BigDecimal totalAmount, String status, String razorpayOrderId,
                                String shippingName, String shippingPhone, String shippingAddress,
                                LocalDateTime createdAt, List<OrderItemResponse> items) {
        public static OrderResponse from(CustomerOrder o) {
            List<OrderItemResponse> items = o.getItems().stream()
                    .map(i -> new OrderItemResponse(i.getProductId(), i.getProductName(), i.getUnitPrice(), i.getQuantity()))
                    .toList();
            return new OrderResponse(o.getId(), o.getTotalAmount(), o.getStatus().name(), o.getRazorpayOrderId(),
                    o.getShippingName(), o.getShippingPhone(), o.getShippingAddress(), o.getCreatedAt(), items);
        }
    }
}
