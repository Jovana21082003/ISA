package rs.ac.uns.ftn.springsecurityexample.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.springsecurityexample.service.LocalViewCounterService;
import rs.ac.uns.ftn.springsecurityexample.dto.GCounterMergeRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.GCounterStateDto;
import rs.ac.uns.ftn.springsecurityexample.service.GCounterService;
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

    @Autowired
    private GCounterService gCounterService;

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
     * Increment the G-counter component for this replica.
     * POST /api/replicas/videos/{id}/gcounter/increment
     */
    @PostMapping("/videos/{id}/gcounter/increment")
    public ResponseEntity<GCounterStateDto> incrementGCounter(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(gCounterService.increment(id));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get the current G-counter state on this replica (map + total).
     * GET /api/replicas/videos/{id}/gcounter
     */
    @GetMapping("/videos/{id}/gcounter")
    public ResponseEntity<GCounterStateDto> getGCounter(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(gCounterService.getState(id));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Merge an incoming G-counter state into this replica.
     * POST /api/replicas/videos/{id}/gcounter/merge
     *
     * Body example:
     * {
     *   "counts": { "replica1": 10, "replica2": 7 }
     * }
     */
    @PostMapping("/videos/{id}/gcounter/merge")
    public ResponseEntity<GCounterStateDto> mergeGCounter(@PathVariable Long id,
                                                          @RequestBody GCounterMergeRequest request) {
        try {
            Map<String, Long> incoming = (request == null) ? null : request.getCounts();
            return ResponseEntity.ok(gCounterService.merge(id, incoming));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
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

