package rs.ac.uns.ftn.springsecurityexample.service.transcoding;


import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.springsecurityexample.config.TranscodingQueueConfig;
import rs.ac.uns.ftn.springsecurityexample.dto.TranscodingJobMessage;

@Component
public class TranscodingConsumerB extends TranscodingConsumerA {

    public TranscodingConsumerB(
            rs.ac.uns.ftn.springsecurityexample.repository.TranscodingTaskRepository taskRepo,
            rs.ac.uns.ftn.springsecurityexample.repository.PostRepository postRepo,
            FfmpegTranscoder ffmpeg
    ) {
        super(taskRepo, postRepo, ffmpeg);
    }

    @Override
    @RabbitListener(queues = TranscodingQueueConfig.QUEUE, ackMode = "MANUAL")
    public void handle(TranscodingJobMessage job, Message message, Channel channel) throws Exception {
        String workerId = "consumer-B";
        try {
            boolean claimed = super.claim(job.getTaskId(), workerId);
            if (!claimed) {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            super.process(job);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception ex) {
            super.fail(job.getTaskId(), ex);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
    }
}