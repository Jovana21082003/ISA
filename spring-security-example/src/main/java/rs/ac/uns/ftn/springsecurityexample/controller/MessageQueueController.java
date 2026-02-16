package rs.ac.uns.ftn.springsecurityexample.controller;

import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.springsecurityexample.dto.PerformanceComparisonResult;
import rs.ac.uns.ftn.springsecurityexample.service.PerformanceTestService;

import java.util.List;

@RestController
@RequestMapping("/api/mq")
@CrossOrigin
public class MessageQueueController {
    private final PerformanceTestService performanceTestService;

    public MessageQueueController(PerformanceTestService performanceTestService) {
        this.performanceTestService = performanceTestService;
    }

    @PostMapping("/performance-test")
    public List<PerformanceComparisonResult> performanceTest(
            @RequestParam(defaultValue = "50") int messageCount) {

        System.out.println("Starting performance test with " + messageCount + " messages...");
        List<PerformanceComparisonResult> results = performanceTestService.compareSerializers(messageCount);

        System.out.println("\n=== Performance Test Results ===");
        for (PerformanceComparisonResult result : results) {
            System.out.println(result);
        }

        return results;
    }
}

