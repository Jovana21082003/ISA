package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.springsecurityexample.config.TranscodingQueueConfig;
import rs.ac.uns.ftn.springsecurityexample.dto.TranscodingJobMessage;
import rs.ac.uns.ftn.springsecurityexample.service.TranscodingPublisherService;

@Service
public class TranscodingPublisherServiceImpl implements TranscodingPublisherService {

    private final RabbitTemplate rabbitTemplate;

    public TranscodingPublisherServiceImpl(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(TranscodingJobMessage msg) {
        rabbitTemplate.convertAndSend(
                TranscodingQueueConfig.EXCHANGE,
                TranscodingQueueConfig.ROUTING_KEY,
                msg
        );
    }
}