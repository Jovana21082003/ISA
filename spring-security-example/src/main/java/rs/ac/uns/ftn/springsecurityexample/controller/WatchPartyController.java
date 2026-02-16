package rs.ac.uns.ftn.springsecurityexample.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.springsecurityexample.service.watchparty.WatchPartyService;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/watch-party")
@CrossOrigin
public class WatchPartyController {

    private final WatchPartyService service;

    public WatchPartyController(WatchPartyService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> createRoom(Principal principal) {
        var room = service.createRoom(principal.getName());
        return ResponseEntity.ok(Map.of("roomId", room.roomId()));
    }

    // da li soba postoji kad se udje preko linka
    @GetMapping("/{roomId}")
    public ResponseEntity<?> getRoom(@PathVariable String roomId) {
        var r = service.getOrThrow(roomId);
        return ResponseEntity.ok(Map.of("roomId", r.roomId(), "owner", r.ownerUsername()));
    }
}