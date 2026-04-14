package com.example.concairge.common.config;

import com.example.concairge.common.constants.Constants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class RabbitMQConfig {

    @Value("${RABBITMQ_HOST:${spring.rabbitmq.host:localhost}}")
    private String rabbitHost;

    @Value("${RABBITMQ_PORT:${spring.rabbitmq.port:5672}}")
    private int rabbitPort;

    @Value("${RABBITMQ_USER:${RABBITMQ_USERNAME:${spring.rabbitmq.username:concairge}}}")
    private String rabbitUsername;

    @Value("${RABBITMQ_PASSWORD:${spring.rabbitmq.password:concairge}}")
    private String rabbitPassword;

    @Value("${RABBITMQ_VHOST:${spring.rabbitmq.virtual-host:/}}")
    private String rabbitVirtualHost;

    @Bean
    @Primary
    public ConnectionFactory rabbitConnectionFactory() {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory(rabbitHost, rabbitPort);
        connectionFactory.setUsername(rabbitUsername);
        connectionFactory.setPassword(rabbitPassword);
        connectionFactory.setVirtualHost(rabbitVirtualHost);
        return connectionFactory;
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    // Exchanges
    @Bean
    public TopicExchange bookingExchange() {
        return new TopicExchange(Constants.EXCHANGE_BOOKING);
    }

    @Bean
    public TopicExchange paymentExchange() {
        return new TopicExchange(Constants.EXCHANGE_PAYMENT);
    }

    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(Constants.EXCHANGE_NOTIFICATION);
    }

    // Queues
    @Bean
    public Queue bookingCreatedQueue() {
        return new Queue(Constants.QUEUE_BOOKING_CREATED, true);
    }

    @Bean
    public Queue bookingApprovedQueue() {
        return new Queue(Constants.QUEUE_BOOKING_APPROVED, true);
    }

    @Bean
    public Queue bookingRejectedQueue() {
        return new Queue(Constants.QUEUE_BOOKING_REJECTED, true);
    }

    @Bean
    public Queue paymentCreatedQueue() {
        return new Queue(Constants.QUEUE_PAYMENT_CREATED, true);
    }

    @Bean
    public Queue paymentApprovedQueue() {
        return new Queue(Constants.QUEUE_PAYMENT_APPROVED, true);
    }

    @Bean
    public Queue paymentRejectedQueue() {
        return new Queue(Constants.QUEUE_PAYMENT_REJECTED, true);
    }

    @Bean
    public Queue paymentRefundQueue() {
        return new Queue(Constants.QUEUE_PAYMENT_REFUND, true);
    }

    @Bean
    public Queue notificationEmailQueue() {
        return new Queue(Constants.QUEUE_NOTIFICATION_EMAIL, true);
    }

    @Bean
    public Queue notificationAdminQueue() {
        return new Queue(Constants.QUEUE_NOTIFICATION_ADMIN, true);
    }

    // Bindings
    @Bean
    public Binding bookingCreatedBinding() {
        return BindingBuilder.bind(bookingCreatedQueue()).to(bookingExchange()).with("booking.created");
    }

    @Bean
    public Binding bookingApprovedBinding() {
        return BindingBuilder.bind(bookingApprovedQueue()).to(bookingExchange()).with("booking.approved");
    }

    @Bean
    public Binding bookingRejectedBinding() {
        return BindingBuilder.bind(bookingRejectedQueue()).to(bookingExchange()).with("booking.rejected");
    }

    @Bean
    public Binding paymentCreatedBinding() {
        return BindingBuilder.bind(paymentCreatedQueue()).to(paymentExchange()).with("payment.created");
    }

    @Bean
    public Binding paymentApprovedBinding() {
        return BindingBuilder.bind(paymentApprovedQueue()).to(paymentExchange()).with("payment.approved");
    }

    @Bean
    public Binding paymentRejectedBinding() {
        return BindingBuilder.bind(paymentRejectedQueue()).to(paymentExchange()).with("payment.rejected");
    }

    @Bean
    public Binding paymentRefundBinding() {
        return BindingBuilder.bind(paymentRefundQueue()).to(paymentExchange()).with("payment.refund");
    }

    @Bean
    public Binding notificationEmailBinding() {
        return BindingBuilder.bind(notificationEmailQueue()).to(notificationExchange()).with("notification.email");
    }

    @Bean
    public Binding notificationAdminBinding() {
        return BindingBuilder.bind(notificationAdminQueue()).to(notificationExchange()).with("notification.admin");
    }
}
