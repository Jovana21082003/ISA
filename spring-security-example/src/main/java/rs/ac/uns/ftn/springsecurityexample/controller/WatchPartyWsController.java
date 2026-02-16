package rs.ac.uns.ftn.springsecurityexample.controller;

import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import rs.ac.uns.ftn.springsecurityexample.dto.WatchPartyPlayMessage;
import rs.ac.uns.ftn.springsecurityexample.service.watchparty.WatchPartyService;

@Controller
public class WatchPartyWsController {

    private final SimpMessagingTemplate messaging;
    private final WatchPartyService watchPartyService;

    public WatchPartyWsController(SimpMessagingTemplate messaging, WatchPartyService watchPartyService) {
        this.messaging = messaging;
        this.watchPartyService = watchPartyService;
    }

    // klijent salje na /app/wp/{roomId}/play
    @MessageMapping("/wp/{roomId}/play")
    public void play(@DestinationVariable String roomId,
                     @Payload WatchPartyPlayMessage msg) {

        watchPartyService.getOrThrow(roomId); // validacija da postoji soba

        // broadcast svim clanovima koji su se pridruzili sobi
        messaging.convertAndSend("/topic/wp/" + roomId, msg);
    }
}