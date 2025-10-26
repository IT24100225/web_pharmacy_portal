package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.entity.Order;
import com.pharmacy.admin_service.model.Delivery;
import com.pharmacy.admin_service.service.OrderService;
import com.pharmacy.admin_service.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DeliveryService deliveryService;

    @GetMapping("/orders")
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/deliveries")
    public List<Delivery> getAllDeliveries() {
        return deliveryService.getAllDeliveries();
    }

    @GetMapping("/test")
    public String test() {
        return "API is working!";
    }
}
