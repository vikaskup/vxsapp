package com.vxscom.controller;

import com.vxscom.dto.OrderRequest;
import com.vxscom.dto.OrderResponse;
import com.vxscom.model.Order;
import com.vxscom.repository.OrderRepository;
import com.vxscom.service.OrderSagaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository repository;
    private final OrderSagaService orderSagaService;

    public OrderController(OrderRepository repository, OrderSagaService orderSagaService) {
        this.repository = repository;
        this.orderSagaService = orderSagaService;
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return repository.findAll();
    }

    @PostMapping
    public Order createOrder(@RequestBody Order order) {
        return repository.save(order);
    }

    @PostMapping("/saga")
    public CompletableFuture<OrderResponse> placeOrderSaga(@RequestBody OrderRequest orderRequest) {
        return orderSagaService.placeOrder(orderRequest);
    }
}
