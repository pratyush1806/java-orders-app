package com.pratyush.orders.controller;

import com.pratyush.orders.models.Health;
import com.pratyush.orders.models.OrdersResponse;
import com.pratyush.orders.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;

@RestController
public class OrdersController {
    @Value("${app.version}")
    private String version;

    @Autowired
    OrdersService ordersService;

    @GetMapping("/health")
    public Health health() {
        long uptimeMillis = ManagementFactory.getRuntimeMXBean().getUptime();
        return new Health("ok", version, uptimeMillis/1000);
    }

    @GetMapping("/api/orders")
    public OrdersResponse getAllOrders() {
        return ordersService.getAllOrders();
    }

    @GetMapping("/api/orders/{id}")
    public OrdersResponse getOrdersById(@PathVariable String id) {
        return ordersService.getOrdersById(id);
    }
}
