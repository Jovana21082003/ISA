package rs.ac.uns.ftn.springsecurityexample.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.springsecurityexample.dto.UploadEvent;

@Service
public class JsonMessageSerializer implements MessageSerializer {
    private final ObjectMapper objectMapper;

    public JsonMessageSerializer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public byte[] serialize(UploadEvent event) throws Exception {
        try {
            return objectMapper.writeValueAsBytes(event);
        } catch (Exception e) {
            throw new Exception("Failed to serialize UploadEvent to JSON", e);
        }
    }

    @Override
    public UploadEvent deserialize(byte[] data) throws Exception {
        try {
            return objectMapper.readValue(data, UploadEvent.class);
        } catch (Exception e) {
            throw new Exception("Failed to deserialize JSON to UploadEvent", e);
        }
    }

    @Override
    public String getFormatName() {
        return "JSON";
    }
}

