package com.example.order_service.controller;
import com.example.order_service.entity.Order;
import com.example.order_service.repository.OrderRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController

@RequestMapping("/api/orders")
public class OrderController {

    private OrderRepository repo;
    private RestTemplate restTemplate;

    @Value("${product.base-url}")
    private String productBaseUrl;

    public OrderController(OrderRepository repo, RestTemplate restTemplate) {
        this.repo = repo;
        this.restTemplate = restTemplate;
    }


    @PostMapping
    public ResponseEntity<Order> create(@RequestParam Long productId, @RequestParam Integer quantity) {
        ProductDto p = restTemplate.getForObject(productBaseUrl + "/" + productId, ProductDto.class);
        if (p == null || p.stock == null || p.stock < quantity) {
            return ResponseEntity.badRequest().build();
        }
        Order o = new Order();
        o.setProductId(productId);
        o.setQuantity(quantity);
        o.setTotal(p.price * quantity);
        return ResponseEntity.ok(repo.save(o));
    }

    @GetMapping
    public ResponseEntity<?> all() { return ResponseEntity.ok(repo.findAll()); }

    static class ProductDto { public Long id; public String name; public Integer stock; public Double price; }
}