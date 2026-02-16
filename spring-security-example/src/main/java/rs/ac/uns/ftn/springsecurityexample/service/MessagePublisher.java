package rs.ac.uns.ftn.springsecurityexample.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.springsecurityexample.config.TranscodingQueueConfig;
import rs.ac.uns.ftn.springsecurityexample.dto.UploadEvent;
import rs.ac.uns.ftn.springsecurityexample.model.Post;

@Service
public class MessagePublisher {
    private static final Logger logger = LoggerFactory.getLogger(MessagePublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final JsonMessageSerializer jsonSerializer;
    private final ProtobufMessageSerializer protobufSerializer;

    public MessagePublisher(RabbitTemplate rabbitTemplate,
                           JsonMessageSerializer jsonSerializer,
                           ProtobufMessageSerializer protobufSerializer) {
        this.rabbitTemplate = rabbitTemplate;
        this.jsonSerializer = jsonSerializer;
        this.protobufSerializer = protobufSerializer;
    }

    /**
     * Publish video upload event to RabbitMQ queue in JSON format
     */
    public void publishVideoUploadJson(Post post) {
        try {
            UploadEvent event = convertPostToUploadEvent(post);
            byte[] data = jsonSerializer.serialize(event);

            rabbitTemplate.convertAndSend(TranscodingQueueConfig.VIDEO_UPLOAD_JSON_QUEUE, data);
            logger.info("Published video upload event (JSON) for post ID: {}", post.getId());
        } catch (Exception e) {
            logger.error("Failed to publish video upload event (JSON) for post ID: {}", post.getId(), e);
        }
    }

    /**
     * Publish video upload event to RabbitMQ queue in Protobuf format
     */
    public void publishVideoUploadProtobuf(Post post) {
        try {
            UploadEvent event = convertPostToUploadEvent(post);
            byte[] data = protobufSerializer.serialize(event);

            rabbitTemplate.convertAndSend(TranscodingQueueConfig.VIDEO_UPLOAD_PROTOBUF_QUEUE, data);
            logger.info("Published video upload event (Protobuf) for post ID: {}", post.getId());
        } catch (Exception e) {
            logger.error("Failed to publish video upload event (Protobuf) for post ID: {}", post.getId(), e);
        }
    }

    /**
     * Publish video upload event to both JSON and Protobuf queues
     */
    public void publishVideoUpload(Post post) {
        publishVideoUploadJson(post);
        publishVideoUploadProtobuf(post);
    }

    private UploadEvent convertPostToUploadEvent(Post post) {
        UploadEvent event = new UploadEvent();
        event.setVideoId(post.getId());
        event.setTitle(post.getTitle());
        event.setDescription(post.getDescription());
        event.setFilename(post.getVideoPath());
        event.setSizeInBytes(post.getVideoSize());
        event.setAuthorUsername(post.getUser().getUsername());
        event.setAuthorId(post.getUser().getId());
        event.setUploadTime(post.getCreatedAt());
        return event;
    }
}

