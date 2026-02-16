package rs.ac.uns.ftn.springsecurityexample.config;


import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class TranscodingQueueConfig {

    public static final String EXCHANGE = "transcoding.exchange";
    public static final String QUEUE = "transcoding.jobs";
    public static final String ROUTING_KEY = "transcoding.job";

    @Bean
    public DirectExchange transcodingExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue transcodingQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding transcodingBinding(Queue transcodingQueue, DirectExchange transcodingExchange) {
        return BindingBuilder.bind(transcodingQueue).to(transcodingExchange).with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory cf, MessageConverter converter) {
        RabbitTemplate t = new RabbitTemplate(cf);
        t.setMessageConverter(converter);
        return t;
    }
}