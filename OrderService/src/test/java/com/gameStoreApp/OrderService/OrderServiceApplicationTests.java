package com.gameStoreApp.OrderService;

import com.gameStoreApp.OrderService.DTO.OrderItemRequest;
import com.gameStoreApp.OrderService.DTO.OrderRequest;
import com.gameStoreApp.OrderService.DTO.OrderResponse;
import com.gameStoreApp.OrderService.DTO.ProductSummary;
import com.gameStoreApp.OrderService.routing.ProductClient;
import com.gameStoreApp.OrderService.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OrderServiceTest {

	@Autowired
    ProductClient productClient;
	@Autowired
    OrderService orderService;

	@Test
	void feignFetchesProductSummary() {
		ProductSummary p = productClient.getSummary(1);
		assertThat(p.name()).isEqualTo("Elden Ring");
	}

	@Test
	void createOrderCalculatesTotal() {
		OrderRequest req = new OrderRequest(List.of(new OrderItemRequest(1, 2)));
		OrderResponse res = orderService.createOrder("test@example.com", req);

		assertThat(res.totalAmount()).isEqualByComparingTo("109.98");
		assertThat(res.items()).hasSize(1);
	}
}
