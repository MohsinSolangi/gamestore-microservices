package com.gameStoreApp.OrderService.repo;

import com.gameStoreApp.OrderService.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserEmailOrderByCreatedAtDesc(String userEmail);   // field ka naam `userEmail` hi hona chahiye
}
