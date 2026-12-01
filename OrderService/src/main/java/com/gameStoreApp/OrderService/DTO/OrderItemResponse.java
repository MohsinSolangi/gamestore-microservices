package com.gameStoreApp.OrderService.DTO;

import java.math.BigDecimal;

public record OrderItemResponse(Integer productId, String productName, BigDecimal unitPrice, Integer quantity) {}
