package rs.ac.uns.ftn.springsecurityexample.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cluster")
public class ClusterController {

    @Value("${server.port:8080}")
    private int serverPort;

    @Value("${replica.id:unknown}")
    private String replicaId;

    @GetMapping("/info")
    public Map<String, Object> getClusterInfo() {
        Map<String, Object> info = new HashMap<>();

        try {
            String hostname = InetAddress.getLocalHost().getHostName();
            info.put("hostname", hostname);
            info.put("instanceId", hostname);
        } catch (Exception e) {
            info.put("hostname", "unknown");
            info.put("instanceId", "unknown");
        }

        info.put("replicaId", replicaId);
        info.put("port", serverPort);
        info.put("timestamp", Instant.now().toString());
        info.put("status", "UP");

        // Add uptime
        long uptimeMillis = ManagementFactory.getRuntimeMXBean().getUptime();
        info.put("uptimeSeconds", uptimeMillis / 1000);

        return info;
    }
}

