package rs.ac.uns.ftn.springsecurityexample.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.springsecurityexample.service.LocalViewCounterService;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for managing local view counters in a multi-replica setup.
 * Each replica maintains its own independent view counts.
 */
@RestController
@RequestMapping("/api/replicas")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ReplicaController {

    @Autowired
    private LocalViewCounterService localViewCounterService;

    /**
     * Increment the local view count for a video on this replica.
     * POST /api/replicas/videos/{id}/view
     */
    @PostMapping("/videos/{id}/view")
    public ResponseEntity<Map<String, Object>> incrementLocalViewCount(@PathVariable Long id) {
        try {
            localViewCounterService.incrementLocalViewCount(id);

            Map<String, Object> response = new HashMap<>();
            response.put("replicaId", localViewCounterService.getReplicaId());
            response.put("postId", id);
            response.put("localViewCount", localViewCounterService.getLocalViewCount(id));
            response.put("message", "View count incremented on replica " + localViewCounterService.getReplicaId());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to increment view count");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Get the local view count for a video on this replica.
     * GET /api/replicas/videos/{id}/view
     */
    @GetMapping("/videos/{id}/view")
    public ResponseEntity<Map<String, Object>> getLocalViewCount(@PathVariable Long id) {
        try {
            Long viewCount = localViewCounterService.getLocalViewCount(id);

            Map<String, Object> response = new HashMap<>();
            response.put("replicaId", localViewCounterService.getReplicaId());
            response.put("postId", id);
            response.put("localViewCount", viewCount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to get view count");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Get replica information.
     * GET /api/replicas/info
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> getReplicaInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("replicaId", localViewCounterService.getReplicaId());
        info.put("status", "online");
        return ResponseEntity.ok(info);
    }
}

