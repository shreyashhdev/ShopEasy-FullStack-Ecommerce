package com.shop.ecommerce.service;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.shop.ecommerce.exception.ApiException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/** All Razorpay-specific code lives here: creating orders and verifying signatures. */
@Service
public class RazorpayService {

    private final String keyId;
    private final String keySecret;

    public RazorpayService(@Value("${razorpay.key-id}") String keyId,
                           @Value("${razorpay.key-secret}") String keySecret) {
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    public String getKeyId() {
        return keyId;
    }

    /** Razorpay amounts are in the smallest currency unit: paise for INR (Rs 1 = 100 paise). */
    public long toPaise(BigDecimal rupees) {
        return rupees.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    /** Step 1 of payment: ask Razorpay to create an order and return its id (e.g. "order_Abc123"). */
    public String createOrder(BigDecimal amountInRupees, String receipt) {
        requireKeys();
        try {
            RazorpayClient client = new RazorpayClient(keyId, keySecret);
            JSONObject options = new JSONObject();
            options.put("amount", toPaise(amountInRupees));
            options.put("currency", "INR");
            options.put("receipt", receipt);
            com.razorpay.Order order = client.orders.create(options);
            String id = order.get("id");
            return id;
        } catch (RazorpayException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Could not create Razorpay order: " + e.getMessage());
        }
    }

    /**
     * Step 3 of payment: verify that the payment really came from Razorpay.
     * Razorpay signs "razorpay_order_id|razorpay_payment_id" with HMAC-SHA256 using your key SECRET.
     * Only someone who knows the secret (you + Razorpay) can produce a matching signature.
     */
    public boolean verifySignature(String razorpayOrderId, String razorpayPaymentId, String signature) {
        requireKeys();
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal((razorpayOrderId + "|" + razorpayPaymentId).getBytes(StandardCharsets.UTF_8));
            String expected = HexFormat.of().formatHex(hash);
            // constant-time comparison avoids timing attacks
            return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                                         signature.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }

    private void requireKeys() {
        if (keyId == null || keyId.isBlank() || keySecret == null || keySecret.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Razorpay is not configured. Set RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET in backend/.env");
        }
    }
}
