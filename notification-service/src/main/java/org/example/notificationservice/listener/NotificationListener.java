package org.example.notificationservice.listener;

import org.example.notificationservice.config.RabbitMQConfig;
import org.example.notificationservice.dto.OrderEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);


    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void receiveMessage(OrderEventDTO orderEvent) {


        log.info("Sifariş alındı: ID={}, Product ID={}, Quantity={}",
                orderEvent.getOrderId(),
                orderEvent.getProductId(),
                orderEvent.getQuantity());
    }
}
