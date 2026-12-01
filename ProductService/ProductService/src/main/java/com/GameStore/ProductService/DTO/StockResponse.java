package com.GameStore.ProductService.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockResponse(Integer Id , Integer stock, Boolean productAvailable) {

    }
