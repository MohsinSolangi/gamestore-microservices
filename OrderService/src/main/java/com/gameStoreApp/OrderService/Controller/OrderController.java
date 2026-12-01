package com.gameStoreApp.OrderService.Controller;

import com.gameStoreApp.OrderService.DTO.OrderRequest;
import com.gameStoreApp.OrderService.DTO.OrderResponse;
import com.gameStoreApp.OrderService.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/orders")
public class OrderController {

    final private OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    public ResponseEntity<OrderResponse> create(@RequestHeader("X-User-Name") String email,
                                                @Valid @RequestBody OrderRequest request) {
        System.out.println("email header = " + email);   // temporary, test ke baad hata dein
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.createOrder(email, request));
    }
    @GetMapping("/myOrders")
    public List<OrderResponse> myOrders (@RequestHeader("X-User-Name") String email) {
        return orderService.getMyOrders(email);
    }
    @GetMapping("/{id}")
    public OrderResponse getOrderById (@RequestHeader("X-User-Name") String email,
                                       @RequestHeader("X-User-Roles")  String roles ,
                                       @PathVariable Long id) {

        return orderService.getOrder(id,email, roles.contains("ROLE_ADMIN"));
    }

    @PutMapping("/{id}/cancel")
    public OrderResponse cancel (@PathVariable Long id , @RequestHeader("X-User-Name") String userName , @RequestHeader("X-User-Roles") String roles) {
        return  orderService.cancelOrder(id, userName, roles.contains("ROLE_ADMIN"));

    }
}
