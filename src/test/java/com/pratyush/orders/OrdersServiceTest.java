package com.pratyush.orders;

import com.pratyush.orders.models.OrdersResponse;
import com.pratyush.orders.repository.OrdersRepository;
import com.pratyush.orders.service.OrdersService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class OrdersServiceTest {
    @Mock
    private OrdersRepository ordersRepository;

    @InjectMocks
    private OrdersService ordersService;

    @Test
    void getAllOrders_shouldReturnNonNullResponse() {
        OrdersResponse response = ordersService.getAllOrders();
        assertNotNull(response);
    }
}
