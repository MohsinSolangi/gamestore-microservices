package com.gameStoreApp.OrderService.DTO;

import com.gameStoreApp.OrderService.Enum.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, String userEmail, OrderStatus status, BigDecimal totalAmount,
                            LocalDateTime createdAt, List<OrderItemResponse> items) {}
