package com.ssafy.petcarebox.controller;

import com.ssafy.petcarebox.dto.CreateOrderRequest;
import com.ssafy.petcarebox.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Object create(@RequestBody @Valid CreateOrderRequest req) {
        return orderService.create(req);
    }

    @GetMapping
    public Object listByUser(@RequestParam("userId") String userId) {
        return orderService.listByUser(userId);
    }

    @GetMapping("/{orderId}")
    public Object detail(@PathVariable("orderId") long orderId) {
        return orderService.detail(orderId);
    }
}
