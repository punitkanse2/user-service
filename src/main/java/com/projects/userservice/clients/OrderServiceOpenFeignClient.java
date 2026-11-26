package com.projects.userservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.projects.userservice.dto.OrderRequestDto;

@FeignClient(name = "order-service", path = "/orders")
public interface OrderServiceOpenFeignClient {

	@GetMapping("/core/helloOrders")
	String helloOrders();
	
	@PostMapping("/core/createorder")
	ResponseEntity<OrderRequestDto> createOrder(@RequestBody OrderRequestDto orderRequestDto);
	 
	@GetMapping("/core/{id}")
	ResponseEntity<OrderRequestDto> getOrderById(@PathVariable Long id);

}