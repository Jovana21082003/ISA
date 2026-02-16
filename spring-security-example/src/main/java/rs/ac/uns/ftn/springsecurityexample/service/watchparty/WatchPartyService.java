package rs.ac.uns.ftn.springsecurityexample.service.watchparty;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class WatchPartyService {

    public record Room(String roomId, String ownerUsername) {}

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    public Room createRoom(String ownerUsername) {
        String id = UUID.randomUUID().toString();
        Room room = new Room(id, ownerUsername);
        rooms.put(id, room);
        return room;
    }

    public Room getOrThrow(String roomId) {
        Room r = rooms.get(roomId);
        if (r == null) throw new IllegalArgumentException("Room not found: " + roomId);
        return r;
    }
}