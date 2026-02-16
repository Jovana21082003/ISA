package rs.ac.uns.ftn.springsecurityexample.service;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.springsecurityexample.dto.UploadEvent;
import rs.ac.uns.ftn.springsecurityexample.proto.UploadEventProtos.UploadEventProto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class ProtobufMessageSerializer implements MessageSerializer {

    @Override
    public byte[] serialize(UploadEvent event) throws Exception {
        try {
            // Convert UploadEvent DTO to Protobuf message
            UploadEventProto.Builder builder = UploadEventProto.newBuilder()
                    .setVideoId(event.getVideoId())
                    .setTitle(event.getTitle())
                    .setDescription(event.getDescription())
                    .setFilename(event.getFilename())
                    .setSizeInBytes(event.getSizeInBytes())
                    .setAuthorUsername(event.getAuthorUsername())
                    .setAuthorId(event.getAuthorId())
                    .setUploadTimeMillis(event.getUploadTime().toInstant(ZoneOffset.UTC).toEpochMilli());

            return builder.build().toByteArray();
        } catch (Exception e) {
            throw new Exception("Failed to serialize UploadEvent to Protobuf", e);
        }
    }

    @Override
    public UploadEvent deserialize(byte[] data) throws Exception {
        try {
            // Parse Protobuf message
            UploadEventProto proto = UploadEventProto.parseFrom(data);

            // Convert to UploadEvent DTO
            UploadEvent event = new UploadEvent();
            event.setVideoId(proto.getVideoId());
            event.setTitle(proto.getTitle());
            event.setDescription(proto.getDescription());
            event.setFilename(proto.getFilename());
            event.setSizeInBytes(proto.getSizeInBytes());
            event.setAuthorUsername(proto.getAuthorUsername());
            event.setAuthorId(proto.getAuthorId());
            event.setUploadTime(LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(proto.getUploadTimeMillis()),
                    ZoneOffset.UTC));

            return event;
        } catch (Exception e) {
            throw new Exception("Failed to deserialize Protobuf to UploadEvent", e);
        }
    }

    @Override
    public String getFormatName() {
        return "PROTOBUF";
    }
}

