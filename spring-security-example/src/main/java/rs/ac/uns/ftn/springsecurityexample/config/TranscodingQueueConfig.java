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

    // Video upload event queues for performance testing
    public static final String VIDEO_UPLOAD_QUEUE = "video.upload.queue";
    public static final String VIDEO_UPLOAD_JSON_QUEUE = "video.upload.json.queue";
    public static final String VIDEO_UPLOAD_PROTOBUF_QUEUE = "video.upload.protobuf.queue";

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

    // Video upload event queue beans
    @Bean
    public Queue videoUploadQueue() {
        return QueueBuilder.durable(VIDEO_UPLOAD_QUEUE).build();
    }

    @Bean
    public Queue videoUploadJsonQueue() {
        return QueueBuilder.durable(VIDEO_UPLOAD_JSON_QUEUE).build();
    }

    @Bean
    public Queue videoUploadProtobufQueue() {
        return QueueBuilder.durable(VIDEO_UPLOAD_PROTOBUF_QUEUE).build();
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