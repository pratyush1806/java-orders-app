package com.pratyush.orders;

import com.pratyush.orders.controller.OrdersController;
import com.pratyush.orders.models.OrdersResponse;
import com.pratyush.orders.service.OrdersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrdersController.class)
public class OrdersControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrdersService ordersService;

    @Test
    void health() throws Exception {
        mockMvc.perform(get("/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ok"))
            .andExpect(jsonPath("$.version").exists())
            .andExpect(jsonPath("$.uptime").isNumber());
    }

    @Test
    void getAllOrders() throws Exception {
        when(ordersService.getAllOrders()).thenReturn(new OrdersResponse(0, List.of()));

        mockMvc.perform(get("/api/orders"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.count").value(0));
    }

    @Test
    void getOrdersById() throws Exception {
        when(ordersService.getOrdersById("ORD-1001")).thenReturn(new OrdersResponse(1, List.of()));

        mockMvc.perform(get("/api/orders/ORD-1001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.count").value(1));
    }
}
