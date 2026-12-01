package com.gameStoreApp.OrderService.routing;

import com.gameStoreApp.OrderService.DTO.ProductSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PRODUCTSERVICE")
public interface ProductClient {
    @GetMapping("/api/product/{id}/summary")
    ProductSummary getSummary(@PathVariable("id") Integer id);
}
