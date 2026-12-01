package com.GameStore.ProductService.DTO;


import java.math.BigDecimal;

public record ProductSummary(Integer id, String name, BigDecimal price, Boolean productAvailable) {}
