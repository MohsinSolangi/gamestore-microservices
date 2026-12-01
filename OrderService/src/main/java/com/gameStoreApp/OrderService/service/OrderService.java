package com.gameStoreApp.OrderService.service;

import com.gameStoreApp.OrderService.DTO.*;
import com.gameStoreApp.OrderService.Enum.OrderStatus;
import com.gameStoreApp.OrderService.model.Order;
import com.gameStoreApp.OrderService.model.OrderItem;
import com.gameStoreApp.OrderService.repo.OrderRepository;
import com.gameStoreApp.OrderService.routing.ProductClient;
import feign.FeignException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service

public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    public OrderService(OrderRepository orderRepository, ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
    }

    @Transactional
    public OrderResponse createOrder(String userEmail, OrderRequest request) {

        // same product do baar aaye to quantity jama kar do
        Map<Integer, Integer> quantities = new LinkedHashMap<>();
        for (OrderItemRequest i : request.items()) {
            quantities.merge(i.productId(), i.quantity(), Integer::sum);
        }

        Order order = new Order();
        order.setUserEmail(userEmail);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Integer, Integer> e : quantities.entrySet()) {
            ProductSummary p = fetchProduct(e.getKey());

            if (!Boolean.TRUE.equals(p.productAvailable())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Product not available: " + p.name());
            }

            OrderItem item = new OrderItem();
            item.setProductId(p.id());
            item.setProductName(p.name());       // snapshot
            item.setUnitPrice(p.price());        // snapshot, price client se kabhi nahi
            item.setQuantity(e.getValue());
            order.addItem(item);

            total = total.add(p.price().multiply(BigDecimal.valueOf(e.getValue())));
        }

        order.setTotalAmount(total);
        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String userEmail) {
        return orderRepository.findByUserEmailOrderByCreatedAtDesc(userEmail)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id, String userEmail, boolean isAdmin) {
        return toResponse(findAccessibleOrder(id, userEmail, isAdmin));
    }

    @Transactional
    public OrderResponse cancelOrder(Long id, String userEmail, boolean isAdmin) {
        Order order = findAccessibleOrder(id, userEmail, isAdmin);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only CREATED orders can be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return toResponse(orderRepository.save(order));
    }

    // ---------- helpers ----------

    private Order findAccessibleOrder(Long id, String userEmail, boolean isAdmin) {
        Order order = orderRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        // doosre user ka order ho to 403 nahi, 404: order ke wajood ka pata hi na chale
        if (!isAdmin && !order.getUserEmail().equals(userEmail)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return order;
    }

    private ProductSummary fetchProduct(Integer productId) {
        try {
            return productClient.getSummary(productId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Product not found: " + productId);
        } catch (FeignException e) {   // Product Service down/timeout bhi yahin aata hai
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Product service unavailable, try again later");
        }
    }

    private OrderResponse toResponse(Order o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(i.getProductId(), i.getProductName(),
                        i.getUnitPrice(), i.getQuantity()))
                .toList();
        return new OrderResponse(o.getId(), o.getUserEmail(), o.getStatus(),
                o.getTotalAmount(), o.getCreatedAt(), items);
    }
}
