package com.shop.ecommerce.repository;

import com.shop.ecommerce.entity.CustomerOrder;
import com.shop.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findByUserOrderByCreatedAtDesc(User user);
}
