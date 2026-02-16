package rs.ac.uns.ftn.springsecurityexample.service.transcoding;


import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.springsecurityexample.config.TranscodingQueueConfig;
import rs.ac.uns.ftn.springsecurityexample.dto.TranscodingJobMessage;
import rs.ac.uns.ftn.springsecurityexample.model.Post;
import rs.ac.uns.ftn.springsecurityexample.model.TranscodingTask;
import rs.ac.uns.ftn.springsecurityexample.repository.PostRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.TranscodingTaskRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Component
public class TranscodingConsumerA {

    private final TranscodingTaskRepository taskRepo;
    private final PostRepository postRepo;
    private final FfmpegTranscoder ffmpeg;

    public TranscodingConsumerA(TranscodingTaskRepository taskRepo, PostRepository postRepo, FfmpegTranscoder ffmpeg) {
        this.taskRepo = taskRepo;
        this.postRepo = postRepo;
        this.ffmpeg = ffmpeg;
    }

    @RabbitListener(queues = TranscodingQueueConfig.QUEUE, ackMode = "MANUAL")
    public void handle(TranscodingJobMessage job, Message message, Channel channel) throws Exception {
        String workerId = "consumer-A";

        try {
            boolean claimed = claim(job.getTaskId(), workerId);
            if (!claimed) {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }

            process(job);

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception ex) {
            fail(job.getTaskId(), ex);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
    }

    @Transactional
    public boolean claim(Long taskId, String workerId) {
        return taskRepo.claimIfPending(taskId, workerId) == 1;
    }

    @Transactional
    public void process(TranscodingJobMessage job) throws Exception {
        Post post = postRepo.findById(job.getPostId())
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + job.getPostId()));

        post.setTranscodingStatus(Post.TranscodingStatus.PROCESSING);
        postRepo.save(post);

        Path uploadsRoot = Paths.get("uploads").toAbsolutePath().normalize();
        Path input = uploadsRoot.resolve(job.getInputPath()).normalize();

        // uploads/transcoded/video_{postId}_480p.mp4
        Path transcodedDir = uploadsRoot.resolve("transcoded");
        Files.createDirectories(transcodedDir);

        String fileName = "video_" + post.getId() + "_480p.mp4";
        Path output = transcodedDir.resolve(fileName);

        ffmpeg.transcodeToMp4_480p(input.toString(), output.toString());

        post.setTranscodedVideoPath("transcoded/" + fileName);
        post.setTranscodingStatus(Post.TranscodingStatus.DONE);
        postRepo.save(post);

        TranscodingTask task = taskRepo.findById(job.getTaskId()).orElseThrow();
        task.setStatus(TranscodingTask.Status.DONE);
        task.setFinishedAt(LocalDateTime.now());
        taskRepo.save(task);
    }

    @Transactional
    public void fail(Long taskId, Exception ex) {
        taskRepo.findById(taskId).ifPresent(t -> {
            t.setStatus(TranscodingTask.Status.FAILED);
            t.setLastError(ex.getMessage());
            t.setFinishedAt(LocalDateTime.now());
            taskRepo.save(t);
        });
    }
}