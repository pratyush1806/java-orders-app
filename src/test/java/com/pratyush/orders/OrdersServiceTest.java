package com.pratyush.orders;

import com.pratyush.orders.models.OrdersResponse;
import com.pratyush.orders.service.OrdersService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class OrdersServiceTest {
    private OrdersService ordersService;

    @BeforeEach
    void setUp() {
        ordersService = new OrdersService();
    }

    @Test
    void getAllOrders_shouldReturnNonNullResponse() {
        OrdersResponse response = ordersService.getAllOrders();
        assertNotNull(response);
    }
}
