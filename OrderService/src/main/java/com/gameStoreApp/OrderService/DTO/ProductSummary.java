package com.gameStoreApp.OrderService.DTO;

import java.math.BigDecimal;

// Order Service mein
public record ProductSummary(Integer id, String name, BigDecimal price, Boolean productAvailable) {

}
