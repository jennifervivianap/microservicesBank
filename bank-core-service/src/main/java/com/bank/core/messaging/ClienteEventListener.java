package com.bank.core.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/** Consumes client lifecycle events emitted by bank-customer-service. */
@Component
public class ClienteEventListener {
    @Bean
    Queue clientesEventsQueue() { return new Queue("clientes.events", true); }
    @RabbitListener(queues = "clientes.events")
    public void consumirEvento(String event) {
        // The listener establishes the asynchronous integration boundary. Account ownership
        // remains in this service; client changes are received independently of HTTP calls.
    }

}
