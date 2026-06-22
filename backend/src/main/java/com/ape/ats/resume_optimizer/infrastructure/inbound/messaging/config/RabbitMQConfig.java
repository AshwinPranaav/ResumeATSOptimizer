package com.ape.ats.resume_optimizer.infrastructure.inbound.messaging.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // --- 1. Constants (To prevent typo bugs in bindings) ---
    public static final String MAIN_QUEUE = "resume.optimization.queue";
    public static final String MAIN_EXCHANGE = "ats.exchange";
    public static final String MAIN_ROUTING_KEY = "optimize.key";

    public static final String DLQ = "resume.dlq";
    public static final String DLX = "ats.dlx";
    public static final String DLQ_ROUTING_KEY = "dlq.key";

    // --- 2. Dead Letter Infrastructure ---

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX);
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with(DLQ_ROUTING_KEY);
    }

    // --- 3. Main Infrastructure (With DLX Wiring) ---

    @Bean
    public Queue mainQueue() {
        return QueueBuilder.durable(MAIN_QUEUE)
                // This is the magic: Tell the main queue where to throw failed messages
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public DirectExchange mainExchange() {
        return new DirectExchange(MAIN_EXCHANGE);
    }

    @Bean
    public Binding mainBinding() {
        return BindingBuilder.bind(mainQueue())
                .to(mainExchange())
                .with(MAIN_ROUTING_KEY);
    }

    // --- 4. Message Converter (For JSON Serialization) ---

    @Bean
    public MessageConverter jsonMessageConverter() {
        // This allows Spring to automatically convert your Java DTOs into JSON 
        // before putting them on the RabbitMQ queue, and vice-versa when consuming.
        return new JacksonJsonMessageConverter();
    }
}