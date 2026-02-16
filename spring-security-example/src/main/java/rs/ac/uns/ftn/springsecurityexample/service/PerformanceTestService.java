package rs.ac.uns.ftn.springsecurityexample.service;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.springsecurityexample.dto.PerformanceComparisonResult;
import rs.ac.uns.ftn.springsecurityexample.dto.UploadEvent;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class PerformanceTestService {
    private final JsonMessageSerializer jsonSerializer;
    private final ProtobufMessageSerializer protobufSerializer;
    private final Random random = new Random();

    public PerformanceTestService(JsonMessageSerializer jsonSerializer,
                                  ProtobufMessageSerializer protobufSerializer) {
        this.jsonSerializer = jsonSerializer;
        this.protobufSerializer = protobufSerializer;
    }

    public List<PerformanceComparisonResult> compareSerializers(int messageCount) {
        List<PerformanceComparisonResult> results = new ArrayList<>();

        // Generate fake upload events
        List<UploadEvent> events = generateFakeEvents(messageCount);

        // Warmup (10 iterations to avoid JVM startup overhead)
        System.out.println("Performing warmup...");
        performWarmup(events);

        // Test JSON serializer
        System.out.println("Testing JSON serializer...");
        PerformanceComparisonResult jsonResult = testSerializer(jsonSerializer, events);
        results.add(jsonResult);

        // Test Protobuf serializer
        System.out.println("Testing Protobuf serializer...");
        PerformanceComparisonResult protobufResult = testSerializer(protobufSerializer, events);
        results.add(protobufResult);

        return results;
    }

    private void performWarmup(List<UploadEvent> events) {
        List<UploadEvent> warmupEvents = events.subList(0, Math.min(10, events.size()));

        try {
            for (UploadEvent event : warmupEvents) {
                byte[] jsonData = jsonSerializer.serialize(event);
                jsonSerializer.deserialize(jsonData);

                byte[] protobufData = protobufSerializer.serialize(event);
                protobufSerializer.deserialize(protobufData);
            }
        } catch (Exception e) {
            System.err.println("Warmup failed: " + e.getMessage());
        }
    }

    private PerformanceComparisonResult testSerializer(MessageSerializer serializer,
                                                       List<UploadEvent> events) {
        long totalSerializationTime = 0;
        long totalDeserializationTime = 0;
        long totalMessageSize = 0;
        int successfulMessages = 0;

        for (UploadEvent event : events) {
            try {
                // Measure serialization time
                long serStartTime = System.nanoTime();
                byte[] data = serializer.serialize(event);
                long serEndTime = System.nanoTime();
                totalSerializationTime += (serEndTime - serStartTime);

                // Measure message size
                totalMessageSize += data.length;

                // Measure deserialization time
                long deserStartTime = System.nanoTime();
                serializer.deserialize(data);
                long deserEndTime = System.nanoTime();
                totalDeserializationTime += (deserEndTime - deserStartTime);

                successfulMessages++;
            } catch (Exception e) {
                System.err.println("Failed to process event: " + e.getMessage());
            }
        }

        // Calculate averages
        double avgSerializationTimeMs = (totalSerializationTime / (double) successfulMessages) / 1_000_000.0;
        double avgDeserializationTimeMs = (totalDeserializationTime / (double) successfulMessages) / 1_000_000.0;
        double avgMessageSizeBytes = totalMessageSize / (double) successfulMessages;

        return new PerformanceComparisonResult(
                serializer.getFormatName(),
                Math.round(avgSerializationTimeMs * 1000.0) / 1000.0,  // Round to 3 decimal places
                Math.round(avgDeserializationTimeMs * 1000.0) / 1000.0,
                Math.round(avgMessageSizeBytes * 10.0) / 10.0,  // Round to 1 decimal place
                successfulMessages
        );
    }

    private List<UploadEvent> generateFakeEvents(int count) {
        List<UploadEvent> events = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            UploadEvent event = new UploadEvent();
            event.setVideoId((long) random.nextInt(10000) + 1);
            event.setTitle("Test Video " + i);
            event.setDescription("Performance test video " + i);
            event.setFilename("video_" + i + ".mp4");
            // Random size between 1MB and 100MB
            event.setSizeInBytes((long) (random.nextInt(99) + 1) * 1024 * 1024);
            event.setAuthorUsername("testuser" + (i % 5));
            event.setAuthorId((long) random.nextInt(100) + 1);
            event.setUploadTime(LocalDateTime.now());

            events.add(event);
        }

        return events;
    }
}

