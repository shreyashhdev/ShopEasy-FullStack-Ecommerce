package com.shop.ecommerce.config;

import com.shop.ecommerce.entity.Product;
import com.shop.ecommerce.entity.Role;
import com.shop.ecommerce.entity.User;
import com.shop.ecommerce.repository.ProductRepository;
import com.shop.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Runs once at startup: creates an admin user and sample products if the tables are empty. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(UserRepository userRepository, ProductRepository productRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.admin.email}") String adminEmail,
                      @Value("${app.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setName("Store Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }

        if (productRepository.count() == 0) {
            productRepository.saveAll(List.of(
                p("Wireless Headphones", "Over-ear Bluetooth headphones with active noise cancellation and 30-hour battery life.", "2499.00", "Electronics", 25),
                p("Smart Watch", "Fitness smartwatch with heart-rate monitor, GPS and a bright AMOLED display.", "3999.00", "Electronics", 15),
                p("Bluetooth Speaker", "Portable waterproof speaker with deep bass and 12-hour playtime.", "1799.00", "Electronics", 40),
                p("Mechanical Keyboard", "Compact 75% mechanical keyboard with hot-swappable switches and RGB lighting.", "3299.00", "Electronics", 18),
                p("Running Shoes", "Lightweight breathable running shoes with cushioned soles for daily training.", "2799.00", "Fashion", 30),
                p("Denim Jacket", "Classic fit denim jacket made from durable, soft-washed cotton.", "1999.00", "Fashion", 22),
                p("Leather Backpack", "Water-resistant 20L backpack with a padded laptop compartment.", "2299.00", "Fashion", 12),
                p("Ceramic Coffee Mug Set", "Set of 4 handcrafted ceramic mugs, microwave and dishwasher safe.", "799.00", "Home", 50),
                p("LED Desk Lamp", "Adjustable desk lamp with 3 colour modes and USB charging port.", "999.00", "Home", 35),
                p("Yoga Mat", "Non-slip 6mm eco-friendly yoga mat with carrying strap.", "699.00", "Sports", 60),
                p("Clean Code (Book)", "A handbook of agile software craftsmanship by Robert C. Martin.", "549.00", "Books", 45),
                p("Effective Java (Book)", "Best practices for the Java platform by Joshua Bloch.", "649.00", "Books", 3)
            ));
        }
    }

    private Product p(String name, String description, String price, String category, int stock) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setCategory(category);
        product.setStock(stock);
        // placehold.co draws an image with the product name, so there are no broken links.
        product.setImageUrl("https://placehold.co/600x450/e0e7ff/4338ca/png?text=" + name.replace(" ", "+"));
        return product;
    }
}
