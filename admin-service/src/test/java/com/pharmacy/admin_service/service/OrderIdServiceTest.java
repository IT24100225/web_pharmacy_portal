package com.pharmacy.admin_service.service;

import com.pharmacy.admin_service.Repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderIdServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderIdService orderIdService;

    @Test
    void testGenerateNextOrderId_FirstOrderOfDay() {
        // Given
        when(orderRepository.findMaxOrderNumberForDate(anyString())).thenReturn(null);

        // When
        String orderId = orderIdService.generateNextOrderId();

        // Then
        assertNotNull(orderId);
        assertTrue(orderId.startsWith("ORD-"));
        assertTrue(orderId.matches("ORD-\\d{8}-0001"));
    }

    @Test
    void testGenerateNextOrderId_SubsequentOrderOfDay() {
        // Given
        when(orderRepository.findMaxOrderNumberForDate(anyString())).thenReturn(5L);

        // When
        String orderId = orderIdService.generateNextOrderId();

        // Then
        assertNotNull(orderId);
        assertTrue(orderId.startsWith("ORD-"));
        assertTrue(orderId.matches("ORD-\\d{8}-0006"));
    }
}
