package org.example.orderservice.service;


import feign.FeignException;
import org.example.orderservice.client.InventoryClient;
import org.example.orderservice.config.RabbitMQConfig;
import org.example.orderservice.dto.OrderEventDTO;
import org.example.orderservice.dto.OrderRequest;
import org.example.orderservice.entity.Order;
import org.example.orderservice.repository.OrderRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final RabbitTemplate rabbitTemplate;

    public OrderService(OrderRepository orderRepository, InventoryClient inventoryClient, RabbitTemplate rabbitTemplate) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public Order createOrder(OrderRequest request) {
        try {
            inventoryClient.reduceQuantity(request.getProductId(), request.getQuantity());
        } catch (FeignException.BadRequest ex) {
            throw new IllegalArgumentException("Sifariş yaradıla bilmədi: Stok kifayət etmir!");
        }

        Order order = new Order();
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setStatus("CREATED");
        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        OrderEventDTO eventDTO = new OrderEventDTO(savedOrder.getId(), savedOrder.getProductId(), savedOrder.getQuantity());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, eventDTO);

        return savedOrder;
    }
}
